# Handa: Architecture Starter + Auth & Session (Week 3-4)

Clean Architecture + Hilt + Jetpack Compose skeleton for the Handa case study.

## Open it
1. Android Studio (Ladybug or newer) > File > Open > this folder. Let Gradle sync.
   (If wrapper files are missing: `gradle wrapper --gradle-version 8.9`.)
2. Run on an emulator (API 26+). You should see Splash > "Evacuation Centers" list.
3. Rename the package: right-click `com.teamname.handa` > Refactor > Rename (also update
   `namespace` / `applicationId` in `app/build.gradle.kts`).

## Layers
- `domain/`: pure Kotlin (models, repository interfaces, use cases)
- `data/`: Room entities, DAOs, mappers, repositories, remote data sources, NetworkMonitor
- `work/`: WorkManager workers and the sync scheduler (Week 7-8)
- `presentation/`: Compose UI, ViewModels (`UiState` + `StateFlow`), theme, navigation
- `di/`: Hilt modules. `RepositoryModule` binds the Room-backed repositories.

## Rules for the team
- `domain/` must never import `android.*`, Room or Firebase.
- ViewModels talk only to use cases. UI observes `StateFlow` with `collectAsStateWithLifecycle()`.
- Add a repository by: interface in `domain/repository` > implementation in `data/repository` > `@Binds` in `RepositoryModule`.

## Firebase setup (needed to run Auth and Firestore)
1. Firebase console: create a project, register Android app `com.teamname.handa`, add your debug SHA-1,
   download `google-services.json` into `app/` (git-ignored; the Firebase Gradle plugin applies once it exists).
2. Authentication > Sign-in method: enable **Email/Password** and **Google**.
3. Copy the Google provider's **Web client ID** into `local.properties` (git-ignored):
   `HANDA_WEB_CLIENT_ID=1234-abc.apps.googleusercontent.com`. Without it the Google button shows a friendly error.
4. Firestore: create the database, then paste `firebase/firestore.rules` into Rules (users get role `resident`
   and cannot change their own role). Promote officials by editing `role` in the console.

## Auth and session (Member 2, Week 3-4)
- `AuthRepository.observeAuthState()` wraps `AuthStateListener` in a `callbackFlow`. `HandaApp` shows the splash
  until the session is known, then `HandaNavHost` starts at Login or Home and reacts to login/logout.
- Email/Password + Google (Credential Manager). After sign-in `/users/{uid}` is read or created (role = resident).
- Session cache: Preferences DataStore. uid, email, name and barangay are AES-GCM encrypted with an Android Keystore
  key (`CryptoManager`); role and flags are plain. Works offline; if decryption fails the app just re-syncs.
- Logout (`SignOutUseCase`): warn about unsynced items, cancel WorkManager, wipe local data, clear DataStore,
  `signOut()`. Each step is best-effort so offline never traps the user.
- Residents enter their barangay at registration (Google users get a one-time prompt on Home).
  It is turned into an id such as `san_isidro` and stored on the profile.

## Local database, offline reports, sync & network (Member 3, Week 5-8)

**Week 5-6: Room DB, DAOs, Coroutines, StateFlow**
- `data/local/HandaDatabase.kt` holds 5 tables: `evacuation_centers`, `hotlines`, `alerts`, `incident_reports`, `checklist_items`.
- `SeedData` inserts sample Batangas data on first run (centers, hotlines, 2 alerts, go-bag checklist).
- DAOs return `Flow` for lists; repositories map entities to domain models and run on the IO dispatcher.
  Room is the single source of truth: the UI never reads the network directly.
- Screens added: evacuation centers + quick actions (Home), Hotlines, Alerts + Alert Detail, Checklist,
  My Reports, New Incident Report (category, description, GPS, photo), Report Detail (soft delete), Sync Queue.
  Every screen has its own ViewModel with a single `UiState` in a `StateFlow`.
- Creating a report saves it as `PENDING_UPLOAD` even with no signal. Deleting it sets `PENDING_DELETE`.

**Week 7-8: WorkManager, ConnectivityManager**
- `data/network/AndroidNetworkMonitor.kt` wraps `registerDefaultNetworkCallback()` in a `callbackFlow<Boolean>`.
  It drives the offline banner and re-enqueues pending uploads when the connection returns.
- `work/WorkManagerSyncScheduler.kt`: per-report chain `upload_{reportId}` = `UploadPhotoWorker` then
  `UploadReportWorker` (network required, storage not low for photos, exponential backoff 15 s).
  Also schedules `RefreshReferenceDataWorker` every 6 hours (network + battery not low, `KEEP` policy).
- `HandaApplication` provides `HiltWorkerFactory` and removes the default WorkManager initializer.
- Remote sources: `FirestoreReportDataSource` (Storage photo first, then `/reports/{reportId}`) when
  `google-services.json` is set up; `DevReportRemoteDataSource` otherwise (simulated upload, like dev mode auth).
  Reference data refresh reads collection groups `evacuationCenters` and `hotlines`; empty results keep the cache.
- Unit tests: `LocalPersistenceAndSyncTest.kt` covers create/delete/sync/photo/refresh use cases.

## Hand-off points for the rest of the team
- Week 9-10 (FCM): save incoming alerts with `AlertRepository.insert()` (`alerts` table already exists);
  deep links `handa://alert/{id}` and `handa://report/{id}` map to `AlertDetail` and `ReportDetail`.
- Auth: `DefaultSessionProvider` (owner id + barangay for new reports) is a stub. Replace it with the real
  session (`FirebaseAuth.currentUser?.uid`, session DataStore) once the auth module is restored on main.
- Logout cleanup: wipe local data with `HandaDatabase.clearAllTables()` (expose a `LocalDataCleaner` bound in
  `RepositoryModule`), and count unsynced reports with `GetPendingSyncCountUseCase` for the logout warning.

## Running without a Firebase project (dev mode)
If `app/google-services.json` is missing, the app starts a dummy Firebase and uses `LocalAccountStore` for
email/password so the screens can be developed offline:
- Emails are unique (case-insensitive) and accounts survive logout; passwords are stored only as salted PBKDF2 hashes.
- **Google sign-in is disabled** here (it shows "not set up"); it needs the real Firebase config plus `HANDA_WEB_CLIENT_ID`.
- With a real `google-services.json`, Firebase Auth is used exclusively and nothing is stored locally.
