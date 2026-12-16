# Android Native Specifikacija — MD Notes

## 1. Tehnološki Stack

| Područje | Tehnologija | Napomena |
| :--- | :--- | :--- |
| **UI** | **Jetpack Compose + Material 3** | 100% Compose UI |
| **DI** | **Koin (`4.2.2` BOM)** | `koin-android`, `koin-androidx-compose` |
| **Navigacija** | **Navigation 3 (`1.2.2`)** | `navigation3-runtime`, `navigation3-ui` + `lifecycle-viewmodel-navigation3` |
| **Networking** | **Ktor Client (OkHttp engine)** | `kotlinx.serialization` JSON (isti stil kao Ktor backend!) |
| **Slike** | **Coil 3** | Asinkrono učitavanje i keširanje slika |
| **Markdown** | **Compose Markdown Renderer** | Prikaz Markdowna + ugrađenih `![alt](url)` slika preko Coila |
| **Arhitektura** | **MVVM + Use Cases (pragmatično)** | Feature-based struktura, `StateFlow` UI state, `Channel`/`SharedFlow` za jednokratne evente |

---

## 2. Arhitektura i struktura paketa

```text
android/app/src/main/java/com/delminius/mdnotes/
├── MdNotesApp.kt                       # Application klasa — pokreće Koin (startKoin)
├── MainActivity.kt                     # Postavlja Compose temu i AppNavDisplay
├── core/
│   ├── di/
│   │   └── AppModule.kt                # Koin moduli (networkModule, notesModule, ...)
│   ├── network/
│   │   ├── BackendTarget.kt            # Enum: KTOR (:8080) / GO (:8081)
│   │   ├── BaseUrlProvider.kt          # Trenutni base URL (10.0.2.2:8080 ili :8081)
│   │   ├── HttpClientFactory.kt        # Konfigurirani Ktor HttpClient (JSON, logging)
│   │   └── ApiError.kt                 # Parsiranje standardnog {"error": {"code", "message"}}
│   └── navigation/
│       ├── NavKeys.kt                  # @Serializable NavKey rute (NotesListKey, NoteEditorKey)
│       └── AppNavDisplay.kt            # Navigation 3 NavDisplay + rememberNavBackStack
└── feature/
    └── notes/
        ├── domain/
        │   ├── model/
        │   │   ├── Note.kt
        │   │   └── UploadedImage.kt
        │   ├── repository/
        │   │   └── NotesRepository.kt  # Interface (ugovor za data sloj)
        │   └── usecase/
        │       ├── SaveNoteUseCase.kt              # Validacija + create ili update odluka
        │       └── UploadAndInsertImageUseCase.kt  # Provjera slike + upload + MD snippet
        ├── data/
        │   ├── dto/
        │   │   ├── NoteDto.kt          # @Serializable DTO + mapper u domain model
        │   │   └── ImageDto.kt
        │   ├── remote/
        │   │   └── NotesApi.kt         # Ktor Client pozivi prema /api/notes i /api/images
        │   └── repository/
        │       └── NotesRepositoryImpl.kt
        └── presentation/
            ├── list/
            │   ├── NotesListUiState.kt
            │   ├── NotesListViewModel.kt
            │   └── NotesListScreen.kt
            └── editor/
                ├── NoteEditorUiState.kt
                ├── NoteEditorViewModel.kt
                └── NoteEditorScreen.kt
```

### Pragmatično pravilo za Use Caseove ("gdje ima smisla")
Ne pišemo besmislene 1-linijske Use Caseove koji samo prosljeđuju poziv na `repository` bez ikakve logike. Use Case uvodimo tamo gdje stvarno postoji **poslovna logika ili orkestracija**:
- **`SaveNoteUseCase`:** Trimma naslov, provjerava validacijska pravila (`1..200` znakova za naslov, maks. `100 000` za sadržaj) i odlučuje poziva li `createNote` (kad je `id == null`) ili `updateNote` (kad `id` postoji).
- **`UploadAndInsertImageUseCase`:** Provjerava veličinu (`<= 5 MB`) i MIME tip odabrane slike, šalje multipart upload na `POST /api/images` i vraća formatiran Markdown tekst `![image](/api/images/<id>)` spreman za ubacivanje u bilješku.
- Za jednostavan dohvat liste (`getNotes`) ili brisanje (`deleteNote`), ViewModel može direktno koristiti `NotesRepository` interface.

---

## 3. Ekrani i korisnički tok (Navigation 3)

### Rute (`NavKey`)
- **`NotesListKey`** (početni ekran)
- **`NoteEditorKey(val noteId: String? = null)`** (`null` = nova bilješka, inače uređivanje postojeće)

### 1. `NotesListScreen`
- **TopAppBar:** Naslov *MD Notes* + **Backend Switcher** (chip/gumb koji prebacuje između **Ktor `:8080`** i **Go `:8081`** i odmah osvježava listu!).
- **Sadržaj:**
  - Loading indikator / Error prikaz s gumbom *Retry* / Prazno stanje (*Empty state*).
  - `LazyColumn` kartica bilješki: naslov, kratki preview sadržaja (prvih 2–3 retka), datum zadnje izmjene (`updatedAt`), opcija brisanja (ikona ili swipe + potvrda).
- **FAB (`+`):** Navigira na `NoteEditorKey(noteId = null)`.
- **Klik na bilješku:** Navigira na `NoteEditorKey(noteId = note.id)`.

### 2. `NoteEditorScreen`
- **TopAppBar:** Back strelica, **Edit / Preview** toggle gumb, gumb za dodavanje slike (galerija), gumb **Save**.
- **Edit mod:**
  - `TextField` za naslov.
  - Višelinijski `TextField` za Markdown sadržaj.
  - Gumb za sliku otvara sistemski Android Photo Picker (`ActivityResultContracts.PickVisualMedia`), pokreće `UploadAndInsertImageUseCase` i ubacuje `![image](/api/images/<id>)` u tekst.
- **Preview mod:**
  - Renderira Markdown sadržaj (naslovi, bold, liste, code blokovi) i automatski rješava relativne URL-ove `/api/images/<id>` u puni URL (`$baseUrl/api/images/<id>`) kako bi Coil prikazao uploadane slike!

---

## 4. Važne Android lokalne postavke (Emulator ↔ Mac)

- Na Android Emulatoru `localhost` pokazuje na sam emulator, **ne** na tvoj Mac!
- Zbog toga u `BackendTarget.kt` koristimo posebnu emulator adresu za lokalni host:
  - **Ktor:** `http://10.0.2.2:8080`
  - **Go:** `http://10.0.2.2:8081`
- U `AndroidManifest.xml` dodati:
  - `<uses-permission android:name="android.permission.INTERNET" />`
  - `android:usesCleartextTraffic="true"` na `<application>` (samo za lokalni HTTP razvoj bez HTTPS-a).

---

## 5. Android Milestoneovi (Korak po korak)

- **A1 — Projekt, Dependencije & Koin:** ✅ Kreirati projekt u `android/` (Android Studio Empty Activity / Compose), dodati Koin, Navigation 3, Ktor Client i Kotlin Serialization u `libs.versions.toml`, postaviti `MdNotesApp` + `startKoin` + `INTERNET` permisiju.
- **A2 — Core Networking & Backend Switcher:** ✅ `BackendTarget`, `BaseUrlProvider`, `HttpClientFactory` (Ktor Client), testni `GET /health` poziv protiv Ktor i Go servera.
- **A3 — Navigation 3 Kostur:** ✅ `NavKeys.kt` (`@Serializable NavKey`), `AppNavDisplay.kt` (`rememberNavBackStack` + `NavDisplay` + `rememberViewModelStoreNavEntryDecorator`), placeholder `NotesListScreen` i `NoteEditorScreen`.
- **A4 — Notes CRUD (MVVM + Use Case):** `NotesRepository`, `NotesApi`, `SaveNoteUseCase`, `NotesListViewModel` + ekran, `NoteEditorViewModel` + ekran (bez slika i MD previewa).
- **A5 — Markdown Preview & Slike:** Coil 3, Markdown renderer s rješavanjem relativnih `/api/images/...` URL-ova, Android Photo Picker (`PickVisualMedia`) i `UploadAndInsertImageUseCase`.
