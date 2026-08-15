# Empty-state components

## Context

The app has no consistent way to show "nothing here yet." Two screens (Cart, ConsumerOrders) built one-off empty states inline; the rest either show a bare line of text or nothing at all. Separately, every list currently backing these screens (`notifications`, `farmerNotifications`, `aiBasketItems`, `sparkHeights`, `weekBars`, `periods`, `produceList`, etc.) is a hardcoded `emptyList<T>()` — none of these screens call `OnlyFarmersApi` yet. That API-wiring gap is explicitly **out of scope** for this change (confirmed with user); this plan only adds the missing/inconsistent visual treatment for the empty case, which today is also the *only* case since nothing is wired up.

Outcome: one reusable `EmptyState` composable, used everywhere a list or chart can be empty, with consistent Material icon + message + optional CTA styling across both the light consumer theme and dark farmer theme.

## Component: `EmptyState`

New file: `app/src/main/java/com/example/onlyfarmers/ui/components/EmptyState.kt` (alongside the existing `LangPill.kt`, `ConsumerBottomNav.kt`, etc. in that directory).

Modeled directly on `CartScreen.kt`'s existing empty-basket block (72dp rounded icon box, `titleMedium` ExtraBold title, `bodySmall` subtitle, optional rounded CTA pill) — that's the Material-icon-in-box pattern the user picked over ConsumerOrdersScreen's emoji pattern.

```kotlin
@Composable
fun EmptyState(
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    title: String,
    titleColor: Color,
    subtitle: String? = null,
    subtitleColor: Color = titleColor,
    ctaLabel: String? = null,
    ctaBackground: Color = BuyerGreen,
    ctaTextColor: Color = Color.White,
    onCtaClick: () -> Unit = {},
    modifier: Modifier = Modifier,
)
```

All colors are passed in (no baked-in theme branching) so it works for both the light consumer surfaces (`ConsumerBg`/`LightSurface`/`BoardInk`/`TextMuted`/`BuyerGreen`) and dark farmer surfaces (`BoardInk` bg/`FarmLime` accent/`TextOnDark`/`TextOnDarkMuted`) — matching how every existing screen already imports and threads theme colors today. `ctaLabel == null` renders no button.

## Screens to change

**Retrofit (visual output unchanged, dedupes existing code):**
- `consumer/CartScreen.kt` — replace inline empty-basket block with `EmptyState(icon = Icons.Rounded.ShoppingBag, ctaLabel = "Shop now"/"Nunua sasa", onCtaClick = { navigate to ConsumerHome })`.
- `consumer/ConsumerOrdersScreen.kt` — replace emoji block with `EmptyState(icon = Icons.Rounded.ShoppingBag, ctaLabel = "Browse fresh produce"/"Tafuta mazao mapya", onCtaClick = { navigate to ConsumerHome })`.

**No CTA (passive — nothing to navigate to):**
- `consumer/NotificationsScreen.kt` — `icon = Icons.Rounded.Notifications`, title "No notifications yet" / "Hakuna arifa bado", subtitle about order updates.
- `farmer/FarmerNotificationsScreen.kt` — same icon, dark-theme colors, "No notifications yet" / "Hakuna arifa bado".
- `consumer/HomeScreen.kt` — upgrade the existing bare-text block (line ~299) to `EmptyState(icon = Icons.Rounded.Agriculture)`, keep existing copy ("No produce listed yet." / "Hakuna mazao bado."). No CTA — consumer can't add produce.
- `consumer/SearchScreen.kt` — upgrade the existing 🔍-emoji block (line ~226) to `EmptyState(icon = Icons.Rounded.Search)`, keep existing dynamic copy (`"Nothing found for \"$query\""`). No CTA — this is a filtered-empty, not a data-empty; a button doesn't make sense here.
- `consumer/AiChatScreen.kt` — inside the "AI response card," when `basketItems.isEmpty()`, swap the item rows for `EmptyState(icon = Icons.Rounded.AutoAwesome, subtitle = "Ask me to find produce and I'll build your basket here" / Swahili)`. No CTA — the chat/mic input is already visible on-screen below; a duplicate button would be redundant.

**With CTA (a clear next action exists):**
- `farmer/FarmerListingsScreen.kt` — upgrade the existing bare-text block (line ~204) to `EmptyState(icon = Icons.Rounded.LocalOffer, ctaLabel = "Add your first listing"/"Ongeza orodha yako ya kwanza", onCtaClick = { navigate to Screen.NewListing.route })`. (Reinforces the screen's existing FAB, doesn't replace it.)
- `farmer/DashboardScreen.kt` — where `sparkHeights` is drawn, if empty replace the sparkline card with `EmptyState(icon = Icons.Rounded.TrendingUp, title = "No sales data yet", ctaLabel = "Create your first listing", onCtaClick = { navigate to Screen.NewListing.route })`.
- `farmer/EarningsScreen.kt` — where `weekBars` is drawn, if empty replace the bar-chart card with `EmptyState(icon = Icons.Rounded.AccountBalanceWallet, title = "No earnings yet", ctaLabel = "Create your first listing", onCtaClick = { navigate to Screen.NewListing.route })`.
- `farmer/RateHistoryScreen.kt` — where `periods`/`data` is drawn, if `periods.isEmpty()` replace the rate-history chart card with `EmptyState(icon = Icons.Rounded.History, title = "No rate history yet", ctaLabel = "Create your first listing", onCtaClick = { navigate to Screen.NewListing.route })`.

All copy is bilingual (EN/SW `if (lang == "EN") ... else ...`), following the pattern every screen already uses.

**Explicitly out of scope:** `farmer/OrdersScreen.kt` already has its own minimal "No live orders"/"No incoming orders" fallback baked into a single hero-card layout (not a list), which doesn't fit the `EmptyState` shape — left as-is.

## Verification

- `./gradlew compileDebugKotlin` (or a full build) to confirm all 12 files compile — new composable + 11 call sites.
- Since every backing list is currently a hardcoded `emptyList()`, every changed screen already renders its empty state by default with no setup needed — visually walk each of the 11 screens (light consumer theme: Notifications, Home, Search, AiChat, Cart, ConsumerOrders; dark farmer theme: FarmerNotifications, FarmerListings, Dashboard, Earnings, RateHistory) and confirm: icon/box renders, EN and SW copy both display correctly (toggle language pill), CTA buttons navigate where expected (New Listing screen or Consumer Home), and no-CTA screens show no button.
