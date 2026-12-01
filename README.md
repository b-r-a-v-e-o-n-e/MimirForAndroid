# YggChat Android

![YggChat](artwork/yggchat-logo.svg)

Peer-to-peer messenger over Yggdrasil. Text and multimedia chats, contacts, groups, voice calls, local profiles, backups, themes and language selection.

## Downloads

[GitHub Releases](https://github.com/b-r-a-v-e-o-n-e/yggchat-android/releases) · [Android](https://github.com/b-r-a-v-e-o-n-e/yggchat-android) · [Desktop](https://github.com/b-r-a-v-e-o-n-e/yggchat-desktop)

## Build

Use the existing Gradle wrapper, Java 17 and the SDK specified in app/build.gradle. Run `./gradlew assembleDebug testDebugUnitTest`. For release publication use a permanent signing key, the existing CI secret and tag v2.0.0.

## License and acknowledgements

See LICENSE and upstream dependency license files. Existing protocol, native interfaces and data paths remain compatible; they are not public product branding.
