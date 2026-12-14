# NanoKVM Mobile and Comet Mobile

Control a computer from your Android phone or tablet. Install **NanoKVM Mobile** for a Sipeed NanoKVM, or **Comet Mobile** for the original GL.iNet Comet. Both apps connect directly to your appliance over your local network or an existing VPN. They are open source and developed independently of Sipeed and GL.iNet.

| Your appliance | Signed Android APK and checksum |
| --- | --- |
| **Sipeed NanoKVM** Cube or PCIe, appliance application 2.3.2 or later | **[Download NanoKVM Mobile 0.3.26](https://github.com/andrewginns/nanokvm-comet-mobile/releases/tag/v0.3.26)** |
| **GL.iNet Comet** (GL-RM1), initial stock firmware target 1.10.3 release1 | **[Download Comet Mobile 0.1.7](https://github.com/andrewginns/nanokvm-comet-mobile/releases/tag/comet-v0.1.7)** |

![NanoKVM Full beside the NanoKVM Mobile console, and GL.iNet Comet GL-RM1 beside the Comet Mobile console.](docs/images/readme/android-consoles.png)

## What you can do

See the remote display in landscape or portrait, zoom and pan, tap directly or switch to trackpad mode. Use the Android keyboard, a physical keyboard or an external mouse. Clipboard and Android share text open in a local editor for review before the app types the text on the connected computer. Both apps support named profiles, per-profile HTTPS certificate pinning, optional Android-protected passwords and reconnect.

| | NanoKVM Mobile | Comet Mobile |
| --- | --- | --- |
| Video | Auto tries Direct H.264 and can fall back to MJPEG. Optional WebRTC requires hardware decoding and may contact appliance-supplied ICE servers. | Direct H.264 over the connection to your GL-RM1. |
| Sign-in | NanoKVM username and password. | Comet username and password, plus a fresh six-digit verification code when enabled. |
| Device controls | Supported appliances expose guarded power and reset, virtual media, Wake-on-LAN, network and update controls. Terminal, scripts, shortcuts, autostart and PicoClaw depend on the appliance. | Console video, keyboard, pointer, clipboard typing and reconnect. GL cloud pairing, virtual media and appliance administration are outside this release's scope. |

In Direct mode, each tap goes straight to its own position. Start drags inside the picture. When typing in landscape, use **Extra keys** for Ctrl, Alt and the arrow keys. Open **Controls** for **Fit view**, full screen and session details.

NanoKVM uses Shift+wheel for horizontal scrolling. Comet supports both wheel axes. Review the active target before sending shortcuts, typing clipboard contents or using a power control. See the model-specific details in the [NanoKVM compatibility ledger](docs/WEBUI_PARITY.md) and the [Comet release notes](https://github.com/andrewginns/nanokvm-comet-mobile/releases/tag/comet-v0.1.7).

## Install and update

1. Use the download for your appliance above. Both apps require Android 8.0 or later. On Android 17, grant **Local network** access when prompted.
2. From the same release, download the `.apk` and its matching `-SHA256SUMS.txt`. Compare the APK's SHA-256 with its entry. Use `Get-FileHash -Algorithm SHA256 <apk>` in PowerShell, `sha256sum <apk>` on Linux or `shasum -a 256 <apk>` on macOS. Each release also includes its signing-certificate fingerprint and exact source.
3. Open the verified APK and allow installation from that source if Android prompts. Choose **Update** to upgrade an existing installation of the same production app. GitHub APK updates are manual.

You can install both apps side by side. Each has its own Android package, signing certificate, profiles, pins and protected passwords. A signature mismatch means Android cannot install that APK as an update. Uninstalling removes the app's saved profiles, certificate pins and protected credentials.

## Connect to your device

Tap **Add connection** for your first device, or **Add** above the list for another one. If you paste an HTTPS address into **Host or IP address**, review the suggestion and tap **Fill host and port** to use it.

**NanoKVM Mobile**

1. Enter a profile name, the NanoKVM hostname or IP address, HTTPS port and username, then choose **Save connection**.
2. Choose **Connect**. If the app asks you to trust a certificate, compare its fingerprint with your appliance through a trusted channel before accepting it. Enter your NanoKVM password.
3. Tap the keyboard button to type, or open the console controls with the gear button. Choose **Video settings** to select a transport. Additional appliance controls appear under **More actions** when available.

**Comet Mobile**

1. Enter a profile name, your GL-RM1 hostname or IP address, HTTPS port and username. Enable **Ask for a verification code at sign-in** if your Comet uses two-factor authentication, then choose **Save connection**.
2. Choose **Connect**, review the appliance certificate and enter your Comet password. Enter the current six-digit code in its separate prompt when asked.
3. The Direct H.264 console opens when the appliance supplies a picture. Use direct touch for pointing or the trackpad for relative mouse input. Use reconnect if the session drops.

Saving a password is optional in both apps and requires Android biometrics or the device screen lock. Each app asks you to review a changed certificate before connecting again.

To reconnect to your last successful connection when you open either app, enable **Reconnect on launch** in Settings on the connections screen.

### When the keyboard can’t type a character

The clipboard editor checks the entire draft against the selected US or UK keyboard. You can edit the first unsupported character at the position shown. For a copied file reference, keeping just the path may be enough.

To preserve unsupported characters in non-private text, focus an empty address bar in the remote browser first. In the phone clipboard preview, choose **Copy via remote browser**, review the address and tap **Send address**. Wait for typing to finish, then press Enter on the remote computer. Select and copy the page text and paste it where you need it.

The address contains the text. The browser may save it or send it to a search provider. This option is unavailable for Android-marked sensitive clips and for text that cannot be represented faithfully within the 65,536-byte address limit.

## Screenshots

These screenshots show earlier releases with synthetic remote displays. In the current versions, **Add** sits above your saved connections and the console controls have a new layout. Select a thumbnail to see it at full size.

### NanoKVM Mobile

[![NanoKVM Mobile landscape console showing the remote system dashboard and input controls.](docs/images/readme/nano/console.png)](docs/images/readme/nano/console.png)

<a href="docs/images/readme/nano/connections.png"><img src="docs/images/readme/nano/connections.png" width="230" alt="NanoKVM Mobile saved connections with a named example appliance."></a>
<a href="docs/images/readme/nano/video-settings.png"><img src="docs/images/readme/nano/video-settings.png" width="230" alt="NanoKVM Mobile video settings showing the transport choices."></a>

*NanoKVM Mobile showing saved connections and the video transport settings.*

### Comet Mobile

[![Comet Mobile landscape console showing an HDMI colour-bar pattern and the GL-RM1 console controls.](docs/images/readme/comet/console.png)](docs/images/readme/comet/console.png)

<a href="docs/images/readme/comet/connections.png"><img src="docs/images/readme/comet/connections.png" width="230" alt="Comet Mobile saved connections with a named GL-RM1 example appliance."></a>
<a href="docs/images/readme/comet/profile-editor.png"><img src="docs/images/readme/comet/profile-editor.png" width="230" alt="Comet Mobile profile editor showing the option to request a verification code at sign-in."></a>

*Comet Mobile showing saved connections and the optional two-factor sign-in setting.*

## Build from source

Install JDK 21 and Android SDK platform 37, accept the SDK licences, and configure the SDK in Android Studio, `ANDROID_HOME` or an untracked `local.properties` file. Clone the repository, then check out the tag for the app you want to build. These public tags contain both Gradle flavours.

```shell
git clone https://github.com/andrewginns/nanokvm-comet-mobile.git
cd nanokvm-comet-mobile
```

| | NanoKVM Mobile | Comet Mobile |
| --- | --- | --- |
| Published source | `git switch --detach v0.3.26` | `git switch --detach comet-v0.1.7` |
| Build on macOS or Linux | `./gradlew --dependency-verification=strict :app:assembleNanoDebug` | `./gradlew --dependency-verification=strict :app:assembleCometDebug` |
| Debug APK directory | `app/build/outputs/apk/nano/debug/` | `app/build/outputs/apk/comet/debug/` |

On Windows use `.\gradlew.bat` in place of `./gradlew`. Local debug builds use the build machine's debug certificate. Use your app's signed GitHub release for an in-place production update. Maintainers can find the per-product verification and signing procedures in the [shared build's distribution guide](https://github.com/andrewginns/nanokvm-comet-mobile/blob/v0.3.26/docs/DISTRIBUTION.md).

## Privacy, support and licence

Profiles and protected credentials stay on your Android device. Neither app uses a developer-operated service, advertising, analytics or automatic crash reporting. Read the notice for your app for details about credentials, console contents and network traffic. [NanoKVM privacy](PRIVACY.md) · [Comet privacy](release/comet/PRIVACY.md)

Report bugs or request features through the shared issue tracker. Include the app name and version, appliance model and firmware. Keep credentials, private addresses, certificate fingerprints and remote-screen contents out of public reports. Report vulnerabilities privately. [GitHub Issues](https://github.com/andrewginns/nanokvm-comet-mobile/issues/new/choose) · [Security reporting](SECURITY.md) · [Comet security](release/comet/SECURITY.md)

Both apps are licensed under GPL-3.0-or-later. Product-specific release notes accompany every APK. [Contributing](CONTRIBUTING.md) · [Releases](https://github.com/andrewginns/nanokvm-comet-mobile/releases) · [Licence](LICENSE) · [Third-party notices](THIRD_PARTY_NOTICES.md)
