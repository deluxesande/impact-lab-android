# OnlyFarmers — UI progress

**Stack**: Jetpack Compose · Navigation Compose 2.8.9 · Material3 · AGP 9.3.1 · Kotlin 2.1.0 · Compose BOM 2024.12.01  
**Rule**: Native Android UI stays custom; backend integration targets existing `impact-lab` API routes only, no Clerk UI screens.  
**Build status**: ✅ assembleDebug passing (only AutoMirrored deprecation warnings, no errors)

---

## All screens built

### Shared / entry
| Screen | Route | File |
|--------|-------|------|
| Splash / role picker | `splash` | `ui/screens/SplashScreen.kt` |
| Onboarding (3 slides, AnimatedContent) | `onboarding` | `ui/screens/OnboardingScreen.kt` |
| Auth (email + password + Google) | `auth/{role}` | `ui/screens/AuthScreen.kt` |
| Sign up (name + email + password) | `signup/{role}` | `ui/screens/SignUpScreen.kt` |
| Location picker | `location_picker` | `ui/screens/LocationPickerScreen.kt` |
| Help & FAQ (accordion, bilingual) | `help_faq` | `ui/screens/HelpFAQScreen.kt` |

### Consumer (light ConsumerBg theme)
| Screen | Route | File |
|--------|-------|------|
| Home (grid, AI Basket banner) | `consumer/home` | `ui/screens/consumer/HomeScreen.kt` |
| Search (live filter, BasicTextField) | `consumer/search` | `ui/screens/consumer/SearchScreen.kt` |
| Product Detail | `consumer/product/{name}` | `ui/screens/consumer/ProductDetailScreen.kt` |
| Cart (state-based items, remove-on-qty=1, empty state) | `consumer/cart` | `ui/screens/consumer/CartScreen.kt` |
| Checkout (slot picker, payment methods, M-Pesa hint) | `consumer/checkout` | `ui/screens/consumer/CheckoutScreen.kt` |
| Tracking (live map placeholder + timeline) | `consumer/tracking` | `ui/screens/consumer/TrackingScreen.kt` |
| AI Chat | `consumer/ai_chat` | `ui/screens/consumer/AiChatScreen.kt` |
| Orders (history + empty state) | `consumer/orders` | `ui/screens/consumer/ConsumerOrdersScreen.kt` |
| Order Detail (items, timeline, rider card) | `consumer/order/{ref}` | `ui/screens/consumer/OrderDetailScreen.kt` |
| Account (settings, Help & FAQ wired) | `consumer/account` | `ui/screens/consumer/AccountScreen.kt` |
| Notifications (unread dot, mark-all-read) | `consumer/notifications` | `ui/screens/consumer/NotificationsScreen.kt` |

### Farmer (dark BoardInk theme)
| Screen | Route | File |
|--------|-------|------|
| Dashboard (rate card → RateHistory, notif bell) | `farmer/dashboard` | `ui/screens/farmer/DashboardScreen.kt` |
| Rate History (bar chart, 1W/1M/3M switcher, AI insight) | `farmer/rate_history` | `ui/screens/farmer/RateHistoryScreen.kt` |
| New Listing (form + AI weigh) | `farmer/new_listing` | `ui/screens/farmer/NewListingScreen.kt` |
| Orders (stacked card, accept/reject, completed rows → detail) | `farmer/orders` | `ui/screens/farmer/OrdersScreen.kt` |
| Farmer Order Detail (buyer card, items, payout, payment settled) | `farmer/orders/{ref}` | `ui/screens/farmer/FarmerOrderDetailScreen.kt` |
| Earnings (bar chart, payout history) | `farmer/earnings` | `ui/screens/farmer/EarningsScreen.kt` |
| Listings (filter chips, stats strip, FAB → NewListing) | `farmer/listings` | `ui/screens/farmer/FarmerListingsScreen.kt` |
| Profile / Account tab (stats, See all → Listings, Help & FAQ wired) | `farmer/profile` | `ui/screens/farmer/FarmerProfileScreen.kt` |
| Notifications | `farmer/notifications` | `ui/screens/farmer/FarmerNotificationsScreen.kt` |

---

## Navigation wiring summary

- `NavGraph.kt` — global `var lang by remember { mutableStateOf("EN") }`, passed to all screens
- `LangPill` component — `onDark: Boolean` for dark/light variant
- `ConsumerBottomNav` — 5 tabs: Home, Search, Basket (badge), Orders, Account
- `FarmerBottomNav` — 4 tabs: Home/Nyumbani, Orders/Oda, Pesa, Account/Akaunti

Key wiring added across sessions:
- Splash → Onboarding ("New here?" link)
- Sign-in "Create account" link → SignUp
- SignUp "Sign in" link → Auth
- Home header location row → LocationPicker
- Checkout "Change" button → LocationPicker
- Dashboard rate card (FarmLime) → RateHistory
- Consumer Account "Help & FAQ" row → HelpFAQ
- Farmer Profile "Help & FAQ" row → HelpFAQ
- OrdersScreen completed rows → FarmerOrderDetail
- ProductDetail add-to-basket → Cart (fixed: was popBackStack)
- Cart → Checkout → Tracking (with `popUpTo(Cart) { inclusive = true }`)
- ConsumerOrders rows → OrderDetail
- Dashboard avatar → FarmerProfile
- Dashboard bell → FarmerNotifications
- FarmerProfile "See all" → FarmerListings
- FarmerListings FAB → NewListing
- FarmerListings listing card → NewListing (edit flow)
- FarmerNotifications card → FarmerOrders
- ConsumerNotifications card → ConsumerOrders
- OrdersScreen Reject → popBackStack, Accept → FarmerDashboard

---

## Key architectural decisions

- **Backend integration** — Android-only integration with existing `impact-lab` API contract. Uses native `HttpURLConnection`, `BuildConfig.API_BASE_URL` defaulting to `https://farm.server.trysalesense.online`, `INTERNET` permission, and the backend's existing dev headers (`x-dev-user-id`, `x-dev-role`) for Android session context. No backend repo edits; no Clerk UI screens.
- **Auth is email + password + Google UI** — email/password and Google buttons create an Android session identity from the custom Compose screens; backend-backed screens load their own data and fall back only when that hosted feature is unavailable. Sign-up has its own Compose screen (`signup/{role}`).
- **No role badge pills, no eyebrow text** (CLAUDE.md rules)
- **CartScreen** — `items` is `mutableStateOf(initialCartItems)` inside the composable; minus button becomes delete icon at qty=1 and calls `onRemove()`; empty state shows shopping bag icon + "Shop now" CTA
- **Empty states present in**: CartScreen, ConsumerOrdersScreen, SearchScreen, FarmerListingsScreen
- **Camera (NewListingScreen)** — tap zone launches native Android camera capture via `ActivityResultContracts.TakePicture`, writes to app cache through FileProvider, then shows captured/check state and AI bar result.
- **Voice/mic pattern** — shared `MicRecordButton` requests `RECORD_AUDIO`, records AAC `.m4a` files to app cache with `MediaRecorder`, toggles FarmLime bg + inverted tint while recording, and stops/releases on second tap or dispose. Present on: NewListingScreen (header), DashboardScreen, OrdersScreen (voice row), EarningsScreen (header), RateHistoryScreen (header), FarmerNotificationsScreen (header), FarmerOrderDetailScreen (header), FarmerProfileScreen (header), HomeScreen (AI Basket banner), AiChatScreen (input bar)
- **Consumer Home** — loads `/api/consumer/listings` from the hosted backend first; if that backend feature is unavailable, it clearly labels and shows mock produce fallback.
- **Farmer Listings** — loads `/api/farmer/listings` from the hosted backend first; if that backend feature is unavailable, it clearly labels and shows mock listing fallback.
- **New Listing publish** — posts to `/api/farmer/listing` and shows backend errors inline.
- **Phone call button pattern** — `var calling by remember { mutableStateOf(false) }`; bg toggles on tap. Present on: OrderDetailScreen (consumer rider card), FarmerOrderDetailScreen (buyer card)
- **Dashed borders** — `drawBehind + PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)`
- **Stacked card shadow** in OrdersScreen — `drawBehind` with explicit Offset/Size math
- **No nested scrollable containers** �� outer `Column(verticalScroll)` + `.chunked(2)` row pairs for all grids

---

## Color tokens (ui/theme/Color.kt)
```
BoardInk   #131710   (farmer dark bg, primary text)
Cream      #F3F0E4   (farmer text on dark)
ConsumerBg #FBFAF6   (consumer screen bg)
LightSurface #F4F2EC (cards on ConsumerBg)
FarmLime   #99CD42   (farmer accent)
BuyerGreen #2D9A3A   (consumer accent / CTA)
SavingsOrange #CD5524
TextMuted  #8A8779
TextSubtle #6D6A5E
TextOnDarkMuted #9AA78A
```

---

## What's genuinely left (if anything)

All screens are built, wired, and interactive. Camera capture, mic recording, hosted backend hooks, and selective mock fallback for unavailable backend features are now in place. Possible next phases:
- **Animations** — shared element transitions (Home → ProductDetail), list entrance animations
- **Onboarding gate** — first-launch detection (SharedPreferences → skip Splash for returning users)
- **Accessibility pass** — content descriptions, min tap targets, contrast check
- **Production auth** — replace dev-bypass headers with the backend's production mobile auth/token strategy when available, including real Google OAuth token exchange.
