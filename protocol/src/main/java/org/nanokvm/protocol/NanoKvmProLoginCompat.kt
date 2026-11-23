package org.nanokvm.protocol

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Cookie
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody
import okio.buffer

/**
 * NanoKVM Pro auth compatibility, isolated from [NanoKvmApi] to keep upstream merges small.
 *
 * Cube/PCIe appliances expect the legacy CryptoJS/OpenSSL AES envelope. NanoKVM Pro compares the
 * submitted password directly with its bcrypt hash and reports a valid encrypted password as
 * `code:-2`, indistinguishable from a wrong password. The encrypted login is always attempted
 * first; plaintext is sent only after that explicit rejection.
 */
object NanoKvmProLoginCompat {
    data class Result(val token: SessionToken, val isPro: Boolean)

    suspend fun login(client: NanoKvmClient, username: String, password: CharArray): Result {
        require(username.isNotBlank()) { "Username must not be blank" }
        require(password.isNotEmpty()) { "Password must not be empty" }

        val encryptedToken = try {
            client.api.login(username, password)
        } catch (error: ApiResponseException) {
            if (error.code != INVALID_CREDENTIALS_CODE) throw error
            return Result(loginPlaintext(client, username.trim(), password), isPro = true)
        }
        return Result(encryptedToken, isPro = false)
    }

    private suspend fun loginPlaintext(
        client: NanoKvmClient,
        username: String,
        password: CharArray,
    ): SessionToken {
        val requestBody = JSON.encodeToString(ProLoginRequest(username, String(password)))
        val request = Request.Builder()
            .url(client.endpoint.apiUrl(LOGIN_PATH))
            .header("Accept", "application/json")
            .post(requestBody.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val call = client.transport.newCall(request)
        return runInterruptible(Dispatchers.IO) {
            call.execute().use { response ->
                if (response.code == 401) throw AuthenticationExpiredException()
                if (!response.isSuccessful) throw HttpResponseException(response.code)

                val body = response.body.readBoundedUtf8()
                val envelope = try {
                    JSON.decodeFromString<ProLoginEnvelope>(body)
                } catch (error: SerializationException) {
                    throw InvalidApiResponseException("NanoKVM returned an invalid API envelope", error)
                }
                if (envelope.code != 0) throw ApiResponseException(envelope.code, envelope.msg)

                val token = readToken(response, request, client.endpoint.baseUrl, envelope)
                validateCookieValue(token.token)
                client.api.invalidateSessionScopedHandles()
                client.tokenStore.write(token.token)
                token
            }
        }
    }

    private fun readToken(
        response: Response,
        request: Request,
        origin: HttpUrl,
        envelope: ProLoginEnvelope,
    ): SessionToken {
        val sessionCookies = response.headers("Set-Cookie").filter {
            it.substringBefore('=').trim() == SESSION_COOKIE_NAME
        }
        if (sessionCookies.isEmpty()) {
            val token = envelope.data?.token
                ?: throw InvalidApiResponseException("Successful NanoKVM response contained no data")
            return SessionToken(token)
        }

        val cookie = sessionCookies.singleOrNull()?.let { Cookie.parse(origin, it) }
        if (response.request.url != request.url || cookie == null || !cookie.hostOnly ||
            cookie.path != "/" || !cookie.matches(origin) ||
            cookie.expiresAt <= System.currentTimeMillis()
        ) {
            throw InvalidApiResponseException("NanoKVM returned an invalid session cookie")
        }
        return SessionToken(cookie.value)
    }

    private fun ResponseBody.readBoundedUtf8(): String {
        val declaredLength = contentLength()
        if (declaredLength > MAX_REST_RESPONSE_BYTES) {
            throw InvalidApiResponseException(
                "NanoKVM REST response is $declaredLength bytes; limit is $MAX_REST_RESPONSE_BYTES",
            )
        }
        val source = source()
        if (source.request(MAX_REST_RESPONSE_BYTES.toLong() + 1L)) {
            throw InvalidApiResponseException(
                "NanoKVM REST response exceeds the $MAX_REST_RESPONSE_BYTES-byte limit",
            )
        }
        return source.buffer.readUtf8()
    }

    @Serializable
    private data class ProLoginRequest(val username: String, val password: String)

    @Serializable
    private data class ProLoginEnvelope(
        val code: Int,
        val msg: String = "",
        val data: ProLoginData? = null,
    )

    @Serializable
    private data class ProLoginData(val token: String? = null)

    private const val LOGIN_PATH = "/api/auth/login"
    private const val SESSION_COOKIE_NAME = "nano-kvm-token"
    private const val INVALID_CREDENTIALS_CODE = -2
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val JSON = Json { ignoreUnknownKeys = true }
}
