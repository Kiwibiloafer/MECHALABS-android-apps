 # Mechalabs — Universal ESP32 IoT Controller App

Aplikasi Android native offline berbasis **BLE (Bluetooth Low Energy)** untuk mengontrol dan memonitoring sensor IoT secara universal menggunakan ESP32. Dibangun menggunakan **Android Studio** dengan arsitektur modern, performa ringan, dan keamanan tinggi.

## Referensi Design

Berdasarkan desain terbaru dari platform Stitch ("MechaLabs Industrial Control"), aplikasi ini mengadopsi gaya desain **Neo-Brutalism**:
- **Neo-Brutalism Style** — Tampilan industrial yang kaku, fungsional, tegas, dan tebal.
- **Typography** — Menggunakan *Archivo Narrow*, *Space Grotesk*, dan *Space Mono*.
- **Strict Grid & Solid Borders** — Sudut kaku tajam (radius 0px) dengan garis tepi hitam solid 2px.
- **Hard Shadow Depth** — Bayangan 4px x 4px warna hitam solid (tanpa blur). Saat di-klik, bayangan mengecil.
- **High-Contrast Colors** — "Caution Yellow", Absolute Black, Stark White.

---

## Tech Stack

| Komponen | Teknologi |
|:---|:---|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Architecture** | MVVM + Clean Architecture |
| **BLE Library** | Nordic Semiconductor Android BLE Library |
| **DI** | Hilt (Dagger) |
| **Async** | Kotlin Coroutines + Flow |
| **Navigation** | Jetpack Navigation Compose |
| **Local DB** | Room Database |
| **Charts** | Vico |

---

## Phases / Tahapan Pengerjaan

### Phase 1 — Project Setup & Foundation (Selesai)
- Setup struktur package Clean Architecture
- Setup Material 3 Theme (Neo-Brutalism)
- Custom komponen UI bergaya Neo-Brutalism
- Implementasi Splash Screen
- Implementasi PIN Lock Screen
- Integrasi Hilt Application Class

### Phase 2 — BLE Core Engine (Sedang Dikerjakan)
- Integrasi Nordic BLE Library
- Implementasi BLE Scanner (discovery perangkat)
- Connection Manager dengan auto-reconnect
- GATT Service/Characteristic parser dasar
- Implementasi permission handling (Bluetooth, Location)

### Phase 3 — Sensor Management System
- Universal GATT Characteristic mapping
- Sensor Selector UI
- Auto-detect sensor dari GATT services
- Room database schema untuk config & data

### Phase 4 — Dashboard & Monitoring UI
- Home Screen (device list)
- Dashboard Screen (Bento Grid layout)
- Real-time data streaming via BLE Notifications
- Chart/grafik historis menggunakan Vico

### Phase 5 — Actions & Control
- Actions panel dengan quick controls
- Toggle switches & Slider
- Command writing ke ESP32

### Phase 6 — History, Notifications & Data
- Timeline view untuk riwayat aktivitas
- Data logging ke Room Database
- Export data ke CSV

### Phase 7 — Security Hardening
- App-layer AES-256 encryption
- Biometric authentication (fingerprint)
- Device whitelist management
