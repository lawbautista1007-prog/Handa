# Handa: Week 1-2 Architecture Starter

Clean Architecture + Hilt + Jetpack Compose skeleton for the Handa case study.

## Open it
1. Android Studio (Ladybug or newer) > File > Open > this folder. Let Gradle sync.
   (If wrapper files are missing: `gradle wrapper --gradle-version 8.9`.)
2. Run on an emulator (API 26+). You should see Splash > "Evacuation Centers" list.
3. Rename the package: right-click `com.teamname.handa` > Refactor > Rename (also update
   `namespace` / `applicationId` in `app/build.gradle.kts`).

## Layers
- `domain/`: pure Kotlin (models, repository interfaces, use cases)
- `data/`: repository implementations (Room/Firebase come in later weeks)
- `presentation/`: Compose UI, ViewModels (`UiState` + `StateFlow`), theme, navigation
- `di/`: Hilt modules. Swap `FakeEvacuationCenterRepository` for the Room version in `RepositoryModule`.

## Rules for the team
- `domain/` must never import `android.*`, Room or Firebase.
- ViewModels talk only to use cases. UI observes `StateFlow` with `collectAsStateWithLifecycle()`.
- Add a repository by: interface in `domain/repository` > implementation in `data/repository` > `@Binds` in `RepositoryModule`.

## Firebase (Week 3-4)
Create a Firebase project, register `com.teamname.handa`, add your SHA-1, download `google-services.json` into `app/`.
The Gradle file applies the Firebase plugin automatically once the file exists. The file is git-ignored.
