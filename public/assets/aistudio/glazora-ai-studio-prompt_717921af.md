# Glazora: AI Studio build prompt

Attach your `prince-developz-_splash.html` file in Google AI Studio, then paste everything below.

---

Build a native Android app called **Glazora – Liquid Glass Widgets** (package `com.princedevelopz.glazora`) by Prince Developz. Use Kotlin, Jetpack Compose for the app, and Jetpack Glance / RemoteViews for home screen widgets. minSdk 26, latest stable targetSdk. Work offline except for ads and billing.

## How to work
Build in phases. After each phase, make sure the project compiles, list what was done, and wait for me to say NEXT. Never show a button or widget that does nothing.

1. Splash screens, theme, navigation, home gallery
2. Widgets and customisation editor
3. Ads and daily rewards
4. Premium, settings, testing, release APK/AAB

## Launch flow
1. **Developer splash:** show the attached HTML file exactly as designed, full screen in a WebView, bundled in assets. Bundle the Cinzel font locally, allow audio autoplay, move on after 5.5 seconds.
2. **App splash:** "Glazora" wordmark on a dark gradient, a glass tile sliding into place with a light sweep, tagline "Your screen, in glass", 1.5 seconds.
3. Home screen.

## Design: liquid glass
Dark gradient backgrounds, translucent panels, thin bright borders, top highlight reflection, soft shadow, large rounded corners, spring animations. Use real blur in the app preview on Android 12+, with a translucent fallback. Home screen widgets cannot blur the wallpaper, so simulate glass with layered gradients and highlights.

## Widgets (at least 3 designs each)
- **Digital clock:** 12/24h, date, day
- **Analog clock:** different dials and hands
- **Quick tools:** torch, Wi-Fi, Bluetooth, mobile data, aeroplane mode, all in one panel and as single buttons
- **Search bar:** opens web search and voice search (no copied Google logo)
- **Music player:** title, artwork, play/pause, next, previous for the active player (ask for notification access)
- **Photo:** single photo or slideshow using the system photo picker
- **Net speed:** live up/down speed, optional foreground service with notification
- **Data usage:** today and this month (ask for usage access)
- **Battery** and **Calendar/date**

## Android limits (follow exactly)
- Torch toggles directly using CameraManager; hide it if there is no flash.
- Wi-Fi, mobile data, Bluetooth and aeroplane mode cannot be silently switched by normal apps. Tapping opens the matching system panel or settings screen. The widget shows the real state where Android allows it.
- Ask each permission only when its widget is added, explain why, and handle refusal.

## Customisation editor
Live preview with: design, size preset (1x1, 2x1, 2x2, 4x1, 4x2, 4x4), colour presets and custom colour picker, gradient, transparency, corner radius, border glow, font, text size, icon size. All widgets must be resizable on the home screen and adapt their layout. "Add to Home Screen" uses requestPinAppWidget, with manual instructions if the launcher does not support it. Each placed widget keeps its own settings, saved with DataStore, and survives reboot.

## Ads (Google AdMob, test IDs only for now)
- App ID: `ca-app-pub-3940256099942544~3347511713`
- **Banner:** fixed at the bottom of app screens, never covering buttons, never inside a widget. No ads on splash screens. ID `ca-app-pub-3940256099942544/9214589741`
- **Interstitial:** only after a customised widget is saved and confirmed, at most once every 2 minutes. ID `ca-app-pub-3940256099942544/1033173712`
- **Rewarded:** only when the user taps to watch. ID `ca-app-pub-3940256099942544/5224354917`
- Add the Google UMP consent flow. Keep all ad IDs in one config file.

## Daily streak rewards
One rewarded ad per day counts toward a streak. Missing a day resets it. Show a 7-day progress screen.
- Day 1: one premium design for 24 hours
- Day 3: all premium colours for 3 days
- Day 7: all premium widgets for 7 days

Grant only after the reward callback. When a reward expires, placed widgets stay working but premium editing locks.

## Premium (Google Play Billing)
- Products: `glazora_monthly` (subscription) and `glazora_lifetime` (one-time)
- Premium removes all ads and unlocks every widget, design and colour
- Free users get at least 1 design of every widget type
- Show prices from Play, include Restore Purchases and Manage Subscription, and handle pending, cancelled and expired purchases

## Other screens
Home (categories, search, favourites), My Widgets, Rewards, Premium, Settings (theme, permissions, restore, privacy policy, developer page uniqueprince02.github.io).

## Quality
Support phones and tablets, portrait and landscape, and different launchers. Keep battery use low. No crashes when permissions or hardware are missing. Start with Phase 1.
