# bishPLAY

bishPLAY is a personal reskin of [NuvioTV](https://github.com/NuvioMedia/NuvioTV) (GPL-3.0),
styled to match the bishMEDIA Android TV home screen.

- App id `com.bish.play`, so it installs alongside the official Nuvio app.
- Theme: `bishPLAY` (ink surfaces, Bishmas colours, yellow focus) and the Outfit font
  (SIL Open Font License, see `third_party/Outfit-OFL.txt`).
- Every push to `dev` builds signed APKs and publishes a release. Install or update on the TV from
  `https://github.com/perhamface/bishplay/releases/latest/download/bishplay-universal.apk`,
  or let the in-app updater find new releases.
- Nuvio account sync is not available (its server keys are private). Add addons on the TV or with its QR code.
- `signing/bishplay-release.jks` is a sideload-only key kept in the repo so every build can update the last one.
