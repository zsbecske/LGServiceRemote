# LG Service Remote

A minimal Android app for sending LG TV service menu IR commands via the device's built-in IR blaster (tested on Poco M3).

## Buttons

| Button | IR Command | Purpose |
|--------|-----------|---------|
| **IN-START** | 0xEF | Enters LG installer/service menu |
| **EZ-ADJUST** | 0xEE | Opens EZ Adjust (geometry/convergence) menu |
| **IN-STOP** | 0x5B | Exits the service menu |

## IR Protocol Details

- **Protocol:** NEC
- **Carrier frequency:** 38 kHz
- **LG device address:** `0x20`
- **Bit order:** LSB first
- **Frame:** Leader (9ms/4.5ms) + Address + ~Address + Command + ~Command + Stop

## How to Build

### Requirements
- Android Studio Hedgehog or newer
- Android SDK 34
- Java 8+

### Steps

1. Open the project root folder in Android Studio
2. Let Gradle sync complete
3. Connect your Poco M3 with USB debugging enabled
4. Run `app` configuration on the device

Or build an APK from the command line:
```bash
./gradlew assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Permissions

The app requests `android.permission.TRANSMIT_IR` — this is a normal (non-dangerous) permission granted automatically at install time. No runtime permission dialog is shown.

## Troubleshooting

- **"No IR emitter found"** — Your device doesn't expose an IR emitter via `ConsumerIrManager`. On Poco M3 this should work fine.
- **TV doesn't respond** — Point the top edge of the phone directly at the TV IR receiver and press the button again. Some LG models require the TV to already be on.
- **Wrong menu opens** — LG command codes vary slightly between TV series (OLED vs LCD, regional firmware). If the codes above don't work, try adjusting `CMD_IN_START` to `0x95` or `0xAB` which are alternatives seen in some LG service documentation.
