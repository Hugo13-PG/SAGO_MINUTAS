# AGENTS.md — SAGO Minutas

Android app (Kotlin + Jetpack Compose) for field "minutas" (tire-service visit reports), plus a
standalone React/Vite admin dashboard in `app/web`. A Node/TypeScript REST API now exists in
`backend/` and is the source of truth for business data; it is deployed at
`https://sago-api.onrender.com`.

`docs/PLAN_CUMPLIMIENTO_RUBRICA.md` is the overall roadmap and scoring plan — it describes the
**target**, not always the current code. For Fase 2 read `docs/FASE_2_PLAN.md`; for the current
Android work read `docs/evidencias/fase-3/README.md`.

**Last verified against the repo:** 2026-11-30 (branch `sagochapu`, base `32861ca`; check
`git log -1` for the current HEAD, since this file is versioned too). WP9 is pushed to
`origin/sagochapu` and verified on Render; WP10 is implemented and pushed to `origin/sagochapu`.

## Phase status

| Phase | Status | Evidence |
|---|---|---|
| Fase 0 — repo/backlog | Done | `docs/FASE_0_PLAN.md` |
| Fase 1 — API base + Google auth + Swagger + deploy | **Done**, tag `v0.2.0-fase1` on `a98bf` | `docs/FASE_1_PLAN.md`, `docs/API_CONTRACT.md`, `docs/EVIDENCIAS.md` |
| Fase 2 — business API + secure Firestore | **Code complete and deployed**: WP6–WP9 implemented; WP9 audit fixes applied (`db4f6ad`) and Render `/health`, `/openapi.json`, `/docs/` verified (2026-11-30); `migrar:apply`, rules deployment and tag `v0.3.0-fase2` pending | `docs/FASE_2_PLAN.md`, `docs/MODELO_DATOS.md`, `docs/evidencias/fase-2/README.md` |
| Fase 3 — Android refactor | **In progress**: WP10 on `sagochapu` (architecture, Hilt, network/session, Google login, logout, 20 tests); post-review fixes preserve sessions on network failures and exclude DataStore from Android backups; WP11+ not started; no real Google-login QA yet | `docs/evidencias/fase-3/README.md`, `docs/PLAN_CUMPLIMIENTO_RUBRICA.md` |
| Fases 4–7 — offline, extra, web, docs | Not started | `docs/PLAN_CUMPLIMIENTO_RUBRICA.md` |

WP6–WP9 of `docs/FASE_2_PLAN.md` are implemented. WP6 adds
`backend/src/config/storage.ts`, `firestore.rules`, `storage.rules`, `firebase.json`,
`firestore.indexes.json`, `scripts/migrar-datos.ts` and `docs/MODELO_DATOS.md`; its `dry-run` ran
against real Firestore on 2026-11-24 (4 usuarios, 2 clientes, 7 minutas; 6 fotos pendientes;
0 escrituras). WP7 adds `backend/src/minutas/` and 5 endpoints under `/api/v1/minutas` (list with
filters/order/pagination, get by id, create, status change by gerente, photo upload), with
Firestore compatibility writes, a transactional `Pendiente → Autorizado|Rechazado` transition and
Storage uploads via `getBucket()`. WP8 adds `backend/src/clientes/`, `backend/src/metricas/` and
`backend/src/usuarios/usuarios.catalogo.*`, registering `/api/v1/clientes`, `/api/v1/usuarios`
and `/api/v1/metricas` in `app.ts`. WP9 (2026-11-29) expanded `backend/openapi.yaml` to
`0.3.0-fase2` (12 paths, 14 business operations, 20 schemas, `409`/`415` responses), rewrote
`docs/API_CONTRACT.md` for Fase 2, expanded the Postman collection to 24 requests in 6 folders and
added `docs/evidencias/fase-2/`.

A `bug-hunter` audit of WP9 found 10 confirmed bugs (1 high: `fecha` was documented as ISO while
the API returns `dd/mm/yyyy`); all were fixed in commit `db4f6ad` (pushed): real response formats in
the contract, `Minuta.ubicacion` with `type: object` + `nullable: true` + `allOf`, `413` on every
JSON-body endpoint, photo upload validating the minuta before writing to Storage (with regression
test), a real PNG fixture plus `fixturesDir` variable for Postman, and regenerated evidence. WP9's
deliverables are complete. Production `/health`, `/openapi.json` and `/docs/` were verified on
Render on 2026-11-30 (`0.3.0-fase2`, 12 paths, 20 schemas; protected routes still return 401).
Active rules still depend on credentials; the Postman collection has not been run with newman or a
real token and no strict OpenAPI validator has been installed.

**Fase 2 is still not closed**: `migrar:apply` has **not** been
executed, so no data has been changed yet. The rules are prepared locally but **not deployed**;
activate them only at the end of Fase 2 as documented in `docs/MODELO_DATOS.md`. The task-8
deviation (legacy users have no `uid`/email to assign) is documented there too, and the tag
`v0.3.0-fase2` has not been created.

## Build & run — Android

`java` is not on PATH. The Gradle wrapper needs the Android Studio JBR:

```powershell
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

- Toolchain: Gradle 9.3.1, AGP 9.1.1, Kotlin 2.2.10, compileSdk 36.1, minSdk 24, Java 11 bytecode.
- `local.properties` (`sdk.dir`) is machine-specific and gitignored.
- APK: `app/build/outputs/apk/debug/app-debug.apk`.
- WP10 adds `BuildConfig.API_BASE_URL` (default
  `https://sago-api.onrender.com/api/v1/`) and `BuildConfig.GOOGLE_WEB_CLIENT_ID` (default empty).
  Override them with `-PapiBaseUrl=...` and `-PgoogleWebClientId=...`; do **not** commit a client ID.
- `android.disallowKotlinSourceSets=false` is set in `gradle.properties` so KSP can add generated
  sources under AGP 9's built-in Kotlin. It emits one experimental-option warning.
- Verified on 2026-12-01 on `sagochapu` (base `32861ca`) after the session restore and backup fixes:
  `assembleDebug`, `testDebugUnitTest` (20 tests, 0 failures) and `lintDebug` all pass;
  `git diff --check` is clean apart from Git's
  LF→CRLF notices. Kotlin still warns about deprecated `Divider` / `Modifier.menuAnchor()` in the
  legacy `minutascreen.kt` until WP11.

## Build & run — backend / API (`backend/`)

Standalone Node 22 + TypeScript + Express 5 service named `sago-api`. It is **not** a Gradle module.

```powershell
cd backend
npm install                 # node_modules is gitignored and not committed
npm run dev                 # tsx watch src/server.ts
npm run typecheck           # tsc --noEmit
npm run typecheck:scripts   # tsc --noEmit -p tsconfig.scripts.json (scripts/)
npm run build               # tsc -p tsconfig.json -> dist/
npm test                    # vitest run
npm run migrar:dry-run      # tsx scripts/migrar-datos.ts --dry-run (read-only, needs Firebase creds)
```

On Windows with PowerShell execution policy blocking `npm.ps1`, use `npm.cmd` / `npx.cmd`.

- Entry points: `src/server.ts` (listen) and `src/app.ts` (router registration). `app.ts` already
  registers health, auth, minutas, clientes, usuarios catálogo and metricas; coordinate edits
  there to avoid merge conflicts.
- Structure today: `src/config/` (firebase Admin lazy init + `storage.ts` with `getStorage()`,
  `getBucket()` and `nombreBucket()`), `src/middlewares/` (`requiereAuth`, `requiereRol`, error
  handling), `src/auth/`, `src/routes/`, `src/types/`. Fase 2 adds `backend/scripts/` (migration),
  `src/minutas/` (types, adapter, schemas, repository, service, storage, controller, routes),
  `src/clientes/`, `src/metricas/`, `src/usuarios/usuarios.catalogo.*`, plus tests
  `datos-seguros.test.ts`, `minutas.test.ts` and `catalogos.test.ts`. WP7 added `multer`.
- `backend/openapi.yaml` is the **single source of truth** for Swagger. `/openapi.json` and `/docs/`
  are generated from it; don't hand-maintain a second copy.
- Tests: `backend/tests/health.test.ts`, `auth.test.ts`, `datos-seguros.test.ts`,
  `minutas.test.ts` and `catalogos.test.ts` — 5 files, **104 tests passing** as of 2026-11-29,
  using fake repositories, fake uploaders and pure adapter functions (no live Firebase in unit
  tests). They pass from `backend/` and from the repo root via
  `node backend/node_modules/vitest/vitest.mjs run --root backend`.
- Verified 2026-11-29 on `sagochapu` after integrating `CopiaHugo`: `npm install` (adds `multer`),
  `typecheck`, `typecheck:scripts`, `build` and `npm test` (104 tests). Re-verified 2026-11-29 on
  `feature/contrato-fase2` (`db4f6ad`) after the WP9 fixes: same four checks, `git diff --check`
  clean and the local server `/openapi.json` regenerating evidence byte-for-byte from `openapi.yaml`.
  Earlier verification on
  `CopiaHugo`: `createApp()` boots without Firebase credentials and protects the new routes with
  401. `migrar:dry-run` was executed against real Firebase with `GOOGLE_APPLICATION_CREDENTIALS`
  pointing to the service account outside the repo; it reported 4 usuarios, 2 clientes,
  7 minutas, 6 fotos pendientes, 0 fotos omitidas, 4 usuarios saneados, and wrote nothing.
  Still unverified: `migrar:apply`, compiling the rules with Firebase CLI (not installed), the
  public photo URL in Storage, the deployment of WP6/WP7/WP8/WP9 on Render, running the Postman
  collection with newman and a real token, and strict OpenAPI validation.
- Deployed on Render as service `sago-api`, connected to branch `CopiaHugo`. WP6 was merged into
  `CopiaHugo` on 2026-11-24, WP7 on 2026-11-25, WP8 on 2026-11-29 and WP9 on 2026-11-29
  (fast-forward merge of `sagochapu` into `CopiaHugo`, pushed; Render should auto-deploy it).
  **Deployment of any of them has not been verified yet**. Verified live on Fase 1: `/health`, `/docs/`, `/openapi.json`,
  `401` without token, `400` on invalid body, CORS. The WP7 photo upload is tested with a fake
  uploader only; the real Firebase Storage write and public URL still need QA with credentials.
- Credentials come **only** from environment variables (Firebase service account as base64). The real
  service account JSON lives outside the repo. Never add `.env`, IDs, tokens or keys to git.
- WP6 adds optional `FIREBASE_STORAGE_BUCKET`: when empty, `nombreBucket()` uses
  `<FIREBASE_PROJECT_ID>.appspot.com`; set it explicitly for `*.firebasestorage.app` buckets.
  `npm run migrar:apply` requires those credentials and exports a backup to
  `backend/backups/` (gitignored) before writing. **It has not been executed**; see
  `docs/MODELO_DATOS.md`.

## Tests, lint — Android

```powershell
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat testDebugUnitTest
.\gradlew.bat testDebugUnitTest --tests "com.example.sgominutas.ExampleUnitTest"   # single test
.\gradlew.bat connectedDebugAndroidTest   # requires emulator/device
.\gradlew.bat lintDebug
```

Only the auto-generated `ExampleUnitTest` / `ExampleInstrumentedTest` exist in Android (they assert
`2 + 2 == 4`). There is no CI workflow yet; `.github/` only contains PR and issue templates.

## Web dashboard (`app/web`)

Standalone Vite app — **not** a Gradle module despite living under `app/`. Do not add it to
`settings.gradle.kts`.

```powershell
cd app\web
npm install        # node_modules is gitignored and not committed
npm run dev
npm run lint       # oxlint
npm run build
```

Verified on 2026-11-20: `npm run lint` and `npm run build` pass.

## Current architecture — do not mistake it for the target

Web is still **pre-Fase 2/3** and talks to Firestore directly. Android is partially migrated:
`auth/` already uses the API and Google Sign-In (WP10), but `minutascreen.kt` still uses Firestore
until WP11.

- Namespace/applicationId remains `com.example.sgominutas`. Source is split into feature packages
  (`auth/`, `core/`, `navigation/`) plus the legacy `uisago/screens/`.
- `SagoApplication.kt` is `@HiltAndroidApp`; `MainActivity.kt` is a thin `@AndroidEntryPoint` host
  that applies `SagoTheme` and `SagoNavHost`. Hilt/KSP, Retrofit/OkHttp/serialization, DataStore,
  Credential Manager and Firebase Auth are wired. Room/WorkManager/Coil/AppCompat are deferred to
  Fase 4.
- `auth/` flow: Credential Manager Google ID token → Firebase Auth → Firebase ID token →
  `POST /auth/google`; `LoginViewModel` exposes loading/success/error and `SessionViewModel` restores
  and observes the session. Logout clears DataStore, Firebase Auth and credential state.
- There is **no** `FirebaseFirestore` in `auth/`, `core/`, `navigation/` or `MainActivity`. The old
  plaintext-password `loginscreen.kt` and the purple `ui/theme/` were removed.
- `uisago/screens/minutascreen.kt` is still legacy: all state, validation and Firestore calls sit
  in the composable, its strings are hardcoded and the camera bitmap stays in memory. It remains as
  a temporary destination until WP11 migrates minutas to the API.
- Photo capture there uses `ActivityResultContracts.TakePicturePreview()`; no `CAMERA` permission is
  declared because it delegates to the system camera app. Switching to CameraX requires adding it.
- Real Firestore data verified 2026-11-24: `usuarios` (4 docs, **all 4 with `contrasena`**; the
  Google profile doc `e2MGLgZn4ONOqjM6PP25rBz6Fjm1` is gone from Firestore), `clientes` (2 docs),
  `minutas` (7 docs with `fotoBase64` inside the document, 5 with GPS fields). Firebase Auth still
  has 2 users (`qa@sagominutas.test` with uid `e2MGL…`, and `bryan171005@gmail.com`), so a Google
  login recreates the profile in Firestore; the role then comes from `ADMIN_EMAILS` in
  `auth.service.ts`. The WP6 migration script has been written and its dry-run verified, but
  **`--apply` has not been run**, so no fields have been renamed and no password has been deleted
  yet. Task 8's "assign `uid`/rol" cannot be done for these 4 legacy users (no email/uid); the
  documented exception is in `docs/MODELO_DATOS.md`. `backend/firestore.rules` exists but is
  **not deployed**, so direct client writes still work today. Do not rename fields directly: use
  the compatibility adapters in `scripts/migrar-datos.ts` and `docs/MODELO_DATOS.md`.
- `app/google-services.json` is committed; the web Firebase config is hardcoded in
  `app/web/src/firebase.js`. Never add service-account keys or other secrets.

## API contract and evidence

- `backend/openapi.yaml` → Swagger UI at `/docs/` (302/301 to `/docs/`), spec at `/openapi.json`.
  Version `0.3.0-fase2`: 12 paths and 20 schemas covering health, auth, minutas, clientes,
  usuarios and metricas, with `409 CONFLICT`, `413 PAYLOAD_TOO_LARGE` on every JSON-body endpoint
  and `415 UNSUPPORTED_MEDIA_TYPE`. Response examples use the real formats (`fecha`
  `dd/mm/yyyy`, `fechaISO` `yyyy-mm-dd`, `hora` `HH:mm:ss`); `Minuta.ubicacion` is explicitly nullable.
- `docs/API_CONTRACT.md` documents Fase 1 and Fase 2 in prose (17 endpoints, roles, payloads,
  pagination, error codes and models); `openapi.yaml` always wins on discrepancies.
- `backend/postman/SAGO.postman_collection.json` is the exported collection: 6 folders
  (Health, Auth, Minutas, Catalogos, Metricas, Negativos), 24 requests, variables `baseUrl`,
  `token`, `tokenOperador`, `minutaId`, `clienteId`, `usuarioUid` and `fixturesDir`; tokens stay
  empty. `backend/postman/fixtures/foto-valida.png` is attached by the photo request and
  `backend/postman/fixtures/svg-rechazado.svg` backs the `415` negative test. Both `src` fields use
  `{{fixturesDir}}`, relative to the CWD; run newman from the repo root or override the variable.
  The collection has not been executed with newman or a real token.
- `docs/EVIDENCIAS.md` indexes Fase 1 evidence and links the Fase 2 and Fase 3 indexes. Two Fase 1
  screenshots are still pending because they require a logged-in session:
  `docs/evidencias/fase-1/render-servicio.png` (Render dashboard) and
  `docs/evidencias/fase-1/firebase/firestore-usuario.png`. Fase 2 evidence is local
  (`api/*.json`, `tests.txt`) plus the Render check noted above; deployed rules and the real photo
  upload remain pending. WP10 evidence is `docs/evidencias/fase-3/` (`README.md`, `tests.txt`);
  real Google Sign-In remains pending. Don't fake them.

## Git reality

- Remote: `https://github.com/bryan171005/SAGO_MINUTAS.git`. Default branch is **`master`**, not `main`
  (confirmed via `git ls-remote --symref origin HEAD`).
- The WP6 commit (`feat(fase2): datos seguros, reglas y migracion con dry-run (WP6)`) was authored
  by Jonathan Garcia Martinez `<alu.23131213@correo.itlalaguna.edu.mx>`. Git identity is configured
  locally in this repo only. Check `git rev-list --count HEAD` for the current commit count.
- Tag `v0.2.0-fase1` marks `a98bf`. Target tag for Fase 2 is `v0.3.0-fase2` (not created).
- Remote branches (verified with `git ls-remote --heads origin`): WP6/WP7/WP8 code is present on
  `sagochapu` and `CopiaHugo`; `feature/datos-seguros` still has only WP6 at `3f6b4d2`;
  `feature/api-catalogos` now exists; `jonycopia` at `0a7715`; `master` at `1df968`; plus
  `Rayocopia` and `copia-main`. Local branches are `master`, `sagochapu`, `CopiaHugo`,
  `feature/datos-seguros` and `feature/contrato-fase2` (WP9, created from `sagochapu` on
  2026-11-29). On 2026-11-29 the user chose to discard a local `.idea`-only commit and
  fast-forward `sagochapu` from `CopiaHugo` with `--ff-only`.
- WP6 was pushed to `origin/sagochapu`, `origin/feature/datos-seguros` and `origin/CopiaHugo`;
  WP7/WP8 reached `sagochapu` by merging `origin/CopiaHugo`. WP9 commit `4578d49` was pushed to
  `origin/feature/contrato-fase2`, together with the audit fixes `db4f6ad` and the docs commit
  `55b1279`. On 2026-11-29 WP9 was fast-forward merged into `sagochapu` (from `9bca9e2` to
  `41310fe`) and into `CopiaHugo` (from `0e5bb26` to `5155a1d`), and both were pushed.
  No PR and no push to `master` were made for WP9.
- WP10 is pushed to `origin/sagochapu`. Push to `master` is not allowed without explicit
  user confirmation.
- `.idea/` is tracked, so `git status` is usually dirty (e.g. `M .idea/misc.xml`). Don't include
  unrelated IDE churn in commits.
- No branch protection, PR merging or CI workflows yet, although `.github/` now has PR/issue
  templates. The plan proposes Git Flow (`main`/`develop`/`feature/*`); until it exists, don't push,
  rewrite history or create release branches without the user's confirmation. Pushes and the
  `--hard` reset on 2026-11-29 were explicitly confirmed. The plan's merge order is still
  `feature/datos-seguros` → `feature/api-minutas` → `feature/api-catalogos` → `feature/contrato-fase2`,
  although WP7/WP8 reached `CopiaHugo` directly and were later pulled into `sagochapu`.
- Full WP ownership and merge details remain in `docs/FASE_2_PLAN.md` §3.

## Before finishing a change

1. Android: `.\gradlew.bat assembleDebug` → `testDebugUnitTest` → `lintDebug` (with `JAVA_HOME` set).
2. Backend: `npm run typecheck` → `npm run typecheck:scripts` → `npm run build` → `npm test`
   inside `backend/`; `npm run migrar:dry-run` only when Firebase credentials are available.
3. Web: `npm run lint` → `npm run build` inside `app/web`.
4. After changing `backend/openapi.yaml`, regenerate `docs/evidencias/fase-2/api/openapi.json`
   from `/openapi.json` so the snapshot matches the final contract.
5. Never commit `.idea/misc.xml`, `.env`, service accounts, tokens, generated `dist/` or
   `backend/backups/`. The root `.gitignore` covers `node_modules/`, `dist/`, `.env*`,
   `firebase-adminsdk*.json` and `backend/backups/`; update it if a new dependency needs another
   ignore rule.
