# 🗺️ Diari de Viatges / Crònica de Ruta (Android App)

Aplicació Android desenvolupada amb **Jetpack Compose**, **Navigation Compose** i arquitectura **MVVM (Model-View-ViewModel)** que permet a l'usuari registrar les seves rutes i escapades, generar postals visuals de viatge, gestionar la persistència local en un històric JSON privat i exportar les cròniques a l'emmagatzematge extern del dispositiu mitjançant el **Storage Access Framework (SAF)**.

---

## 🏗️ Arquitectura del Projecte (MVVM)

L'aplicació segueix estrictament el patró d'arquitectura recomanat per Android (**MVVM**), garantint la separació de responsabilitats i la immutabilitat de l'estat:

```
com.example.diarideviatges/
├── data/
│   └── InternalStorageManager.kt    # Gestor d'emmagatzematge intern (JSON) i SAF (Exportació Markdown)
├── model/
│   ├── Difficulty.kt                # Enum per a la dificultat (Fàcil, Moderada, Exigent)
│   ├── RouteEntry.kt                # Data class immutable de la ruta + conversió JSON
│   └── TravelDiaryUiState.kt        # Data class de l'estat reactiu de la interfície
├── viewmodel/
│   └── TravelDiaryViewModel.kt      # ViewModel amb StateFlow i validació de formulari
├── ui/
│   ├── navigation/
│   │   └── NavGraph.kt              # Graf de navegació (FormScreen ↔ PostalScreen ↔ HistoryScreen)
│   ├── screens/
│   │   ├── FormScreen.kt            # Pantalla 1: Formulari de nova ruta amb validació en temps real
│   │   ├── PostalScreen.kt          # Pantalla 2: Targeta visual de viatge, SAF export i compartir
│   │   └── HistoryScreen.kt         # Pantalla d'Històric de rutes desades
│   └── theme/                       # Colors, Tipografia i Tema de Material 3
└── MainActivity.kt                  # Activitat principal i punt d'entrada de la UI
```

### Principis Clau Aplicats:
- **Model Immutable**: `RouteEntry` i `TravelDiaryUiState` són data classes immutables.
- **StateFlow & UI State**: El `TravelDiaryViewModel` exposa un `StateFlow<TravelDiaryUiState>` públic i gestiona un `MutableStateFlow` privat.
- **Actualitzacions Immutables**: Qualsevol canvi en l'estat de la interfície es realitza mitjançant `.copy()`.
- **Validació en Temps Real**: El formulari valida de manera dinàmica la presència de nom, destí, pressupost positiu i data abans d'habilitar el botó de creació.

---

## 📊 Comparativa Tècnica: Emmagatzematge Intern vs Extern

A continuació s'explica la diferència pràctica entre els dos mètodes d'emmagatzematge implementats a l'aplicació:

| Característica | Emmagatzematge Intern (`context.filesDir`) | Emmagatzematge Extern (Storage Access Framework - SAF) |
| :--- | :--- | :--- |
| **Ubicació en el sistema** | Sandbox privat de l'aplicació (`/data/user/0/com.example.diarideviatges/files/diari_viatges.json`) | Carpetes Públiques triades per l'usuari (Documents, Descàrregues, etc.) |
| **Accés d'altres aplicacions** | ❌ **Inaccessible** per a altres aplicacions o l'usuari directe. | ✅ **Accessible** per l'usuari i qualsevol lector de fitxers / editor de text. |
| **Requereix Permisos?** | ❌ No requereix cap permís de lectura/escriptura. | ❌ Utilitza el contracte natiu `CreateDocument` sense requerir permisos en manifest. |
| **Ús a l'aplicació** | Desament automàtic de l'històric privat en format JSON (`diari_viatges.json`). | Exportació manual de la crònica en format text/Markdown (`.md` / `.txt`). |
| **Què passa si es desinstal·la l'app?** | ⚠️ **S'ELIMINEN TOTES LES DADES** juntament amb l'aplicació. | 💾 **ELS FITXERS EXPORTATS PERMANEIXEN INTACTES** al dispositiu de l'usuari. |

---

## 💡 Conceptes i Components Apresos

1. **`OutlinedTextField` amb Validació**: Controls de text amb `isError` i `supportingText` que proporcionen feedback visual immediat si l'usuari deixa camps obligatoris buits o introdueix un pressupost invàlid.
2. **`FilterChip` (Material 3)**: Selector d'opció única per indicar la dificultat de la ruta (*Fàcil*, *Moderada*, *Exigent*).
3. **`DatePickerDialog` & `DatePicker` (Material 3)**: Selector de data integrat que s'obre en fer clic al camp de data, formatant el resultat en `dd/MM/yyyy`.
4. **`Switch`**: Component interactiu per activar/desactivar la modalitat de viatge en solitari.
5. **Storage Access Framework (`ActivityResultContracts.CreateDocument`)**: Permet l'exportació segura de fitxers Markdown a la carpeta triada per l'usuari sense necessitar permisos d'emmagatzematge d'estil antic.
6. **Intent d'Android (`Intent.ACTION_SEND`)**: Acció per compartir el resum i text de la crònica directament a través d'aplicacions com WhatsApp, Gmail, Telegram, etc.
7. **Serialització JSON amb `org.json`**: Mètodes personalitzats a `RouteEntry` (`toJson()`, `fromJson()`) per serialitzar i deserialitzar la llista de rutes de forma lleugera.

---

## 🚀 Com Executar el Projecte

1. Clona el repositori:
   ```bash
   git clone https://github.com/vostre-usuari/Android-DiariViatges-Storage.git
   ```
2. Obre el projecte a **Android Studio**.
3. Sincronitza Gradle (Gradle Sync).
4. Executa l'aplicació en un emulador o dispositiu físic amb **Android 7.0 (API 24)** o superior.
