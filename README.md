# CountriesApp

An Android app that fetches countries from the [Countries GraphQL API](https://countries.trevorblades.com/), lists them on a Jetpack Compose screen with search/filter, and shows details on an XML screen.

## How to run

1. Open the project root in Android Studio (or run headless with the commands below).
2. Requirements: JDK 11+, Android SDK platform 37 installed, min device/emulator API 24+.
3. No API key or `local.properties` setup needed — the Countries GraphQL API is public. Apollo codegen runs automatically from the schema checked into `app/src/main/graphql`.
4. Build/install: `./gradlew installDebug` and click the app to open, or just hit Run in Android Studio.
5. Run unit tests: `./gradlew testDebugUnitTest`.

## Assumptions

- No pagination — since the full country list which has 250 entries only comes back in a single query, so it's rendered as one `LazyColumn` with no paging.
- No auth is required by the API.
- The detail screen is reached by passing only the country's code through the `Intent`, then re-fetching full details via a second GraphQL query, rather than serializing the whole object through the `Intent` (see Decision Log #4).
- No local persistence — every screen load hits the network fresh; nothing is cached across process death.

## Limitations

- No offline/cache support; every screen visit re-fetches over the network.
- Search filtering is a plain case-insensitive substring match — no debounce on keystrokes.
- No retry button on error states.
- No dependency injection framework.
- No instrumentation/UI tests — only JVM unit tests.

## What I'd improve with more time

- Add a retry action on error states for both screens.
- Add pull-to-refresh on the list screen — country data (capital, currency, etc.) can change over time, and right now there's no way to manually re-sync short of leaving and re-entering the screen.
- Add real observability — today there's a single generic `Log.e` in `resultOf()` (`UiState.kt`) and nothing else. No structured/tagged events (e.g. distinguishing network vs. not-found errors), no screen-view or search-usage tracking, and no analytics/crash-reporting SDK (Firebase Crashlytics/Analytics or similar) wired in — so none of this would actually surface on a dashboard today.
- Debounce the search input (e.g. 300ms) — not needed at this data size, but good practice.
- Definetly improve the UI like adding back buttons on the top and improving it visually
- (Considered and rejected: caching/sharing data between the list and detail screens. The list query deliberately omits `languages`/`continent` to keep the ~250-country payload lean, so the detail screen needs its own query regardless — a cache would add invalidation complexity without actually avoiding the network call.)
- Add Espresso/Compose UI tests alongside the existing unit tests.

## Decision Log

**1. Why did you choose your architecture?**
Standard unidirectional MVVM: each `ViewModel` exposes a `StateFlow<UiState<T>>`; the UI (Composable or Activity) only ever collects and renders it. A `CountryClient` domain interface sits between the ViewModels and the concrete Apollo implementation, so ViewModels are tested against a `FakeCountryClient` with zero Android framework dependency. It's the idiomatic, easiest-to-test shape for this size of app.

**2. How is UI state managed?**
One sealed `UiState<T>` (`Loading` / `Success` / `Error`) per screen, held in a `StateFlow` in the ViewModel. The list screen additionally holds its own `_searchQuery` `StateFlow` and `combine()`s it with the fetched data into the single `UiState` the UI renders — the UI never has to reconcile "raw data" and "current filter" itself, it just renders one derived state.

**3. Why did you split Compose and XML the way you did?**
Built the main list with live search in Compose. The detail screen is old-school XML with ViewBinding, which lets me show how to launch a traditional activity from a Composable.

**4. Why did you structure your networking layer this way?**
ApolloCountryClient handles the raw data from the web. It uses CountryMapper.kt to clean that data immediately.

**5. How did you implement filtering, and why?**
Country filtering is performed client-side in the CountriesViewModel by `combine()`-ing the full list with a search StateFlow, ensuring search state survives configuration changes and remains unit-testable without UI infrastructure.
Chose client-side over server-side because the API returns the entire ~250-country list in one shot with no matching search argument for capital/currency in its schema — round-tripping to the network per keystroke would add latency for no benefit at this data size. This wouldn't hold up at a much larger dataset (say 100k+ items), where server-side filtering/pagination would be the right call instead.

**6. What tradeoffs did you make due to time constraints?**
 skipped retry-on-error UI ; skipped debounce on search input; removed the detail screen's `ScrollView` for a cleaner centered layout at the cost of overflow safety; and wrote only unit tests (no instrumentation/UI tests), to stay focused on the "logic" the exercise weighted most heavily.

## Walkthrough Notes

**Which file/class best reflects your engineering approach, and why?**
`CountriesViewModel.kt` — CountriesViewModel centralizes state management by using `combine()` to derive the UI state from the data layer via CountryClient, ensuring a highly testable architecture that minimizes mutable state and UI surface area.

**What is the most fragile or incomplete part of your implementation?**
Error handling has no recovery path in the UI — a user who hits a network error is stuck until they leave and re-enter the screen. Related: the detail screen assumes its content always fits on-screen without scrolling, which is fine for the current 6 short fields but fragile against future growth.

**Note on package structure:** originally `MainActivity`/`CountryDetailActivity` sat at the top-level package while everything else (`data/`, `domain/`, `ui/`) was organized by layer, and `UiState` was nested under `ui/countries` despite being generic and not countries-specific. Both were cleaned up: the two Activities now live in `ui/countries/` next to the ViewModels they drive, and `UiState` moved up to the shared `ui/` package.

## Unit Testing Notes

**What I tested:** filtering logic - case-insensitive match across name/capital/currency, blank query, no-match query, multi-field match ; ViewModel state transitions (loading→success, loading→error, not-found) in `CountriesViewModelTest` and `CountryDetailViewModelTest`; and GraphQL→domain mapping, including null→`""` defaulting and nested language/continent extraction, in `CountryMapperTest`.

**Why these areas:**  these areas are the ones genuinely where bugs would hide here — filtering has real edge cases, ViewModel state is exactly what the UI renders from, and mapping is the seam where the GraphQL schema's optionality meets the app's non-null domain models.

**What I'd add with more time:** a test confirming `loadCountries()`/`loadCountry()` retry actually clears a prior error state; and a test around rapid successive `onSearchQueryChange` calls to confirm no stale/out-of-order state emissions.

## AI Usage Note

- **Where it helped:** scaffolding and iterating on the app with Claude Code —  converting the detail screen from `FrameLayout` to `ConstraintLayout`, removing the `ScrollView`, and writing the unit test suite. Helping with Readme doc
- **What I changed/accepted:** I asked claude to review my code on SOLID principles, clean code, Testability , exception handling and accepted the suggestion it made.
- **How I verified correctness:** ran `./gradlew testDebugUnitTest` (all tests passing) and `./gradlew compileDebugKotlin` after each structural change, and manually checked the layout/build output to confirm no dangling view-binding references (e.g. `contentGroup`) after restructuring the XML.
