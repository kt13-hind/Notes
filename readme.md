# Notes App 📝
A modern, Android application for efficient note management. Built with Jetpack Compose, Room Database, and Dynamic Color support.

| Demo Walkthrough                                   | App Description |
|:---------------------------------------------------| :--- |
| <img src="screenshots/NotesGif.gif" width="250" /> | **Built with Jetpack Compose & Room**<br><br>Features:<br>• Dynamic Theming<br>• CSV Export<br>• Smooth Card Animations<br>• Secure Deletions |

##📸 Screenshots
| Main Screen | Export Notes | Delete Confirmation | Create Note |
|:---:|:---:|:---:|:---:|
| <img src="screenshots/MainScreen.jpeg" width="200" /> | <img src="screenshots/ExportDropdown.jpeg" width="200" /> | <img src="screenshots/DeleteIconOnClickAlert.jpeg" width="200" /> | <img src="screenshots/CreateNote.jpeg" width="200" /> |

## ✨ Features
- **Dynamic Theming:** Supports Material 3 Dynamic Colors (Android 12+), automatically adapting to the user's wallpaper.
- **Dark Mode Support:** Fully optimized high-contrast dark theme.
- **Local Persistence:** Uses **Room Database** for offline note storage and fast performance.
- **Export to CSV:** Integrated with `Apache Commons CSV` to export notes for external use.
- **Smooth Animations:** Powered by Jetpack Compose's `animateContentSize` for a fluid user experience.
- **Safe Deletion:** Interactive `BasicAlertDialog` to prevent accidental data loss.

## 🛠 Tech Stack
- **UI:** Jetpack Compose (100% Kotlin)
- **Architecture:** MVVM (Model-View-ViewModel)
- **Database:** Room SQLite
- **Navigation:** Compose Navigation
- **External Libs:** Apache Commons CSV

## 🚀 Technical Highlights
- **Contrast Optimization:** Implemented custom `Surface` logic to ensure accessibility/readability across dynamic color palettes.
- **State Management:** Utilized `ViewModel` with `StateFlow` to handle real-time UI updates.
- **Coroutines:** Asynchronous database operations to ensure a lag-free UI.

## Next Addition
- **Cloud Sync:** Future plans to integrate Firebase for cross-device note synchronization.
- **Rich Text Editing:** Adding support for formatting options like bold, italics, and bullet points.
- **Search and file upload:** Implementing a search feature and allowing users to attach files to their notes.