# PVUL CINEMA

Native Android TV / Google TV / Fire TV / Android cinema application.

## Native authorized web playback bridge

The app now includes a first native WebView-to-Media3 playback bridge for public, authorized providers:
- ARD Mediathek
- ZDF
- ARTE
- 3sat
- phoenix
- KiKA
- media.ccc.de
- Internet Archive

The browser observes explicit HLS (.m3u8) and DASH (.mpd) manifest requests made by an allowlisted provider page, retains ordinary playback request headers (User-Agent, Referer, Origin), and offers playback in AndroidX Media3 ExoPlayer. Pop-up windows are disabled.

This is a constrained first implementation, not a clone of every Anant Play feature. It does not extract protected embeds, inspect hidden player endpoints, bypass Cloudflare, defeat authentication/paywalls, or circumvent DRM. Unsupported sites are deliberately rejected by the allowlist.

## Build

GitHub Actions builds a debug APK on pushes, pull requests, or manual dispatch. The artifact is named `PVUL-CINEMA-debug`.

## Current limitations

- Demo catalog entries are not yet linked automatically to provider search results.
- Stream detection requires the authorized provider page to request a direct HLS/DASH manifest visible to Android WebView.
- Provider-specific subtitle, language, episode, and server selection are not yet implemented.
- Device playback validation is still required on Android TV / Fire TV.
