# PVUL CINEMA

Native cinema discovery and playback application for Android TV, Google TV, Fire TV and Android mobile devices.

## Product direction

PVUL CINEMA is a TV-first movie and series catalog with a unified player. The app separates metadata/catalog data from playback providers so authorized providers can be added independently.

## Current implementation

- Native Kotlin Android application.
- Jetpack Compose home-screen scaffold.
- German-first UI labels.
- Android TV launcher intent and optional touchscreen support.
- D-pad focus styling for category tiles.
- AndroidX Media3 dependencies included.
- GitHub Actions workflow for debug APK builds.

## Planned modules

- Catalog and metadata repository.
- Movie and series detail screens.
- Search, favorites and watch history.
- Provider registry and adapters for authorized sources.
- Availability checks for supported provider APIs.
- Media3 playback screen and resume position.
- TV/mobile responsive navigation.

## Technology

- Kotlin and Jetpack Compose
- AndroidX Media3 ExoPlayer
- Room (planned)
- TMDB metadata integration (planned; requires API key and license-compliant attribution)

## Build

Pushes to `main`, pull requests and manual workflow dispatch trigger the Android CI workflow.

The workflow uploads `app/build/outputs/apk/debug/app-debug.apk` as the `PVUL-CINEMA-debug` artifact.

## Legal and provider policy

Provider adapters are intended only for services and content that are authorized for the intended use. The application will not bypass DRM, authentication, paywalls or access controls.

## Status

Initial project scaffold. The catalog, provider integrations, detail screens and playback flow are not implemented yet.
