# 🧪 Resin Calculator Assistant

<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" width="120" alt="App Logo"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android" alt="Platform"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Firebase-Firestore-FFCA28?style=for-the-badge&logo=firebase" alt="Firebase"/>
  <img src="https://img.shields.io/badge/Min%20SDK-26-blue?style=for-the-badge" alt="Min SDK"/>
</p>

---

## 📖 About

**Resin Calculator Assistant** is an Android application developed for artists, crafters, and manufacturers working with epoxy/resin. The app automatically calculates exactly how many grams of each additive (pigment, hardener, filler, etc.) you need, based on the specified base resin amount.

Users can save their calculated recipes to **Firebase Firestore** and retrieve them at any time.

---

## ✨ Features

- 🔢 **Real-time Calculation**: Gram amounts update instantly as percentage values are entered
- ➕ **Dynamic Component Management**: Add or remove as many component rows as needed
- 📊 **Summary Table**: A detailed table showing all components, their percentages, and gram amounts
- 💾 **Save Recipes**: Save calculated recipes to Firebase by name
- 📋 **Saved Recipes**: List, view details, and delete previously saved recipes
- 🔐 **Anonymous Authentication**: Data security via Firebase Anonymous Auth
- 🎨 **Material Design 3**: Modern and clean user interface

---

## 📱 Screens

| Screen | Description |
|--------|-------------|
| **Home Screen** (`MainActivity`) | Entry screen where base resin amount and number of components are entered |
| **Calculation Screen** (`CalculationActivity`) | Main screen where component names and percentages are entered with live calculation |
| **Saved Recipes** (`SavedRecipesActivity`) | Screen listing recipes saved in Firebase |

---

## 🧮 Calculation Logic

The app uses a **"percentage relative to base resin"** approach. The formula is:

```
Additive Amount (g) = (Base Resin Amount × Percentage) / (100 - Percentage)
```

**Example:** To use 20% pigment with 100g of base resin:
```
Pigment = (100 × 20) / (100 - 20) = 2000 / 80 = 25 g
```

This formula calculates additives based on the **base resin amount**, not the total mixture ratio.

---

## 🏗️ Project Structure

```
app/src/main/java/com/sare/asistan/
│
├── MainActivity.kt           # Home screen - input fields
├── CalculationActivity.kt    # Calculation screen - core business logic
├── SavedRecipesActivity.kt   # Saved recipes list
├── RecipeAdapter.kt          # RecyclerView adapter
└── Recipe.kt                 # Data models (Recipe, Additive)
```

---

## 🛠️ Tech Stack

| Technology | Usage |
|------------|-------|
| **Kotlin** | Primary programming language |
| **Android SDK 36** | Target platform |
| **View Binding** | Type-safe binding with XML layouts |
| **Firebase Auth** | Anonymous authentication |
| **Firebase Firestore** | Cloud-based database |
| **Material Design 3** | UI components (TextInputLayout, AlertDialog) |
| **RecyclerView** | Recipe list display |
| **AndroidX Splash Screen** | Launch screen |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 26+
- A Google Firebase project

### Steps

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/ResinCalculater.git
   cd ResinCalculater
   ```

2. **Firebase Setup:**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Create a new project
   - Add an Android app (Package: `com.sare.asistan`)
   - Copy `google-services.json` into the `app/` directory
   - Enable **Anonymous** sign-in under **Authentication** → **Sign-in method**
   - Create a **Firestore Database**

3. **Open the project in Android Studio and run it.**

### Recommended Firebase Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/recipes/{recipeId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

---

## 📂 Data Model

### `Recipe` (Firestore Document)
```kotlin
data class Recipe(
    var id: String = "",           // Firestore document ID
    val recipeName: String = "",   // Recipe name
    val baseAmount: Double = 0.0,  // Base resin amount (g)
    val additives: List<Additive>, // List of additives
    val timestamp: Long            // Creation timestamp
)
```

### `Additive` (Nested Object)
```kotlin
data class Additive(
    val name: String = "",        // Component name (e.g. Pigment, Hardener)
    val percentage: Double = 0.0, // Percentage ratio
    val amount: Double = 0.0      // Calculated gram amount
)
```

---

## 🤝 Contributing

1. Fork this repository
2. Create a new branch (`git checkout -b feature/new-feature`)
3. Commit your changes (`git commit -m 'Add new feature'`)
4. Push your branch (`git push origin feature/new-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License.

---

<p align="center">Developer: <strong>Sare</strong> | 2024</p>
