# PulseWave - Android Music Player & Streaming Application

[![Platform](https://img.shields.io/badge/Platform-Android-10B981?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Backend](https://img.shields.io/badge/FastAPI-Python-009688?style=flat-square&logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com)

## Overview
PulseWave is a high-fidelity Android music streaming and playback application built with modern architecture. It combines a dark glass-morphism Jetpack Compose user interface, Media3 ExoPlayer audio engine, real-time synced lyrics integration, and a Python FastAPI backend.

## Key Features
- High-Fidelity Audio Engine: Powered by Media3 ExoPlayer with optimized buffer control and audio float output.
- Synced Lyrics: Real-time LRC lyric synchronization with automatic version matching and adjustable offset.
- Smart Search & Discovery: Categorized music discovery and persistent local search history.
- Favorites & Queue Management: Seamless sequential playback and automatic next-track transitions.
- Cloud Authentication: Secure Google Sign-In via Credential Manager and Supabase.
- Background Playback: Foreground media service supporting lock screen and notification shade controls.

## Tech Stack
- Client: Kotlin, Jetpack Compose, Material 3, Media3 ExoPlayer, Coil, Coroutines, Flow.
- Backend: Python FastAPI, Supabase PostgreSQL, yt-dlp audio extraction, LRCLIB API.

## Getting Started
1. Clone the repository:
   ```bash
   git clone https://github.com/ducnh20055/pulse-wave.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and run the application.
4. Start the backend server located in the `backend/` directory.

## License
Distributed under the MIT License.
