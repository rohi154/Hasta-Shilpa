# Hasta-Shilpa - Artisan App

Hasta-Shilpa is a GenAI-powered app for Bamboo & Cane artisans in the Western Ghats to discover modern design trends, download blueprints, track materials, and list products for sale.

## Features

*   **Design Trends Feed (Home)**: View modern product designs with material tags.
*   **Blueprint Zoom & Export**: View a zoomable blueprint and export a PDF with measurements and construction notes.
*   **Material Tracker & GenAI Price Suggester**: Input materials and hours worked, then use the Claude AI API to calculate material cost, labor cost, and suggest optimal local and premium selling prices.
*   **Marketplace (Simulated)**: A grid of products listed by the artisan to simulate market interaction.
*   **Settings / Profile**: Customize language and view artisan profile.

## Setup Instructions

1.  **Anthropic API Key**: The Price Suggester requires an Anthropic API Key (Claude). 
    *   Open `local.properties` in the root of the project.
    *   Add your API key like this: `GROQ_API_KEY=your_groq_key_here`
    *   Rebuild the project. The app will securely inject the key during API calls.
2.  **Running the Project**:
    *   Open the project in Android Studio.
    *   Click the "Sync Project with Gradle Files" button to ensure all dependencies are downloaded.
    *   Select an emulator or a physical device running Android 7.0 (API 24) or higher.
    *   Click "Run" (the green play button).

## Architecture

This project is built using modern Android development practices:
*   **UI**: Jetpack Compose (Material 3)
*   **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
*   **Local Data**: Room Database
*   **Remote API**: Retrofit + OkHttp (for Anthropic Claude API)
*   **Dependency Injection**: Hilt
*   **Image Loading**: Coil
*   **Navigation**: Jetpack Navigation Compose
