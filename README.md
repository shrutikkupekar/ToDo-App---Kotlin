# 📝 Compose To-Do App

A modern and minimal To-Do list app built entirely with **Jetpack Compose** and **Kotlin**.  
This project demonstrates state management, data modeling, and state hoisting principles in a clean, functional Compose UI.  
The app allows users to add, complete, and delete tasks while maintaining a responsive and accessible design.  
It also ensures smooth configuration change handling through `rememberSaveable`, keeping the list intact when the screen rotates or the configuration changes.

---

## 📖 App Overview

Compose To-Do is a simple productivity app designed to help users manage daily tasks efficiently.  
It features two sections — **Active Tasks** and **Completed Tasks** — that update automatically as users mark items complete or revert them back to active.

Users can:
- Add a new task using a text input and “Add” button (with validation to prevent blank entries).
- View tasks in real time as they’re added to the list.
- Check a box to mark an item complete (moves it to the Completed section).
- Uncheck a completed item to move it back to Active.
- Delete tasks from either section instantly.
- Rotate the device or emulator without losing the current list (thanks to `rememberSaveable`).

The app runs smoothly on both phones and tablets and was optimized for Android 13 and 14 emulators on M-series Macs.

---

## ⚙️ Requirements

To run the app smoothly, please ensure:
- **Android Version:** Android 13 (API 33) or Android 14 (API 34)  
  (Avoid Android 15 preview images due to known emulator instability.)
- **Emulator Settings (for 8 GB RAM Macs):**
  - **Graphics:** Hardware - Metal
  - **RAM:** 2 GB
  - **VM Heap:** 512 MB
  - **CPU Cores:** 2
- **Android Studio:** Hedgehog or newer (Kotlin 2.0+ with Compose Compiler Plugin)

---

## 🧠 Concepts Used

| Concept | Description |
|----------|--------------|
| **Data Class** | `TodoItem` models each task using immutable data (id, label, done). |
| **State** | `mutableStateOf` and `mutableStateListOf` used to manage dynamic UI data. |
| **remember & rememberSaveable** | Preserve state during recompositions and configuration changes (e.g., screen rotation). |
| **State Hoisting** | `TodoScreen` owns state; `TodoRow` and `TodoScaffold` are stateless composables that receive data and callbacks. |
| **Compose Layouts** | Structured using `Row`, `Column`, `LazyColumn`, `OutlinedTextField`, `Button`, `Checkbox`, and `IconButton`. |
| **Empty States** | Friendly messages ("No items yet") displayed when sections are empty. |
| **Recomposition Awareness** | UI updates only what changes, ensuring efficiency and clarity. |

---

## 🚀 Features

✅ Add new tasks with input validation  
✅ Mark tasks as complete or move them back to active  
✅ Delete tasks instantly from any section  
✅ Persistent state across rotation (session-level persistence)  
✅ Responsive and accessible Material 3 UI  
✅ Clean architecture following unidirectional data flow

---

## 🖼️ Screenshots
![Screenshot 2025-10-04 at 11.52.57 AM.png](Screenshots/Screenshot%202025-10-04%20at%2011.52.57%E2%80%AFAM.png)
![Screenshot_20251004_155317.png](Screenshots/Screenshot_20251004_155317.png)
![Screenshot_20251004_155736.png](Screenshots/Screenshot_20251004_155736.png)
![Screenshot_20251004_155804.png](Screenshots/Screenshot_20251004_155804.png)
![Screenshot_20251004_155816.png](Screenshots/Screenshot_20251004_155816.png)

## 🛠️ Tech Stack

- **Language:** Kotlin
- **Framework:** Jetpack Compose (Material 3)
- **IDE:** Android Studio (Hedgehog or later)
- **Architecture:** State Hoisting + Unidirectional Data Flow
- **Persistence:** `rememberSaveable` for session retention

---

## 📂 Project Structure

ComposeTodo/
├── app/
│ ├── src/
│ │ ├── main/
│ │ │ ├── java/com/example/composetodo/MainActivity.kt
│ │ │ ├── AndroidManifest.xml
│ │ │ └── res/
│ ├── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── screenshots/
│ ├── todo_active.png
│ └── todo_completed.png
└── README.md