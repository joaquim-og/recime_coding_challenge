# Recipe Box

My submission for the ReciMe Android coding challenge: a native Android app, in Kotlin and Jetpack Compose, to browse, search and filter cooking recipes. The data comes from a bundled JSON file served through a mock HTTP API, so the app is written exactly as it would be against a real backend.

<table>
  <tr>
    <td><img src="docs/screenshots/search-light.jpg" width="240" alt="Recipe list with a text search, light theme"></td>
    <td><img src="docs/screenshots/detail-polish-light.jpg" width="240" alt="Recipe detail with photo, ingredients and steps"></td>
    <td><img src="docs/screenshots/search-dark.jpg" width="240" alt="Recipe list with a text search, dark theme"></td>
  </tr>
  <tr>
    <td colspan="3"><img src="app/src/test/snapshots/RecipeBrowserSnapshotTest.browser_foldable_unfolded_two_pane.png" width="736" alt="List and detail side by side on an unfolded foldable"></td>
  </tr>
</table>

The three phone images are emulator screenshots. The two-pane image is one of the snapshot test baselines, which draw the photo placeholder on purpose so they stay deterministic.

## What it does

| Brief | In the app |
|---|---|
| Kotlin + Jetpack Compose | Single-activity Compose app, no XML layouts |
| Recipe model: title, description, servings, ingredients, instructions, dietary attributes | [`Recipe.kt`](app/src/main/java/com/joaquim/recimechallenge/recipes/domain/Recipe.kt) |
| Data from a bundled JSON, structured as if it came from a real API | [`recipes.json`](app/src/main/assets/recipes.json) (24 recipes) served by a Ktor `MockEngine`. The repository makes ordinary HTTP calls |
| List or grid of recipes | Adaptive grid, with list and detail side by side on foldables and tablets |
| Search endpoint with optional filters: vegetarian, servings, include / exclude ingredients, instruction text | `GET /recipes/search`, see [Search API](#search-api) |
| Target the latest stable SDK, minSdk 26+ | `compileSdk` 37, `targetSdk` 37, `minSdk` 28 |
| Compose previews | Screens and components are previewed through two shared annotations, `@ScreenPreviews` and `@ComponentPreviews` |
| Builds with `./gradlew assembleDebug` | Yes, and CI runs it on every push |

## Beyond the brief

| What I added | Why |
|---|---|
| Saved recipes with Room: save toggle, saved mark, saved-only filter | ReciMe is about saving recipes, so I wanted to show local persistence, not only a read-only catalog. |
| CI on GitHub Actions: lint, build, unit tests, snapshot check | It proves the project builds on a clean machine, not only on mine. |
| One branch and [pull request](https://github.com/joaquim-og/recime_coding_challenge/pulls?q=is%3Apr+is%3Aclosed) per feature, small conventional commits, test results (and screenshots for UI) in each pull request | The history shows how the app was built step by step, and it is how I work in a team. |
| Adaptive layout for foldables and tablets, with predictive back | Recipes are read in the kitchen on whatever screen is at hand. |
| Screenshot tests with Roborazzi | UI regressions are caught in CI without an emulator. |
| Search and filters that survive rotation and process death | Losing a typed search is the kind of bug users notice. |
| Error, empty, no-results and no-connection states with retry | The app is structured for a real API, so the failure paths exist and are tested even though the mock never fails. |
| Photos with a placeholder, dark theme, 2x font previews, a photo fade skipped when system animations are off. Bold quantities, numbered steps and a capped text width in the detail | A recipe is read while cooking, so it has to be easy on the eye. |

## Setup instructions

Requirements:

- JDK 17 or newer to start Gradle. The Gradle daemon is pinned to a JDK 25 toolchain in `gradle/gradle-daemon-jvm.properties`, and Gradle downloads it on the first run if it is not installed.
- A recent Android Studio that supports Android Gradle Plugin 9.5.3, or just the command line with the Android SDK (platform 37) installed.

Versions come from [`gradle/libs.versions.toml`](gradle/libs.versions.toml): Gradle 9.9.3 (wrapper), AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.12.00, Ktor 3.6.3, Koin 4.2.2, Room 3.0.3, Coil 3.7.0.

```bash
./gradlew assembleDebug          # build the debug APK
./gradlew installDebug           # install it on a connected device or emulator
./gradlew testDebugUnitTest      # unit tests
./gradlew verifyRoborazziDebug   # compare the UI with the committed snapshot baselines
./gradlew recordRoborazziDebug   # re-record the baselines after an intended UI change
./gradlew ktlintCheck            # lint
./gradlew ktlintFormat           # fix what ktlint can fix
```

To run ktlint before every commit, enable the hook once after cloning:

```bash
git config core.hooksPath .githooks
```

## Architecture overview

One Gradle module, `:app`. Packages are split by feature first and by layer second:

```
com.joaquim.recimechallenge
├── core
│   ├── domain          Result, DataError
│   ├── data            HttpClient factory, safeCall, safeLocalCall, AssetReader, AppJson
│   ├── presentation    UiText, MessageUi, ObserveAsEvents
│   └── designsystem    theme, reusable components, preview annotations
├── recipes
│   ├── domain          Recipe, RecipeQuery, the matching rule, query parameters, RecipeRepository
│   ├── data            DTOs, mapper, KtorRecipeRepository, mock/MockRecipeServer
│   └── presentation    list, detail, browser (adaptive scaffold), components, model
└── saved
    ├── domain          SavedRecipeRepository
    └── data            Room entity, DAO, database, RoomSavedRecipeRepository
```

Koin modules live in a `di` package next to the layer they wire, and are assembled in `RecipesApplication`.

A search, end to end:

```mermaid
sequenceDiagram
    participant UI as RecipeListScreen
    participant VM as RecipeListViewModel
    participant Repo as KtorRecipeRepository
    participant API as MockRecipeServer (Ktor MockEngine)
    participant JSON as assets/recipes.json

    UI->>VM: Action (text or filter change)
    VM->>Repo: search(RecipeQuery)
    Repo->>API: GET /recipes/search?q=...
    API->>JSON: read once
    JSON-->>API: catalog
    Note over API: parse parameters, filter with Recipe.matches
    API-->>Repo: 200 with RecipeDto list
    Repo-->>VM: Result of List of Recipe or DataError.Network
    Note over VM: map Recipe to RecipeCardUi
    VM-->>UI: State
```

**Why one module?** Scope. Two screens and one small data feature do not pay for the build setup of several modules, and a reviewer can read the whole app in one place.

**Boundaries.** The packages are the modules I would cut along. `core` imports nothing from a feature, `saved` depends only on the `recipes` domain model, and I kept one subject per file. Splitting would start with `core`, then `recipes` and `saved` as feature modules.

**Navigation.** There is no navigation library. The adaptive scaffold does the job, and [Navigation](#navigation) explains the tradeoff.

## Search API

The mock server in [`MockRecipeServer.kt`](app/src/main/java/com/joaquim/recimechallenge/recipes/data/mock/MockRecipeServer.kt) answers two routes under the base URL `https://api.recipes.example/`:

- `GET /recipes/search` returns `{ "recipes": [ … ] }`
- `GET /recipes/{id}` returns one recipe, or 404

Search parameters, all optional (defined in [`RecipeQueryParameters.kt`](app/src/main/java/com/joaquim/recimechallenge/recipes/domain/RecipeQueryParameters.kt)):

| Parameter | Type | Meaning |
|---|---|---|
| `q` | text | Case-insensitive match in the title, the description or any instruction step |
| `vegetarian` | `true` / `false` | Only vegetarian, or only non-vegetarian, recipes. The app only ever sends `true` |
| `servings` | integer ≥ 1 | Recipes that serve at least this many |
| `include` | text, repeatable | The recipe must have every one of these ingredients |
| `exclude` | text, repeatable | The recipe must have none of these ingredients |

Example:

```
GET https://api.recipes.example/recipes/search?q=roast&vegetarian=true&servings=4&include=garlic&include=lemon&exclude=peanut
```

An invalid `vegetarian` or `servings` value answers 400, unknown parameters are ignored, and an unreadable catalog answers 500.

To add a filter:

1. Add the field to `RecipeQuery` and one clause to `Recipe.matches` in `RecipeMatching.kt`.
2. Add the parameter name and one line each to `toQueryParameters` and `parseRecipeQuery` in `RecipeQueryParameters.kt`.
3. In the UI, add an action, a chip in `toActiveFilters` (`RecipeListState.kt`) and a control in `FilterSheet.kt`.

## Navigation

The app has two destinations, the list and a recipe, and one argument, the recipe id. [`RecipeBrowser.kt`](app/src/main/java/com/joaquim/recimechallenge/recipes/presentation/browser/RecipeBrowser.kt) holds all of it:

- `rememberListDetailPaneScaffoldNavigator<String>()` keeps the current destination and the recipe id, and saves them across rotation.
- `NavigableListDetailPaneScaffold` decides between one pane and two from the window width, animates the panes and handles predictive back.
- Screens never navigate. A card click is an `Action`, the ViewModel emits `OpenRecipe(id)`, and `RecipeBrowser` calls `navigateTo`. Back works the same way through `NavigateBack`.

Why not Navigation 3:

| | Scaffold navigator (what I use) | Navigation 3 |
|---|---|---|
| Dependencies | None extra. The adaptive library is needed for the two-pane layout anyway | Its runtime and UI artifacts, plus one add-on for the list-detail layout and one for ViewModel scoping |
| Back stack | Owned by the scaffold. Enough for list and detail | A list of keys that I own. The right model from three destinations up |
| ViewModel lifetime | Scoped to the Activity and keyed by recipe id, so each opened recipe stays in memory until the Activity ends | Scoped to the back stack entry and cleared when it is popped |
| Back in two panes | The navigator default, one back press leaves the app | Mine to decide, because I own the back stack |
| Deep links, nested flows | Not supported | A natural fit |
| API stability | Experimental opt-in | The core library is stable. The official setup guide still pins an alpha of the list-detail add-on |

For two destinations the scaffold navigator is less code and one less dependency, and I accepted the ViewModel lifetime as the cost. I would move to Navigation 3 with a third destination, deep links or a nested flow. The move would stay inside `RecipeBrowser.kt`, because no screen or ViewModel knows how navigation is done.

## Key design decisions

**The mock API is a real HTTP contract.** The repository uses a Ktor `HttpClient`. Only the engine is a `MockEngine`, which serves the bundled JSON after a 300 ms delay. Filtering happens on the "server" side, in one pure function (`Recipe.matches`). Moving to a real backend means changing the engine and the base URL. The cost is a little more code than reading the file directly.

**Typed results instead of exceptions.** Repositories return `Result<D, E>` with a `DataError` (`Network` or `Local`), so a ViewModel has to handle failure to compile. `safeCall` and `safeLocalCall` are the only places that catch. Their generic `catch` calls `ensureActive()` first, so a cancelled coroutine is never turned into an error. The cost is a small hand-written `Result` type.

**MVI-style presentation.** Each screen has one immutable `State`, `Action`s going in and one-off `Event`s coming out through a `Channel`. Composables are stateless (`state` + `onAction`), and even navigation is an event. State is exposed with `onStart` + `stateIn(WhileSubscribed(5s))`, so loading starts with the first subscriber and a rotation does not reload. The cost is a few small files per screen.

**Search pipeline.** Typed text is debounced by 300 ms. Filter changes and clearing the text are not. `distinctUntilChanged` drops repeats and `collectLatest` cancels a search that is no longer wanted. The query and the saved-only flag are written to `SavedStateHandle` and the search is run again after process death.

**Adaptive layout without a navigation library.** The Material 3 adaptive scaffold already handles one pane versus two and predictive back, so its navigator is all the navigation this app needs. The comparison with Navigation 3 is in [Navigation](#navigation).

**Saved recipes with Room.** Saving stores a full copy of the recipe as JSON in one row, so the saved list is shown from the database without calling the API, and is filtered with the same `Recipe.matches`. Write failures are typed, with a separate case for a full disk. `saved` is its own package because it is user data with a different source and lifetime from the catalog.

**No use-case layer.** ViewModels call repositories directly. No rule is shared between two callers yet, so a use case would only forward a call.

**A small design system.** Components that know nothing about recipes (such as `SearchField`, `MessageState`, `RemovableChip` and `SwitchRow`) live in `core/designsystem` with the theme, spacing and motion constants. Components that take recipe types stay in `recipes/presentation/components`. The two preview annotations cover phone, dark, foldable folded and unfolded, tablet and a 2x font scale.

**Lint is enforced.** ktlint runs in a pre-commit hook and as the first CI step, and `.editorconfig` keeps the IDE formatter and ktlint in agreement.

**Ready for Kotlin Multiplatform, not built for it.** Domain and data code use only Kotlin, kotlinx, Ktor and Koin. The Android-only seams are known and small: `AndroidAssetReader` (behind the `AssetReader` interface), `SQLiteFullException` in `core/data/SafeLocalCall.kt`, the Room Android driver in `SavedRecipesDataModule.kt`, and string resources in the presentation layer.

## Testing

- **Matching rule and parameters**: `RecipeQueryTest` (table-driven) and `RecipeQueryParamsTest`.
- **Mock server and repository**: `MockRecipeServerTest` and `KtorRecipeRepositoryTest` go through a real `HttpClient`: status codes, malformed JSON, I/O failure, and cancellation.
- **Dataset**: `DatasetCoverageTest` checks that the bundled JSON is complete and that every filter narrows it.
- **ViewModels**: fakes for both repositories, Turbine and a test dispatcher: debounce, error then retry, restore from `SavedStateHandle`, saved filter, save toggle.
- **Room**: `RoomSavedRecipeRepositoryTest` runs on an in-memory database with Robolectric.
- **Snapshots**: 10 Roborazzi baselines in [`app/src/test/snapshots`](app/src/test/snapshots), rendered from the same composables as the previews (phone light and dark, foldable, tablet).

**Why fakes and no mocking library.** A fake is a small real implementation of the repository interface, so a test sets up the exact scenario it wants and then checks what the user would see. `FakeRecipeRepository` returns the result I give it, records every query it receives, and can hold a search open until the test releases it. That is how the tests prove that two keystrokes make one request and that a newer search cancels the one in flight. `FakeSavedRecipeRepository` is a working in-memory store that can also be told to fail. For HTTP, Ktor's `MockEngine` plays the server, so the repository tests run the real client, the real JSON parsing and the real error mapping. With a mocking library the same tests would check which calls were made instead of what the app does, and they would break on every refactor.

Test data lives once in a `testdata` package and helpers in `testutil`. [CI](.github/workflows/ci.yml) runs lint, the build, the unit tests and the snapshot check on every push and pull request.

## Assumptions and tradeoffs

- **Ingredients** match by case-insensitive substring on the ingredient name, so `egg` would also match `eggplant`. Include means all terms, exclude means none.
- **Servings** means "serves at least N". The app offers Any, 2+, 4+ and 6+.
- **Text search** looks in the title, the description and the instructions, not in ingredient names. Ingredients have their own filters.
- **Vegetarian** is the only dietary filter, as in the brief. The other attributes (vegan, gluten-free, dairy-free) are shown as labels.
- **Unknown dietary values** and unknown JSON fields are ignored instead of failing the whole response.
- **Photos** are bundled as assets (24 files, 1.8 MB) and referenced by an `imageUrl` in the JSON. A neutral placeholder is shown when there is none. Remote URLs would need Coil's network artifact.
- **Failed search**: the previous results are cleared and an error with "Try again" is shown, rather than showing stale results under an error.
- **"Clear all"** in the filter sheet and **"Clear filters"** on the no-results screen also turn off the saved-only filter.
- **No catalog cache**: every search is a request. With a mock this costs nothing. With a real API it is the first thing I would change.
- **Colors** are a fixed light and dark scheme, not Material You dynamic color.

## Known limitations

- Not verified with TalkBack or Accessibility Scanner. Content descriptions, headings, live regions and state descriptions are in the code, but I checked them only by reading the code and the UI tree.
- The network error and no-connection states are unit-tested and snapshot-tested, but cannot be triggered in the running app because the API is a mock.
- The saved list works without the API, but opening a recipe always fetches it from the API.
- A failed read of the saved-recipes database has no error state, and a stored row that cannot be decoded is skipped silently. Write failures do show a message.
- The search query is stored in `SavedStateHandle` as a JSON string, and text fields are driven by ViewModel state, so a very fast typist could in theory lose a character.
- Each opened recipe keeps its ViewModel until the Activity ends: a recipe that failed to load keeps its error until "Try again", and a recipe that was scrolled, closed and reopened opens at its previous scroll position.
- Two-pane quirks: one back press leaves the app instead of clearing the selection (the scaffold navigator's default), and with the saved filter on, removing the open recipe from saved scrolls the list back to the top. A phone in landscape is wide enough to show two panes, with a short list, and the keyboard covers most of the content there.
- The adaptive navigation API is still experimental (opt-in), and the snapshot baselines were recorded and verified on macOS only, not on Linux or Windows.
- No pagination, no deep links, English only.

## What I would do next

- A real backend with paging, and an offline cache of the catalog.
- Open saved recipes from the stored copy when the API is unavailable.
- A full TalkBack and Accessibility Scanner pass.
- A navigation library when a third destination appears.
- Split `core`, `recipes` and `saved` into Gradle modules.
- UI tests on an emulator or a Gradle managed device in CI.
- Move domain and data into a Kotlin Multiplatform shared module.

## Credits

Recipe photos are from [Unsplash](https://unsplash.com), used under the Unsplash License. The same table is in [`docs/image-credits.md`](docs/image-credits.md).

| Recipe | File | Photographer | Photo |
|---|---|---|---|
| r01 | `r01.jpg` | Annie Spratt | https://unsplash.com/photos/hV4_DinnR_0 |
| r02 | `r02.jpg` | Rob Wicks | https://unsplash.com/photos/qrleIV6KkfI |
| r03 | `r03.jpg` | Hanna Balan | https://unsplash.com/photos/sf9SCwO3yn4 |
| r04 | `r04.jpg` | Yu Hosoi | https://unsplash.com/photos/yDt8yU-e36E |
| r05 | `r05.jpg` | John Vid | https://unsplash.com/photos/3J8pCaOlpIM |
| r06 | `r06.jpg` | Margarita Shtyfura | https://unsplash.com/photos/ht1UiIuO8E8 |
| r07 | `r07.jpg` | Svitlana | https://unsplash.com/photos/VAbBclifmvY |
| r08 | `r08.jpg` | Melissa Walker Horn | https://unsplash.com/photos/BKSntHf8oiU |
| r09 | `r09.jpg` | K Azwan | https://unsplash.com/photos/qCmoHnvA94o |
| r10 | `r10.jpg` | Andreas Andreas Conrad | https://unsplash.com/photos/8JcSf0Oj3H8 |
| r11 | `r11.jpg` | Zayed Ahmed Zadu | https://unsplash.com/photos/VNYi27uNrxE |
| r12 | `r12.jpg` | Mustafa Sheikhmouss | https://unsplash.com/photos/aDoeZ1Jbg_U |
| r13 | `r13.jpg` | Lara Bellens | https://unsplash.com/photos/BKHhTsvDnZw |
| r14 | `r14.jpg` | jackson kondili | https://unsplash.com/photos/cwpbuelzjJU |
| r15 | `r15.jpg` | Clare Andrews | https://unsplash.com/photos/rBhXooUziZc |
| r16 | `r16.jpg` | Kelly Visel | https://unsplash.com/photos/zXn-amUiMJ4 |
| r17 | `r17.jpg` | Wouter Supardi Salari | https://unsplash.com/photos/uFlXozTlD1U |
| r18 | `r18.jpg` | Doug Bagg | https://unsplash.com/photos/7GO11y7bznw |
| r19 | `r19.jpg` | Vitalii Kyktov | https://unsplash.com/photos/-B_r_W-IEs0 |
| r20 | `r20.jpg` | Healthy Bowl | https://unsplash.com/photos/35RaXZYxQ1M |
| r21 | `r21.jpg` | Teo Zac | https://unsplash.com/photos/oNhDyklA1Rk |
| r22 | `r22.jpg` | Eaters Collective | https://unsplash.com/photos/6rtm6a_aVyE |
| r23 | `r23.jpg` | Christopher Alvarenga | https://unsplash.com/photos/rQX9eVpSFz8 |
| r24 | `r24.jpg` | Frolicsome Fairy | https://unsplash.com/photos/_yTPhCFShOU |

Files are in `app/src/main/assets/images/`.
