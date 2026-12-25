# Q25 Trackpad Enhanced

Trackpad controls for the Zinwa Q25, an Android restomod of the BlackBerry Classic Q20.

<p align="center">
  <a href="https://ko-fi.com/astroboii47">
    <img src="https://raw.githubusercontent.com/astroboii47/Commander/main/docs/assets/kofi-button.png" height="36" alt="Support Q25 Trackpad Enhanced on Ko-fi">
  </a>
</p>

This project is a fork of [shroyertech/Q25TrackpadCustomizer](https://github.com/shroyertech/Q25TrackpadCustomizer), based on upstream release `v1.4.2`.

## Features

- Mouse, keyboard, scroll wheel, and direct touch-scroll modes
- Mouse-mode scroll clutch: hold the trackpad button and move to scroll
- Optional clutch auto-scroll with adjustable speed
- Independent vertical and horizontal clutch controls
- Separate cursor, scroll wheel, and direct-scroll sensitivity settings
- Optional trackpad-button mode switching and mouse tap-to-click
- Configurable quick-toggle mode cycle
- Persistent mode notification
- Settings backup and restore

The fork uses global modes rather than per-app mode rules.

## Download

Install the latest APK from the [Releases page](https://github.com/astroboii47/Q25TrackpadCustomizer/releases/latest).

## Requirements

- Zinwa Q25 running Android 14 or later
- Android Accessibility Service enabled for the app
- [Shizuku](https://shizuku.rikka.app/) running (wireless debugging or ADB; no root needed)

Shizuku's shell access is used to:

- read and write `/proc/q20_switch_key_mouse`
- read the trackpad input device under `/dev/input`
- create virtual mouse, keyboard, and touchscreen devices through `/dev/uinput`
- start and stop the bundled native input helper

Without root, Shizuku has to be started again after each reboot.

## Setup

1. Install the APK from the Releases page.
2. Start Shizuku, open the app, and allow Shizuku access when asked.
3. Enable the accessibility service using **Settings > Initial setup > Accessibility service setup**.
4. If Android blocks the service, open the app's system App Info page, choose **Allow restricted settings**, then enable the service again.
5. Choose the active trackpad mode at the top of the app's Settings page.

## Mouse Scroll Clutch

Enable **Mouse mode scroll clutch** in Settings, then use it from Mouse mode:

- Press and release without moving to click.
- Press and hold the trackpad button, then move on the trackpad to scroll instead of moving the cursor.
- Keep holding and move in either direction to continue scrolling.
- Release the button to stop scrolling and return to normal cursor movement.
- Enable auto-scroll if scrolling should continue while the button remains held.
- Horizontal scrolling and direction inversion are optional.

Trackpad-button mode switching and the scroll clutch are mutually exclusive because both use the same physical press.

## Quick Toggle

The Quick Toggle shortcut can be triggered by the launcher shortcut, the optional trackpad-button setting, or a broadcast from an automation app such as Key Mapper.

Broadcast action:

```text
tech.shroyer.q25trackpadcustomizer.custom.action.QUICK_TOGGLE
```

Package:

```text
tech.shroyer.q25trackpadcustomizer.custom
```

Receiver:

```text
tech.shroyer.q25trackpadcustomizer.QuickToggleReceiver
```

The active-mode selector changes the current and default mode immediately. The Quick Toggle checkboxes only choose which modes the shortcut cycles through.

## Building

The project builds with Android Studio or the Gradle wrapper. The native helper requires the Android NDK.

```sh
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## License

See [LICENSE](LICENSE).

## Attribution

- Original project: [shroyertech/Q25TrackpadCustomizer](https://github.com/shroyertech/Q25TrackpadCustomizer)
- App icon by WhoCon from [Flaticon](https://www.flaticon.com/free-icons/toggle)
