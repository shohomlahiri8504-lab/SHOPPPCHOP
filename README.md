# SHOPPPCHOP 🛒✨

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-M3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material Design 3](https://img.shields.io/badge/Material%20Design-3-757575?style=flat-square&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

---

## 📖 Overview

**SHOPPPCHOP** is a modern, high-performance, feature-rich Android e-commerce ecosystem built from the ground up using **Jetpack Compose** and **Material Design 3 (M3)**. It provides a seamless, delightful, and responsive shopping experience for customers alongside a powerful **Seller Dashboard** for merchants to manage products, inventory, orders, and business analytics.

Designed with modern Android development best practices, SHOPPPCHOP adheres to clean architecture principles (MVVM), unidirectional data flow (UDF) with `StateFlow`, full edge-to-edge support, and dynamic theming.

---

## 🏗️ Architecture Diagram

The application follows the **MVVM (Model-View-ViewModel)** architecture pattern with clean repository separation, ensuring robust testability and modular maintainability:

```mermaid
graph TD
    subgraph UI Layer ["UI Layer (Jetpack Compose)"]
        A[Screens / Composables] --> B[ViewModels (StateFlow)]
    end

    subgraph Domain / Business Logic ["Business Logic Layer"]
        B --> C[Repositories / Managers]
    end

    subgraph Data & Persistence Layer ["Data & Persistence Layer"]
        C --> D[ProductRepository]
        C --> E[CartRepository]
        C --> F[OrderRepository]
        C --> G[SellerRepository]
        C --> H[CatalogPersistenceManager]
    end

    subgraph External & Services ["External Integrations"]
        I[Razorpay Payment Handler]
        J[Firebase Services]
    end

    C -.-> I
    C -.-> J
```

---

## ✨ Key Features

### 🛍️ Customer Experience
- **Dynamic Home Screen**: Features promotional banner carousels, category quick-filters, flash sales with live countdowns, and curated product grids.
- **Advanced Search & Filtering**: Instant search bar with rich filter & sort bottom sheet (by price, rating, category, discount).
- **Comprehensive Product Details**: High-resolution image galleries, rating & review breakdowns, pincode delivery checker, related recommendations, and stock indicators.
- **Wishlist & Cart Management**: Easily save favorite items or manage cart quantities with coupon wallet integration and price calculation.
- **Multi-step Checkout & Payments**: Seamless address book selection, delivery scheduling, and integrated **Razorpay** payment gateway simulation.
- **Order Tracking Timeline**: Real-time order status tracking (Placed, Packed, Shipped, Out for Delivery, Delivered) with visual milestone timelines.
- **Notification Center & Help Support**: Push notification inbox and interactive AI-powered customer support chat.

### 📈 Seller Portal
- **Merchant Authentication**: Dedicated seller login and registration flow.
- **Seller Dashboard**: Real-time business metrics, revenue summaries, order fulfillment tracking, and quick management shortcuts.
- **Product & Inventory Management**: Add, update, and remove products with image attachments, stock level controls, and pricing tiers.
- **Order Management**: Accept, pack, ship, and complete customer orders directly from the seller view.

### 🎨 Design & UI/UX
- **Material Design 3**: Fully realized M3 color systems, dynamic color support (Android 12+), expressive typography, and custom shaped components.
- **Edge-to-Edge Display**: Immersive layouts respecting system windows and navigation insets.
- **Smooth Animations**: Expressive motion schemes and card morphing transitions.

---

## 🛠️ Tech Stack & Libraries

- **Language**: [Kotlin](https://kotlinlang.org/) (Coroutines & Flow for asynchronous operations)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Design System**: [Material 3 (M3)](https://m3.material.io/)
- **Architecture**: MVVM + Repository Pattern
- **Navigation**: Compose Navigation
- **Payments**: Razorpay SDK integration handler
- **Testing**: JUnit, AndroidX Test Instrumentation (`AdvancedFeaturesTest`, `CatalogPersistenceTest`)

---

## 📂 Project Structure

```tree
com.example.shopppchop/
├── data/
│   ├── model/           # Data models (Product, CartItem, Order, User, Address, Coupon, etc.)
│   ├── payment/         # Payment gateways & handlers (RazorpayPaymentHandler)
│   └── repository/      # Repositories & persistence managers (ProductRepository, CartRepository, etc.)
├── payment/             # Payment processing modules
├── seller/
│   ├── data/            # Seller data models & repositories
│   ├── ui/              # Seller screens (Dashboard, Inventory, AddProduct, Orders, Profile, Auth)
│   └── viewmodel/       # Seller ViewModels
├── ui/
│   ├── components/      # Reusable Compose components (BannerCarousel, ProductCard, PincodeChecker, etc.)
│   ├── navigation/      # Navigation graph & routes
│   ├── screens/         # Customer screens (Home, Cart, Checkout, ProductDetails, Profile, etc.)
│   └── theme/           # Color, Theme, Type definitions (Material 3)
└── viewmodel/           # Customer ViewModels (AuthViewModel, CartViewModel, CheckoutViewModel, ProductViewModel)
```

---

## 🚀 Getting Started & Setup Instructions

### Prerequisites
- **Android Studio**: Ladybug / Koala or newer recommended.
- **JDK**: Version 17 or higher.
- **Android SDK**: API level 24 (Nougat) to API level 35+ (Android 15).

### Step 1: Clone the Repository
```bash
git clone https://github.com/your-username/SHOPPPCHOP.git
cd SHOPPPCHOP
```

### Step 2: Open in Android Studio
1. Open Android Studio and select **Open an Existing Project**.
2. Navigate to and select the `SHOPPPCHOP` root folder.
3. Allow Gradle to sync dependencies automatically.

### Step 3: Configure API Keys (Optional)
If using cloud services (e.g., Firebase, Razorpay), add your configuration files (`google-services.json`) to the `app/` directory and set up properties in `local.properties`.

### Step 4: Build and Run
- **Build APK**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Run Unit & Instrumented Tests**:
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:
1. Fork the repository.
2. Create your feature branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.
