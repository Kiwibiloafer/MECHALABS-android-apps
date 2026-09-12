# MechaLabs — Universal ESP32 IoT Controller App

Aplikasi Android native offline berbasis **BLE (Bluetooth Low Energy)** untuk mengontrol dan memonitoring sensor IoT secara universal menggunakan ESP32. Dibangun menggunakan **Android Studio** dengan arsitektur modern, performa ringan, dan keamanan tinggi.

## 🎯 Tujuan

Aplikasi ini dibuat sebagai **media pembelajaran di MECHATRON** untuk:
- Memahami konsep IoT dan komunikasi BLE
- Belajar mengimplementasikan arsitektur Clean Architecture di Android
- Mempraktikkan integrasi hardware (ESP32) dengan software (Android)
- Mengembangkan aplikasi dengan UI modern (Jetpack Compose) dan design system Neo-Brutalism
- Memahami real-time data streaming dan device control

## 📋 Fitur

### Fitur Utama
- **BLE Device Scanning** — Mendeteksi dan menampilkan perangkat ESP32 nearby
- **Universal Sensor Support** — Auto-detect sensor dari GATT services atau manual configuration
- **Real-time Monitoring** — Streaming data sensor secara real-time via BLE notifications
- **Actuator Control** — Kontrol actuator (relay, LED, motor) dengan toggle switch dan slider
- **Widget Configuration** — Configure sensor/actuator dengan custom UUID, min/max values, dan detection rules
- **Data Logging** — Simpan riwayat data sensor ke local database
- **Timeline History** — View riwayat aktivitas dengan timeline UI
- **Neo-Brutalism UI** — Tampilan industrial yang kaku, fungsional, dan modern

### Fitur Tambahan (Future)
- Chart/grafik historis menggunakan Vico
- Export data ke CSV
- Biometric authentication (fingerprint)
- AES-256 encryption untuk data sensitif
- Device whitelist management

## 🏗️ Tech Stack

| Komponen | Teknologi | Versi |
|:---|:---|:---|
| **Language** | Kotlin | 1.9+ |
| **UI Framework** | Jetpack Compose + Material 3 | Compose BOM 2024.02.00 |
| **Architecture** | MVVM + Clean Architecture | - |
| **BLE Library** | Nordic Semiconductor Android BLE Library | 2.6.1 |
| **DI** | Hilt (Dagger) | 2.60.1 |
| **Async** | Kotlin Coroutines + Flow | - |
| **Navigation** | Jetpack Navigation Compose | 2.7.7 |
| **Local DB** | Room Database | 2.8.4 |
| **Charts** | Vico | 1.14.0 |
| **Biometric** | AndroidX Biometric | 1.2.0-alpha05 |
| **Min SDK** | Android 7.0 (API 26) | - |
| **Target SDK** | Android 14 (API 34) | 37 (compileSdk) |
| **Java Version** | Java 17 | - |

## 🔄 Alur Aplikasi

### User Flow
```
Splash Screen (2 detik)
    ↓
Home Screen
    ├─ Scan BLE Devices
    └─ Tap Device → Dashboard Screen
        ├─ View Sensor Cards (Real-time data)
        ├─ Control Actuators (Toggle/Slider)
        ├─ Add Widget → WidgetConfigScreen
        └─ View History → HistoryScreen
```

### System Flow
```
ESP32 Device
    ↓ BLE Advertising
Android App (BLE Scanner)
    ↓ Connection
MechalabsBleManager (Nordic BLE)
    ↓ GATT Operations
BleRepository
    ↓ StateFlow/Flow
ViewModels (Home, Dashboard, WidgetConfig)
    ↓ UI State
Compose UI (Screens & Components)
    ↓ User Actions
BleRepository → MechalabsBleManager → ESP32
```

### Data Flow
```
Sensor Data → BLE Notify → Repository → Room DB → ViewModel → UI
User Command → UI → ViewModel → Repository → BLE Write → ESP32
```

## 📁 Struktur Project

```
app/src/main/java/com/mechalabs/controller/
├── data/                          # Data Layer
│   ├── ble/                      # BLE implementation
│   │   ├── BleRepositoryImpl.kt
│   │   ├── BleScannerImpl.kt
│   │   └── MechalabsBleManager.kt
│   ├── db/                       # Room Database
│   │   ├── AppDatabase.kt
│   │   ├── dao/
│   │   │   ├── SensorConfigDao.kt
│   │   │   └── SensorDataDao.kt
│   │   └── entity/
│   │       ├── SensorConfigEntity.kt
│   │       └── SensorDataEntity.kt
│   └── repository/              # Repository implementations
│       └── SensorRepositoryImpl.kt
├── domain/                        # Domain Layer
│   ├── model/                    # Domain models
│   │   ├── BleDevice.kt
│   │   ├── SensorModels.kt
│   │   └── SensorType.kt
│   ├── repository/               # Repository interfaces
│   │   ├── BleRepository.kt
│   │   └── SensorRepository.kt
│   └── usecase/                  # Business logic
│       └── AutoDetectSensorsUseCase.kt
├── presentation/                 # Presentation Layer
│   ├── components/               # Reusable Composables
│   │   ├── NeoComponents.kt
│   │   ├── SensorChart.kt
│   │   └── StatusIndicator.kt
│   ├── screen/                   # Screens
│   │   ├── home/
│   │   │   └── HomeScreen.kt
│   │   ├── dashboard/
│   │   │   ├── DashboardScreen.kt
│   │   │   └── SensorCardComponents.kt
│   │   ├── config/
│   │   │   └── WidgetConfigScreen.kt
│   │   └── history/
│   │       └── HistoryScreen.kt
│   └── viewmodel/                # ViewModels
│       ├── HomeViewModel.kt
│       ├── DashboardViewModel.kt
│       └── WidgetConfigViewModel.kt
├── di/                           # Dependency Injection (Hilt)
│   ├── BleModule.kt
│   ├── DatabaseModule.kt
│   └── RepositoryModule.kt
├── navigation/                   # Navigation
│   ├── NavGraph.kt
│   └── Screen.kt
├── screen/                       # Screens
│   └── splash/
│       └── SplashScreen.kt
├── theme/                        # Theme & Colors
│   ├── Color.kt
│   ├── Theme.kt
│   └── Type.kt
├── util/                         # Utilities
│   ├── BiometricHelper.kt
│   ├── CryptoHelper.kt
│   ├── CsvExporter.kt
│   └── BlePermissionHelper.kt
├── MainActivity.kt
└── MechaLabsApp.kt
```

## 🎨 Design System

Aplikasi mengadopsi gaya desain **Neo-Brutalism**:
- **Typography** — Menggunakan *Archivo Narrow*, *Space Grotesk*, dan *Space Mono*
- **Strict Grid & Solid Borders** — Sudut kaku tajam (radius 0px) dengan garis tepi hitam solid 2px
- **Hard Shadow Depth** — Bayangan 4px x 4px warna hitam solid (tanpa blur)
- **High-Contrast Colors** — "Caution Yellow", Absolute Black, Stark White

## 🚀 Cara Menjalankan

### Prerequisites
- Android Studio Hedgehog | 2023.1.1 atau lebih baru
- JDK 17
- Android SDK API 37
- ESP32 dengan BLE support

### Setup
1. Clone repository
2. Buka project di Android Studio
3. Sync Gradle
4. Build dan run di Android device/emulator dengan BLE support

### ESP32 Setup
ESP32 harus dikonfigurasi dengan:
- BLE Server dengan GATT services
- Environmental Sensing Service (0x181A) untuk sensor standar
- Custom services untuk actuator/control
- Characteristic dengan notify/indicate properties untuk real-time data

## 📚 Referensi

- [Nordic BLE Library Documentation](https://github.com/NordicSemiconductor/Android-nRF-Connect-Library)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Room Database Documentation](https://developer.android.com/training/data-storage/room)
- [Clean Architecture Guide](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)

## 📝 License

Project ini dibuat untuk keperluan pembelajaran di MECHATRON.

---

**MechaLabs — Universal ESP32 IoT Controller App**

