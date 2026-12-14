# OVI X — Feature Preservation Checklist

This branch is based on the open Home dashboard PR and is intentionally separate from `main`.
Do not merge this branch or PR #5 until the preservation and device-test checklist is complete.

## Non-negotiable preservation rules
- Keep every existing page route and destination.
- Keep the Home anime hero/video animation, looping playback, SOUND ON/OFF control, and animated fallback.
- Keep the Home Watch & Listen Music and Videos shortcuts.
- Keep existing Game Mode, Smart Auto Optimizer, Floating Game Panel, and all settings.
- Keep existing account, community, media, file, education, marketplace, wallet, VIP, saved, history, support, and admin destinations.
- UI restyling may change layout, colors, spacing, typography, icons, and transitions only when existing behavior remains available.
- New features must be additive. Do not delete or silently disable existing features.

## Existing areas found in MainActivity
- Home and anime hero animation
- Game Mode, Boost, Smart Auto Optimizer
- Games and Apps catalogs
- Reels and Videos & Music
- Community, Messenger, Files, Downloads
- Education, Books & PDF, Admission & Study
- Online, Explore, Tools, Connection Check
- Video & Editing, Photo & Design, Music & Audio
- Social & Communication, Productivity, Wallpapers & Themes
- VIP Zone, Marketplace, Wallet, bKash Payment
- How to Use, Support, Profile, My Account, Login, Settings
- Saved Items, Recent Activity, App History, Activity
- Admin Panel and existing event/offer pages

## Floating Game Panel items found
- Game Mode and DND switches
- FPS preference control
- Sensitivity and Headshot preference controls
- Game launch shortcut
- Android Sound, Display, Battery, Wi-Fi, and Storage settings shortcuts
- Display refresh rate, overall RAM use, battery temperature, and session timer

## Honest capability notes
- Sensitivity and Headshot sliders save local preferences; they do not change a game's internal settings or guarantee better aim.
- The FPS slider is a preference/control UI, not proof of measured or guaranteed in-game FPS.
- RAM is system-wide; battery temperature is the battery sensor.
- Device features depend on Android version, hardware, OEM restrictions, and permissions.

## Required verification before release
- Build debug APK successfully from this branch.
- Compare all existing routes against the base branch.
- Verify the Home animation plays, loops, and SOUND ON/OFF works; verify fallback artwork.
- Verify Music and Videos shortcuts still open.
- Exercise every existing Home shortcut and navigation-menu destination.
- Verify Game Mode, DND, Floating Panel open/close, scrolling, switches, sliders, and settings shortcuts.
- Test on a physical Android device; record device model, Android version, and permission results.
- Do not call the build release-ready until the above checks pass.
