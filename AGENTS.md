# Recipe_owner — Android life-tracking app

## Stack
- Kotlin + Jetpack Compose + Material 3
- MVVM (manual `ViewModelProvider.Factory`, no DI framework)
- Room 2.8.4 (KSP), database name `food_database`, version **8**
- Image loading: Coil 2.7.0
- Only `material-icons-core` — extended icons are NOT available

## Build & Run
```powershell
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```
Java 11 required. Compose BOM 2024.09.00. Min SDK 24.

## Database
- Manual migrations only (no `fallbackToDestructiveMigration` in release)
- 7 migrations: 1→2→3→4→5→6→7→8
- Tables: `food_table`, `food_image_table`, `category_table`
- Adding columns = `ALTER TABLE ... ADD COLUMN`. Changing schema = create temp, copy, drop, rename.
- When changing `CategoryEntity`, bump DB version AND add a migration. If Entity-expected schema differs from migration output, Room throws at runtime.

## Icons — Only Core Set Available
`Icons.Default.*` is limited. Commonly available: `Add`, `Close`, `Delete`, `Edit`, `Search`, `Home`, `Person`, `Star`, `List`, `DateRange`, `Menu`, `KeyboardArrowLeft/Right`, `ArrowBack/Forward`.

NOT available: `Timeline`, `DragHandle`, `CameraAlt`, `ChevronLeft/Right`, `PhotoLibrary`, `Image`.

## Architecture
```
MainActivity
  → AppNavigation(viewModel, calendarViewModel, profileViewModel)
    → Tab 0: HomeScreen (timeline + FAB)
    → Tab 1: placeholder
    → Tab 2: CalendarScreen
    → Tab 3: ProfileScreen (category management)
```
- `AppNavigation` holds `allCategoryDefs` (built-in + user categories merged) and passes via `CompositionLocalProvider(LocalCategoryColorMap)`.
- Colors lookup: `LocalCategoryColorMap.current[key]` in composables; falls back to `CategoryConfig.categoryColor(key)`.

## Categories
- 5 built-in: FOOD, FITNESS, SLEEP, MOOD, OTHER (defined in `CategoryConfig`)
- User-created categories stored in `category_table` with `key`, `name`, `colorHex`, `emoji`, `sortOrder`, `isDeleted`
- Deleted built-in categories are tracked via `isDeleted = true` marker (not removed from code defaults)
- `categoryColor(category)` static method handles built-ins; composables use `LocalCategoryColorMap` for user categories

## Images
- Saved compressed: 1920px max, JPEG 80%, into `filesDir/images/`
- No thumbnail generation
- Camera capture uses FileProvider (`${applicationId}.fileprovider`, paths in `res/xml/file_paths.xml`)

## Key Patterns
- State: `MutableStateFlow` → `StateFlow` → `collectAsState()` in composables
- Bottom sheets: `ModalBottomSheet` with `skipPartiallyExpanded = true`
- Category color mapping injected via `CompositionLocalProvider` (`LocalCategoryColorMap`)
- Search and category filter both applied in `HomeViewModel.foodListState` via `combine`
- Image picker: `PickMultipleVisualMedia()` for gallery, `TakePicture()` for camera
