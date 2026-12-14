# README artwork and screenshots

## Android interfaces

The six screenshots were captured on 1 December 2026 from the public production APKs on a dedicated Android 16 (API 36) emulator. Both apps used the same 900 × 1800 display and dark theme. Landscape captures are 1800 × 900. The saved connections use reserved example domains and TEST-NET addresses. Captures use 320 dpi except for the NanoKVM video settings, captured at 252 dpi to show all transport choices.

| File under `readme/` | What is on screen |
| --- | --- |
| `nano/connections.png` | NanoKVM Mobile's saved connection list |
| `nano/console.png` | NanoKVM Mobile rendering a synthetic system dashboard |
| `nano/video-settings.png` | NanoKVM Mobile's transport and video controls |
| `comet/connections.png` | Comet Mobile's saved connection list |
| `comet/console.png` | Comet Mobile rendering a synthetic HDMI colour-bar signal |
| `comet/profile-editor.png` | Comet Mobile's profile editor with optional verification-code sign-in enabled |

The apps connected through Android's loopback interface to disposable local HTTPS fixtures. The synthetic monitor signals were encoded to H.264 and decoded by the apps. The screenshots show the apps' own Android controls. [NanoKVM Mobile 0.3.21, build 31](https://github.com/andrewginns/nanokvm-comet-mobile/releases/tag/v0.3.21) · [Comet Mobile 0.1.3, build 4](https://github.com/andrewginns/nanokvm-comet-mobile/releases/tag/comet-v0.1.3)

## Overview and social preview

`readme/android-consoles.png` is the 1280 × 640 master for the README and GitHub social preview. The two halves pair an original hardware illustration with the corresponding, unaltered console screenshot. The layout is editable. Open the source HTML in Chromium at a 1280 × 640 viewport and 1× device scale to export it. [Layout source](source/android-consoles.html) · [Hardware illustration](source/device-illustrations.png)

The project created the hardware illustration with OpenAI's built-in image generation on 1 December 2026. The visual references were the black NanoKVM Full and the original GL-RM1 enclosure in the manufacturers' diagrams. Their product names identify compatible hardware. [Sipeed hardware reference](https://wiki.sipeed.com/hardware/assets/NanoKVM/introduce/NanoKVM_3.png) · [GL.iNet hardware reference](https://docs.gl-inet.com/kvm/en/user_guide/gl-rm1/product_overview/)

<details>
<summary>Hardware illustration prompt</summary>

Create one original two-device industrial illustration sheet for the open-source Android remote console README. Wide 2:1 horizontal canvas in two equal halves on a continuous solid very dark navy background #0b1320. Left half: a single black Sipeed NanoKVM Full cube, like the black cube on the right in reference 1, with top small cyan OLED and two tiny buttons, its three vertically stacked front ports. Right half: a single low, wide silver graphite GL.iNet Comet GL-RM1 box with softly rounded machined corners, as in the rear three-quarter view on the right of reference 2, show USB-A, HDMI input and USB-C ports. Draw these as original restrained studio product illustrations in a matching slightly elevated three-quarter perspective, with realistic materials, crisp edges and minimal shadows. Flood both with soft neutral light and subtle teal or steel-blue edge light. Centre each device in its half with generous breathing room and equal visual weight, isolated from the other. No cables, phones, screens other than the tiny cube display, titles, callouts, stickers, diagrams, framing lines, background decoration, UI or human hands. The two reference sheets are for industrial shape only. This hardware layer will be combined with actual app screenshots and typography in the finished banner.

</details>
