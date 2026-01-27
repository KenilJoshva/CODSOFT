# 💡 Task 2: Quote of the Day App

**CodSoft Internship - Android App Development**

A minimalist and inspiring Android application that delivers a new quote every day. Built with **Kotlin** and **XML**, this app helps users discover, share, and save their favorite motivational quotes with a clean and modern user interface.

## 🚀 Key Features

### 1. **Daily Inspiration**
* **Instant Quotes:** Displays a fresh, thought-provoking quote immediately upon launching the app.
* **Refresh Functionality:** Users can tap a "New Quote" button to fetch a random quote instantly (uses a local database or API).
* **Category Support:** Quotes cover various topics like Success, Life, Motivation, and Wisdom.

### 2. **Interactive & Social**
* **Share Feature:** Integrated Android `Intent` allows users to share quotes directly to WhatsApp, Instagram, or Twitter with a single tap.
* **Copy to Clipboard:** A dedicated button lets users copy the text to their clipboard for easy pasting elsewhere.
* **Favorite List:** Users can "Heart" ❤️ a quote to save it to their personal Favorites list for offline viewing.

### 3. **Modern UI/UX**
* **Clean Design:** Uses **CardView** and distinct typography to make the text the focus.
* **Animations:** Smooth transitions when loading new quotes to enhance the user experience.
* **Responsive Layout:** Optimized for various screen sizes using `ConstraintLayout`.

## 🛠️ Tech Stack
* **Language:** Kotlin
* **UI:** XML, ConstraintLayout, CardView
* **Architecture:** MVVM (Model-View-ViewModel) pattern
* **Networking:** Retrofit / Volley (if using an API) OR Local JSON Data
* **Data Storage:** SharedPreferences / SQLite (for saving favorites)
* **IDE:** Android Studio

## 📸 Screenshots
*(Add screenshots of your app here - e.g., the Main Quote Screen and Favorites Screen)*

## 📥 How to Run
1.  Clone this repository:
    ```bash
    git clone [https://github.com/KenilJoshva/CODSOFT.git](https://github.com/KenilJoshva/CODSOFT.git)
    ```
2.  Open **Android Studio**.
3.  Select **Open an existing project** and navigate to the `QuoteOfTheDay` folder.
4.  Let Gradle sync finish.
5.  Run the app on an Emulator or Physical Device.

---
*Developed by [Kenil Joshva V M] for the CodSoft Internship (January 2026).*