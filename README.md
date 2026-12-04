# Pocket Library

**Author:** Gerard Vincent Cabriles  
**Date:** 18/10/2025 (approximate development start)

---

## 1. Description

Pocket Library is a native Android application developed using Kotlin that allows users to discover books and manage a personal digital library. Users can search for books through the Open Library API, save books to their collection, manually add books, edit book information and delete saved entries.

The application uses the Model-View-ViewModel (MVVM) architecture with a repository layer to separate the user interface from data management. Room provides local database storage, while Firebase Authentication and Cloud Firestore support anonymous authentication and cloud synchronisation.

---

## 2. Platform Information

| Component | Technology |
| --- | --- |
| Platform | Android |
| Programming Language | Kotlin |
| Development Environment | Android Studio |
| User Interface | XML, Material Components, RecyclerView |
| Architecture | MVVM and Repository Pattern |
| Local Database | Room (SQLite) |
| Cloud Database | Firebase Cloud Firestore |
| Authentication | Firebase Anonymous Authentication |
| External API | Open Library API |
| Networking | Retrofit and Gson |
| Image Loading | Glide |
| Asynchronous Operations | Kotlin Coroutines, Flow and LiveData |
| Build System | Gradle (Kotlin DSL), KSP |
| Minimum Android Version | Android 7.0 (API 24) |
| Compile / Target SDK | API 36 |
| JVM Target | Java 11 |

---

## 3. Files Included

```text
PocketLibrary/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/pocketlibrary/
│   │   │   ├── MainActivity.kt
│   │   │   ├── SearchFragment.kt
│   │   │   ├── LibraryFragment.kt
│   │   │   ├── AddBookActivity.kt
│   │   │   ├── EditBookActivity.kt
│   │   │   ├── SearchAdapter.kt
│   │   │   ├── LibraryAdapter.kt
│   │   │   ├── Book.kt
│   │   │   ├── BookDao.kt
│   │   │   ├── AppDatabase.kt
│   │   │   ├── BookRepository.kt
│   │   │   ├── BookViewModel.kt
│   │   │   ├── BookViewModelFactory.kt
│   │   │   ├── OpenLibraryApi.kt
│   │   │   └── RetrofitInstance.kt
│   │   ├── res/
│   │   │   └── layout/
│   │   │       ├── activity_main.xml
│   │   │       ├── activity_add_book.xml
│   │   │       ├── activity_edit_book.xml
│   │   │       ├── fragment_search.xml
│   │   │       ├── fragment_library.xml
│   │   │       ├── item_book_search.xml
│   │   │       └── item_book_library.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 4. Program Features

- **Online Book Search:** Search the Open Library catalogue and retrieve book titles, authors, publication years and available cover images.
- **Personal Library:** Save books from search results to a local collection.
- **Manual Book Entry:** Add books by entering a title, author and optional publication year.
- **Book Management:** Edit and delete saved book records using CRUD operations.
- **Camera Integration:** Capture a custom book cover when adding or editing a book.
- **Offline Storage:** Access locally saved book records using Room without requiring an internet connection.
- **Cloud Synchronisation:** Synchronise book records with Firebase Cloud Firestore using anonymous user authentication (subject to current limitations).
- **Book Sharing:** Select a contact and share book details through the Android share chooser.
- **Network Status Indicator:** Display an online or offline indicator based on network connectivity.
- **Bottom Navigation:** Switch between the Search and Library screens.

---

## 5. How to Run the Program

### Requirements

- Android Studio with Android SDK 36 installed.
- A compatible Gradle JDK (use Android Studio's recommended JDK for the project's Android Gradle Plugin).
- An Android emulator or physical device running Android 7.0 or later.
- Internet access for online search and Firebase functionality.
- A Firebase project configured for the application.

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/Gvcabriles/pocket_library.git
   cd pocket_library
   ```

2. Open the project folder in Android Studio.
3. Create a Firebase project and register an Android application with the package name `com.example.pocketlibrary`.
4. Enable Anonymous Authentication and create a Cloud Firestore database. Configure security rules to restrict each user's book collection to their authenticated UID.
5. Download your Firebase `google-services.json` configuration file and place it inside the `app/` directory.
6. Synchronise the Gradle project and install any required SDK components.
7. Select an emulator or connect a physical Android device.
8. Click **Run** in Android Studio to build and launch the application.

### Example Usage

1. Open the Search screen and enter a book title or author.
2. Select **Save** on a search result to add it to the personal library.
3. Navigate to the Library screen to view saved books.
4. Use the available controls to add, edit, delete or share a book.

---

## 6. Code Description

| File | Description |
| --- | --- |
| `MainActivity.kt` | Manages bottom navigation, fragment switching and network status monitoring. |
| `SearchFragment.kt` | Handles online search input and displays API search results. |
| `LibraryFragment.kt` | Displays saved books and handles library management and contact-based sharing. |
| `AddBookActivity.kt` | Handles manual book entry, input validation and camera capture. |
| `EditBookActivity.kt` | Handles editing existing book records and capturing replacement covers. |
| `SearchAdapter.kt` | Binds online search results to RecyclerView items. |
| `LibraryAdapter.kt` | Binds saved book records and their action controls to RecyclerView items. |
| `Book.kt` | Defines the book data model and Room database entity. |
| `BookDao.kt` | Defines local database queries and CRUD operations. |
| `AppDatabase.kt` | Defines the Room database configuration. |
| `BookRepository.kt` | Coordinates API requests, local database operations and Firebase synchronisation. |
| `BookViewModel.kt` | Exposes observable book data and manages asynchronous operations. |
| `BookViewModelFactory.kt` | Supplies the repository dependency when creating the ViewModel. |
| `OpenLibraryApi.kt` | Defines the Retrofit search endpoint and API response models. |
| `RetrofitInstance.kt` | Configures the Retrofit client and Gson converter. |

### Application Architecture

```text
Activities / Fragments / Adapters
               |
          BookViewModel
               |
          BookRepository
          /      |      \
       Room   Retrofit   Firebase
        |        |          |
      SQLite  Open Library  Firestore / Auth
```

---

## 7. Current Limitations

- Local and remote book identifiers are not consistently synchronised, which can cause duplicate entries or deleted books to reappear after synchronisation.
- Local library search is implemented in the data layer, but the library adapter does not currently observe the filtered search results.
- Camera images are stored in the device cache and may be removed by Android. Editing a book may also discard its existing cover information.
- Online search depends on internet connectivity and the availability of the Open Library API.
- Anonymous authentication does not provide a user-facing account recovery or cross-device sign-in mechanism.
- Some operations display success messages before database operations have completed.

---

## 8. Future Improvements

- Implement consistent book identifiers across Room and Firestore and improve synchronisation and duplicate prevention.
- Complete local library search and introduce sorting and filtering options.
- Add reading status, favourites, ratings and personal notes.
- Implement persistent cover image storage and preserve existing images during editing.
- Introduce account registration and sign-in for cross-device library access.
- Improve the user interface, loading indicators, empty states and error handling.
- Add automated tests for CRUD operations, API integration and offline/cloud synchronisation.

---

Book catalogue data and available cover images are provided by [Open Library](https://openlibrary.org/).
