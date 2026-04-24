<div align="center">

  <img src="app/src/main/res/drawable/splash.png" alt="SmartDine Logo" width="150" height="150" />

  <h1>🍽️ SmartDine</h1>
  <p><strong>A Complete Booking Platform for Restaurants & Events</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Android-Java-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android Java" />
    <img src="https://img.shields.io/badge/Firebase-Firestore%20%7C%20Auth-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" alt="Firebase" />
    <img src="https://img.shields.io/badge/Admin%20Panel-HTML%2FCSS%2FJS-007ACC?style=for-the-badge&logo=html5&logoColor=white" alt="Admin Panel" />
  </p>

  <p>
    <i>SmartDine bridges the gap between food lovers and restaurant management through a seamless Android app and a powerful Web Admin Panel.</i>
  </p>

</div>

<br/>

## ✨ Why SmartDine?
- 🔄 **One Ecosystem:** Connects customers and restaurant/admin operations flawlessly.
- ⚡ **Real-Time Sync:** Faster booking handling with real-time Firestore-backed workflows.
- 🎭 **Versatile:** Supports both normal table reservations and large-scale event bookings.
- 🎁 **Dynamic Promotions:** Includes offer/promotion management directly from the admin side.

---

## 🎯 Features

### 📱 Android App (Customer Side)
- 🔐 **Secure Authentication:** Email/password authentication using Firebase Auth.
- 📜 **Explore & Browse:** Discover restaurants and explore detailed menu items.
- 🍽️ **Dine-In Booking:** Complete booking flow with details and real-time updates.
- 🎉 **Event Planning:** Dedicated event booking flow with event-specific data requirements.
- 📋 **My Bookings:** Track status (Pending, Confirmed, Cancelled, Completed) easily.
- 👤 **User Profile:** Manage personal information and settings.
- 🏷️ **Exclusive Offers:** Dedicated section for offers synced directly from the admin panel.

### 💻 Admin Panel (Web Side)
- 🛡️ **Admin Portal:** Secure admin login via Firebase Auth.
- 📊 **Organized Dashboard:** Separate tabs for table bookings and event bookings.
- 🚦 **Status Tracking:** Update booking status (`pending`, `confirmed`, `completed`, `cancelled`).
- 🗑️ **Management:** Full control to delete and manage past bookings/events.
- 📢 **Offers Control:** Full Offers CRUD (Create, Read, Update, Delete).

---

## 🛠️ Tech Stack

### 📱 Mobile App
- **Language:** Java
- **Platform:** Android SDK
  - `minSdk`: 33
  - `targetSdk`: 36
  - `compileSdk`: 36
- **UI/UX:** AndroidX + Material Design Components
- **Images:** Glide for efficient image loading

### 🌐 Admin Panel
- **Frontend:** HTML5, CSS3, Vanilla JavaScript
- **Integration:** Firebase Web SDK (modular v10)

### ☁️ Backend (Firebase)
- **Authentication:** Secure Email/Password login
- **Database:** Cloud Firestore (NoSQL)
- **Storage:** Firebase Storage (available in app dependencies)
- **Analytics:** Firebase Analytics and Cloud Messaging (available in app dependencies)

---

## 🏗️ Architecture Overview

> 💡 **Core Concept:** Both the Android app and the Web Admin panel read and write to the exact same Firestore collections, ensuring 100% synchronization.

- Customer actions (e.g., creating a booking) instantly appear on the admin panel.
- Admin actions (e.g., changing status or adding offers) immediately reflect in the customer app.

### 🗄️ Core Firestore Collections
* `users` — Customer and Admin profiles
* `restaurants` — Core restaurant data
* `halls` — Available event venues
* `bookings` — Both Dine-In and Event bookings
* `offers` — Active promotional deals

---

## 📂 Project Structure

```text
smartDine/
 ┣ 📂 app/                    # Android app module
 ┃ ┣ 📂 src/main/java/        # Activities, models, adapters, services
 ┃ ┣ 📂 src/main/res/         # XML layouts, drawables, values
 ┃ ┗ 📜 google-services.json  # Firebase Config (Generated)
 ┣ 📂 admin-panel/            # Web admin dashboard
 ┃ ┣ 📜 index.html            # Main Dashboard & Firebase Setup
 ┃ ┣ 📜 app.js                # Core Admin Logic
 ┃ ┣ 📜 styles.css            # Custom Styling
 ┃ ┗ 📜 README.md             # Admin specific notes
 ┣ 📂 gradle/                 # Gradle Wrapper
 ┣ 📜 build.gradle.kts        # Project-level Gradle
 ┗ 📜 settings.gradle.kts     # Gradle Settings
```

---

## 🚀 Quick Start

### Prerequisites
- [Android Studio](https://developer.android.com/studio) & JDK 11
- A Firebase project (Auth + Firestore enabled)
- Git installed on your system.

### 1️⃣ Clone the Repository
```bash
git clone https://github.com/ranayasir-90/smartDine.git
cd smartDine
```

### 2️⃣ Configure Firebase
- Download `google-services.json` from Firebase and place it inside the `app/` directory.
- Verify Firebase config values in `admin-panel/index.html`.
- Ensure **Authentication** (Email/Password) and **Firestore Database** are enabled in your Firebase Console.

### 3️⃣ Run Android App
1. Open the project in **Android Studio**.
2. Let Gradle sync completely.
3. Run on an emulator or physical device (Android 13+).

### 4️⃣ Run Admin Panel
* **Option A (Direct):** Open `admin-panel/index.html` directly in any browser.
* **Option B (Local Server - Recommended):**
  ```bash
  cd admin-panel
  python -m http.server 8000
  ```
  Then open `http://localhost:8000` in your browser.

---

## 📸 Screenshots

All screenshots are loaded from `app/src/docs/`.

### App Flow (User Journey)

`Drawer -> Home -> Menu -> Table Booking -> Event Booking -> My Bookings -> My Profile`

| 1️⃣ 📱 App Drawer | 2️⃣ 🏠 Home Screen | 3️⃣ 📜 Menu Screen | 4️⃣ 🍽️ Table Booking |
| :---: | :---: | :---: | :---: |
| <img src="app/src/docs/Drawer.jpg" alt="App Drawer" width="200"/> | <img src="app/src/docs/Home-screen.jpg" alt="Home Screen" width="200"/> | <img src="app/src/docs/Menu-screen.jpg" alt="Menu Screen" width="200"/> | <img src="app/src/docs/Table-booking-screen.jpg" alt="Table Booking" width="200"/> |

| 5️⃣ 📅 Event Booking | 6️⃣ 📋 My Bookings | 7️⃣ 👤 My Profile |
| :---: | :---: | :---: |
| <img src="app/src/docs/Plan-event-screen.jpg" alt="Event Booking" width="200"/> | <img src="app/src/docs/My-bookings.jpg" alt="My Bookings" width="200"/> | <img src="app/src/docs/My-profile.jpg" alt="My Profile" width="200"/> |

---

## 🔒 Security Notes
- Keep **Firestore rules** strict in production to prevent unauthorized access.
- Only trusted and verified users should have admin credentials.
- Avoid exposing sensitive production configurations in public repositories.

---

## 🤝 Contributing
Contributions are always welcome!
1. Fork this repository.
2. Create a feature branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

---

<div align="center">
  <p>Developed with ❤️ by <a href="https://github.com/ranayasir-90">M. Yasir</a></p>
</div>
