package org.nanokvm.protocol

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class NanoKvmProLoginCompatTest {
    private lateinit var server: MockWebServer
    private lateinit var tokenStore: InMemorySessionTokenStore
    private lateinit var client: NanoKvmClient

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        tokenStore = InMemorySessionTokenStore()
        client = NanoKvmClient.create(
            endpoint = NanoKvmEndpoint.parse(server.url("/").toString()),
            tokenStore = tokenStore,
        )
    }

    @After
    fun tearDown() {
        client.close()
        server.shutdown()
    }

    @Test
    fun `encrypted login succeeds without plaintext retry`() = runBlocking {
        server.enqueue(jsonResponse("""{"code":0,"msg":"success","data":{"token":"legacy.jwt"}}"""))
        val password = "correct horse battery staple"

        val result = NanoKvmProLoginCompat.login(client, "admin", password.toCharArray())

        assertEquals("legacy.jwt", result.token.token)
        assertEquals(false, result.isPro)
        assertEquals("legacy.jwt", tokenStore.read())
        assertFalse(server.takeRequest().body.readUtf8().contains(password))
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `rejected encrypted login retries with plaintext Pro credentials`() = runBlocking {
        server.enqueue(jsonResponse("""{"code":-2,"msg":"invalid username or password","data":null}"""))
        server.enqueue(jsonResponse("""{"code":0,"msg":"success","data":{"token":"pro.jwt"}}"""))
        val password = "correct horse battery staple"

        val result = NanoKvmProLoginCompat.login(client, "admin", password.toCharArray())

        assertEquals("pro.jwt", result.token.token)
        assertEquals(true, result.isPro)
        assertEquals("pro.jwt", tokenStore.read())
        val encryptedRequest = server.takeRequest()
        val plaintextRequest = server.takeRequest()
        assertFalse(encryptedRequest.body.readUtf8().contains(password))
        assertEquals(
            """{"username":"admin","password":"correct horse battery staple"}""",
            plaintextRequest.body.readUtf8(),
        )
        assertEquals("/api/auth/login", plaintextRequest.path)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `rejected plaintext retry cannot replace existing session`() = runBlocking {
        tokenStore.write("existing.jwt")
        server.enqueue(jsonResponse("""{"code":-2,"msg":"invalid credentials","data":null}"""))
        server.enqueue(jsonResponse("""{"code":-2,"msg":"invalid credentials","data":null}"""))

        val failure = assertThrows(ApiResponseException::class.java) {
            runBlocking { NanoKvmProLoginCompat.login(client, "admin", "wrong".toCharArray()) }
        }

        assertEquals(-2, failure.code)
        assertEquals("existing.jwt", tokenStore.read())
        assertEquals(2, server.requestCount)
    }

    private fun jsonResponse(body: String): MockResponse = MockResponse()
        .setResponseCode(200)
        .addHeader("Content-Type", "application/json")
        .setBody(body)
}
