# AirPointerX

> **Your phone. Your TV. One control.**

AirPointerX is an open-source Android phone-to-TV controller for compatible Android TV and Google TV devices. It turns a phone into a wireless touchpad and keyboard, with a TV-side receiver that draws a pointer and forwards tap, scroll, navigation, and text-input actions through Android Accessibility.

<p align="center"><img src="docs/airpointerx-icon.svg" width="120" alt="AirPointerX icon"></p>
<p align="center"><img src="docs/airpointerx-demo.svg" width="900" alt="Animated AirPointerX demo: phone controller connects to a TV receiver"></p>
<p align="center"><b>DISCOVER</b> &nbsp;·&nbsp; <b>PAIR</b> &nbsp;·&nbsp; <b>CONTROL</b></p>

---

## What it does

- **Nearby receiver discovery** — searches the local Wi-Fi network for a running AirPointerX TV receiver using Android Network Service Discovery (mDNS/DNS-SD).
- **One-time pairing** — the TV displays a random six-digit code. Enter it on the phone within **30 seconds**. The code is single-use and expires automatically.
- **Real pointer overlay** — the TV receiver draws a pointer above other apps and animates it smoothly as the phone touchpad moves.
- **Tap and long-press** — pointer actions are dispatched as touch gestures on the TV.
- **Scroll** — send directional scroll gestures from the phone.
- **Phone keyboard** — send text to the currently focused editable TV element.
- **Navigation** — Back, Home, and Enter actions are available on the controller.
- **Local-only transport** — direct TCP connection on the same LAN; no account, cloud relay, or analytics service.

## Product visuals

### Connection flow
![AirPointerX connection flow](docs/pairing-flow.svg)

### System architecture
![AirPointerX architecture](docs/architecture.svg)

### Controller screen concept
![AirPointerX controller interface](docs/controller-preview.svg)

### Animated demo
The short animated SVG above illustrates discovery, the pairing connection, and the cursor hand-off.

## Compatibility

| Platform | MVP status | Notes |
|---|---|---|
| Android TV | Target platform | Install and open the AirPointerX receiver on the TV. |
| Google TV | Target platform | Depends on installation and Accessibility service support. |
| Panasonic Android TV models | Potentially compatible | Only models that actually run Android TV / Google TV; model testing is still required. |
| Panasonic My Home Screen | Not supported by this Android receiver | Needs a separate platform-specific integration. |
| Samsung Tizen / LG webOS | Not supported by this MVP | Separate native receiver integrations would be required. |
| Other Smart TVs | Not guaranteed | Being visible on Wi-Fi does not automatically make a TV controllable. |

**Important:** This is not a universal remote for every television. The TV needs to run the AirPointerX receiver app. Tizen, webOS, and Panasonic My Home Screen cannot run this Android receiver APK.

## Requirements

- Android phone and compatible Android TV / Google TV on the **same local network**.
- AirPointerX installed on both devices.
- The TV receiver app running while the phone is controlling it.
- The user must explicitly enable **AirPointerX TV Control** in the TV's Accessibility settings before pointer gestures can interact with other TV apps.

## First-time setup

1. Install the AirPointerX APK on the Android phone and compatible TV.
2. Open AirPointerX on the TV.
3. Choose **Enable TV control** and enable *AirPointerX TV Control* in Android Accessibility settings. This permission is required to draw the system-level pointer and dispatch gestures.
4. Keep the TV and phone connected to the same Wi-Fi / LAN.
5. Open AirPointerX on the phone. It searches the local network for running AirPointerX receivers.
6. Select the TV shown in the device list.
7. Read the six-digit code on the TV and enter it on the phone before the 30-second countdown ends.
8. Once paired, drag on the phone touchpad to move the TV pointer. Tap to click and hold to long-press.
9. Focus a TV search field, type on the phone, and press **Send** or the keyboard's send action.
10. Use **Disconnect** to close the current session. Pair again with a fresh code next time.

### Pairing lifecycle

- Codes are generated with a cryptographically secure random number generator.
- Each code is valid for 30 seconds and can only be used once.
- Five failed attempts invalidate the current code.
- A new code is generated only when requested on the TV receiver.
- The receiver accepts one active controller at a time.

## How control works

The TV receiver runs a foreground service that advertises an AirPointerX receiver through Android NsdManager and accepts a local TCP connection. After a valid pairing code is entered, the phone sends newline-delimited JSON commands over that socket.

The receiver uses an Android AccessibilityService on the TV for two tasks:

1. Display a non-touchable pointer overlay using TYPE_ACCESSIBILITY_OVERLAY.
2. Dispatch tap / swipe gestures and request text replacement on the focused editable accessibility node.

This is an explicit user-granted system capability. AirPointerX does not silently enable it or attempt to bypass Android's permission model.

## Known limitations

- **Accessibility setup is mandatory.** Without it, AirPointerX can discover and pair with the receiver but cannot control other apps globally.
- **Text entry is app-dependent.** A TV app must expose a focused editable accessibility node that supports ACTION_SET_TEXT or paste. Some custom input fields do not expose this.
- **Protected / restricted screens** may ignore accessibility gestures or overlays.
- **Remote wake-up is not implemented.** A powered-off TV cannot advertise the receiver. The receiver app must already be running for discovery.
- **Network isolation matters.** Guest Wi-Fi, client isolation, VPN routing, and some mesh configurations can block discovery or direct connections.
- **Not every TV app exposes a text field.** Select the search field on the TV first; AirPointerX sends text into the focused field when that app permits it.
- **No HDMI / IR control.** AirPointerX is a software receiver for supported Android TV devices, not an infrared blaster.
- **No Samsung / LG / non-Android Panasonic support in this MVP.** Those systems need separate receiver apps and manufacturer-specific APIs.

## Security and privacy

- The connection stays on the local network and is not routed through an AirPointerX cloud service.
- A six-digit, single-use PIN with a 30-second lifetime gates pairing; five failed attempts expire the PIN.
- The receiver accepts one paired controller at a time.
- The first MVP transport is plain TCP on the local network. Do not pair on an untrusted public network. A later release should add authenticated encryption and device-key pinning before claiming hardened LAN security.
- The TV Accessibility service can inspect accessibility information from other apps because Android requires that capability for system-wide pointer and text actions. Enable it only on a TV you control. AirPointerX does not upload accessibility events or screen content.

## Build an APK

GitHub Actions builds and tests the app after code is pushed to the main branch.

1. Open the repository's **Actions** tab.
2. Select **Android CI**.
3. Open the latest successful run.
4. Download the **AirPointerX-debug-apk** artifact.
5. Extract the ZIP and install app-debug.apk on the phone and compatible TV.

For local development, use Android Studio with JDK 17 and Android SDK platform 36. Run:

    gradle :app:assembleDebug
    gradle :app:testDebugUnitTest

The project uses Java and Android framework APIs directly and intentionally avoids a large UI dependency stack.

## Repository layout

    AirPointerX/
    ├── .github/workflows/android.yml
    ├── app/src/main/AndroidManifest.xml
    ├── app/src/main/java/com/cfstudio/airpointerx/
    │   ├── MainActivity.java
    │   ├── accessibility/TvAccessibilityService.java
    │   ├── network/ControlServerService.java
    │   ├── network/NsdDiscovery.java
    │   ├── network/RemoteClient.java
    │   ├── ui/TouchpadView.java
    │   └── ui/UiKit.java
    ├── docs/
    ├── CONTRIBUTING.md
    ├── LICENSE
    └── SECURITY.md

## Roadmap

- [x] Android phone + TV receiver project structure
- [x] mDNS receiver discovery
- [x] 30-second one-time pairing PIN
- [x] Touchpad pointer movement and gesture controls
- [x] Accessibility-based text insertion
- [x] TV receiver foreground service
- [x] Dark native UI and app icon
- [x] README diagrams and animated visual preview
- [ ] End-to-end testing on real Android TV / Google TV models
- [ ] Encrypted authenticated transport and device-key pinning
- [ ] Additional manufacturer-specific receiver integrations
- [ ] More advanced keyboard editing, media keys, and pointer settings

## Contributing

Bug reports, tested device reports, and pull requests are welcome. Include TV brand/model, Android TV version, phone model, Android version, and the exact feature tested. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

MIT License. See [LICENSE](LICENSE).

---

<p align="center"><img src="docs/airpointerx-demo.svg" width="900" alt="Animated AirPointerX overview"><br><b>AirPointerX — Your Phone. Your TV. One Control.</b></p>
