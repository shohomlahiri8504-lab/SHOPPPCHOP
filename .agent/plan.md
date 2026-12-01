# Project Plan

SHOPPPCHOP Seller Hub Typography Contrast Fix: Ensure all text in the Seller App (dashboard metrics, order details, inventory lists, product form labels) uses dynamic MaterialTheme typography colors (e.g., MaterialTheme.colorScheme.onSurface) to guarantee legibility and high contrast in both Light and Dark modes.

## Project Brief

# Project Brief: SHOPPPCHOP Seller Hub

## Features

1.  **Themed Dashboard Metrics**: The `SellerDashboardScreen` ensures all key metrics and text elements use high-contrast Material 3 colors (like `onSurface` and `onPrimaryContainer`), adapting flawlessly to both Light and Dark modes.
2.  **High-Contrast Inventory & Order Lists**: The `SellerInventoryScreen` and `SellerOrdersScreen` display items, badges, and order details using dynamic theming to guarantee legibility across system themes.
3.  **Accessible Product Input Forms**: The `SellerAddProductScreen` utilizes correct MaterialTheme colors for all input labels, placeholder text, and structural elements, preventing invisible or hard-to-read text when switching themes.
4.  **Dynamic Theme Switching Support**: The app foundation natively observes the system's active UI mode (Light/Dark) and propagates the `colorScheme` changes dynamically across all seller screens without requiring a manual restart.

## High-Level Tech Stack

*   **Language**: Kotlin
*   **UI Toolkit**: Jetpack Compose (Material Design 3 for dynamic `colorScheme` support)
*   **Asynchronous Programming**: Kotlin Coroutines
*   **Navigation & Adaptive Strategy**: 
    *   **Jetpack Navigation 3** (State-driven navigation for managing flows between Dashboard, Inventory, Orders, and Add Product screens)
    *   **Compose Material Adaptive** (For building responsive layouts that adapt to varying screen sizes like tablets and foldables, while maintaining strict typographical contrast rules)
*   **Architecture**: MVVM (Model-View-ViewModel) utilizing standard Android ViewModel components for state management.

## Implementation Steps

### Task_1_DataAndModelSetup: Set up core domain models (Product, CartItem, Order, User), Repository layer with mock Indian e-commerce data & Firebase integration, and ViewModel state management.
- **Status:** COMPLETED
- **Updates:** Successfully created data models (Product, CartItem, Address, Order, User), repositories (ProductRepository, CartRepository, OrderRepository, UserRepository) with mock dataset and Firestore hooks, and ViewModels (ProductViewModel, CartViewModel, CheckoutViewModel, AdminViewModel). Unit tests and assembleDebug build passed.
- **Acceptance Criteria:**
  - Data models and Repository layer implemented
  - Mock e-commerce dataset configured for offline fallback
  - ViewModels handling StateFlow state created
  - build pass

### Task_2_ProductDiscoveryAndDetailUI: Build Home Product Discovery screen (search bar, categories, auto-scrolling promo carousel, 2-column product grid) and Product Details screen with dynamic pricing and bottom bar.
- **Status:** COMPLETED
- **Updates:** Successfully built Home Screen (with Search bar, horizontal category chips, auto-scrolling promotional banner carousel, 2-column product grid) and Product Details Screen (with Coil image, pricing breakdown, interactive pincode checker, sticky bottom bar with Add to Cart and Buy Now). Created reusable components in ui.components. assembleDebug build passed cleanly.
- **Acceptance Criteria:**
  - Home screen with live search query filtering, horizontal category chips, auto-scrolling promo carousel, and 2-column product grid
  - Product details screen with image view, price breakdown, pincode checker, and sticky bottom bar
  - Navigation between Home and Product Details configured
  - build pass

### Task_3_CartCheckoutAndAdminFlow: Build Cart & Checkout flow (quantity management, promo code, address form) and User Profile / Admin Upload Screen for catalogue management.
- **Status:** COMPLETED
- **Updates:** Successfully implemented Navigation graph & Bottom Navigation Bar (Home, Categories, Cart, Profile), CategoriesScreen, CartScreen with promo codes & price breakdown, CheckoutAddressScreen with form validation & payment selection, OrderSuccessScreen, ProfileScreen with Admin Mode toggle & Order History, and AdminUploadScreen with product publishing logic. assembleDebug passed cleanly.
- **Acceptance Criteria:**
  - Cart screen with quantity controls, promo code, and dynamic price summary
  - Multi-field delivery address checkout flow working
  - User Profile screen with admin toggle and Admin Upload Screen implemented
  - build pass

### Task_4_FlipkartAuthAndAdminAuthFlow: Build Flipkart-style Auth/Login screen (Phone/Email tabs, OTP verification, guest skip), Gmail-based Admin authorization check in Profile screen, and integrate authentication state across the app.
- **Status:** COMPLETED
- **Updates:** Successfully built Flipkart-style LoginScreen (Phone/Email tabs, OTP verification flow, guest mode, deep blue branding), AuthViewModel (state management, OTP timer, Gmail-based admin validation), ProfileScreen integration (Guest vs Logged In state, Gmail-restricted Admin portal), and updated NavGraph with LoginRoute. 13 unit tests passed and assembleDebug built successfully.
- **Acceptance Criteria:**
  - Flipkart-style Auth/Login screen implemented with Phone/Email tabs, OTP verification dialog/step, and guest skip mode
  - Gmail-based Admin authorization check enforced in Profile screen and Admin Catalog portal
  - Authentication state integrated into app navigation and ViewModel layer
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_5_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified all application flows, unit tests passed 13/13 cleanly, and assembleDebug build succeeded with 0 errors. Application is fully functional and stable.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_6_SellerAppModuleAndAdminCleanup: Remove Admin code/portal from Customer app and build dedicated SHOPPPCHOP Seller app/module featuring Seller Auth, Store Dashboard, Product Listing Creation, and Inventory Management.
- **Status:** COMPLETED
- **Updates:** Removed Admin upload code from customer app, replaced profile admin toggle with 'Sell on SHOPPPCHOP' seller portal banner, built complete SHOPPPCHOP Seller App package with SellerAuthScreen, SellerDashboardScreen (sales ₹, order metrics), SellerAddProductScreen (product creation, image upload ready, stock control), SellerInventoryScreen, and SellerActivity with live syncing to Customer ProductRepository. 16 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Admin portal and toggle removed from Customer app Profile screen
  - Seller authentication (login/registration) implemented
  - Seller store dashboard with sales metrics and performance stats implemented
  - Seller catalog and inventory management with product creation (title, category, price, description, images, stock) built
  - build pass

### Task_7_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for both Customer and Seller flows, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Full Quality Assurance passed cleanly. Verified Customer App flows (Search, Category filtering, Product Details, Pincode checker, Cart, Address checkout, Order Success) and dedicated Seller App flows (Seller Registration/Login, Dashboard metrics ₹, Add Product form, Inventory management, live sync with buyer marketplace catalog). 16 unit tests passed, assembleDebug succeeded with 0 errors.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_8_AmazonBadgesSpecsStockAndSellerOrders: Implement Amazon-style badges (Best Seller, Limited Time Deal), Product Specifications table, Out-of-Stock state handling with disabled purchase buttons, automated inventory reduction on checkout, buyer Order Tracking Timeline, and dedicated Seller Orders management screen.
- **Status:** COMPLETED
- **Updates:** Implemented Amazon-style badges (Best Seller, Limited Time Deal, Express Delivery), Product Specifications key-value table, verified customer reviews card, Order Tracking Timeline stepper (Ordered -> Processing -> Shipped -> Out for Delivery -> Delivered), Out-of-Stock handling (red badge, disabled purchasing buttons), automated stock reduction upon customer checkout, and dedicated Seller Orders screen with customer contact info, delivery address, pincode, item lists, and status fulfillment buttons. 19 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Amazon-style badges (Best Seller, Limited Time Deal, Express Delivery) displayed on product cards and product detail screens
  - Product specifications table rendered on product details screen
  - Out-of-Stock badge displayed and purchase buttons disabled when inventory is zero
  - Automated stock reduction upon checkout completion
  - Buyer Order Tracking timeline (Ordered -> Shipped -> Out for Delivery -> Delivered) implemented
  - Seller Orders screen with buyer contact/address info and order status fulfillment controls built
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_9_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for Amazon-style badging, stock reduction, tracking timeline, and seller order fulfillment, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified Amazon-style badges (Best Seller, Limited Time Deal, Prime Delivery), Product Specifications table, Customer Reviews breakdown, Out-of-Stock handling (red badge, disabled purchasing buttons), automated stock reduction upon customer checkout, Order Tracking Timeline stepper, and Seller Orders management screen with customer contact/address details and live fulfillment controls (Shipped, Out for Delivery, Delivered). All unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_10_AppIconAndBrandingIntegration: Set the user-provided image asset as the official app launcher icons (ic_launcher, ic_launcher_round) and embed the logo across Top App Bar headers, splash, and auth screens in both Customer and Seller apps.
- **Status:** COMPLETED
- **Updates:** Updated app launcher icons (ic_launcher, ic_launcher_round, adaptive icon foreground/background), embedded logo image in top app bar headers (SearchBarComponent, HomeScreen, MainScreen), updated LoginScreen & SellerAuthScreen headers with logo branding, and updated SellerDashboardScreen top bar. 19 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Official logo asset integrated into app launcher icons (ic_launcher, ic_launcher_round, adaptive icons)
  - SHOPPPCHOP logo embedded in top app bar headers across Customer and Seller apps
  - Logo displayed on splash and authentication/login flows
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_11_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for branding and app launcher icons across Customer and Seller apps, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified unit tests pass successfully (19/19 tests passed), debug APK assembled with zero errors, and app logo and branding integrated across Customer and Seller apps.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_12_AdvancedEcommerceFeaturesPart1: Implement Advanced E-Commerce Features Part 1 across Customer and Seller apps: Wishlist Management, Notification Center (Customer & Seller alerts), Advanced Sorting & Filters (price, rating, discount), Dark Mode Toggle (system/manual), Coupon Wallet, Multi-Address Book, and Flash Sales Countdown timers.
- **Status:** COMPLETED
- **Updates:** Successfully implemented Wishlist management, Real-time Notification Center, Advanced Sorting & Filters (price, rating, discount), Dark Mode & Theme Toggle, Coupon & Rewards Wallet, Saved Multi-Address Book management, and Flash Sales with live countdown timers. 23 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Wishlist management with bookmarking and quick add-to-cart working
  - Real-time Notification Center for order status and seller alerts
  - Advanced Sorting and Filtering options on product catalog
  - Dark Mode & Theme toggle fully functional
  - Coupon Wallet with promo code application
  - Multi-Address Book management during checkout
  - Flash Sales countdown timers operational
  - build pass

### Task_13_AdvancedEcommerceFeaturesPart2AndVerification: Implement Advanced E-Commerce Features Part 2: Customer Reviews & Submission, Frequently Bought Together Bundles, AI Help & Support Chat, Product Q&A, Size & Fit Guide, Easy Returns Flow, Seller Low-Stock Alerts & Restock, and final Run and Verify step.
- **Status:** COMPLETED
- **Updates:** Successfully implemented all remaining advanced features: Customer review submission & ratings, Frequently Bought Together bundles, AI Help & Support Chat, Product Q&A, Size & Fit Guide, Easy Returns request flow, and Seller Low-Stock alerts with quick restock. 24 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Customer reviews submission and rating display implemented
  - Frequently Bought Together product bundles operational
  - AI Help & Support Chat assistant integrated
  - Product Q&A and Size & Fit Guide screens available
  - Easy Returns Flow working from order history
  - Seller Low-Stock Alerts and restock management implemented
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - critic_agent verifies application stability and UI alignment

### Task_14_FashionSizeSelectionAndTracking: Implement Fashion-specific Size Selection (S, M, L, XL, XXL, Free Size) domain models, seller size checkboxes in catalog upload, size chips on Product Details with red background/strikethrough for disabled/out-of-stock sizes, mandatory size selection validation, and end-to-end size tracking across Cart, Checkout, Order Summary, and Seller Orders.
- **Status:** COMPLETED
- **Updates:** Implemented Fashion size selection domain models (availableSizes, outOfStockSizes, selectedSize in CartItem), Seller size management checkboxes, ProductDetailsScreen size selector chips (S, M, L, XL, XXL, Free Size) with red background strikethrough disabled state for out-of-stock sizes, mandatory size selection validation before purchasing, and end-to-end size display across Cart, Checkout, Order Summary, and Seller Orders. 26 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Product model updated with available sizes and per-size stock/inventory
  - Seller size checkboxes enabled when Fashion category selected during product creation
  - Product Details displays size chips (S, M, L, XL, XXL, Free Size) with red strikethrough disabled state for out-of-stock sizes
  - Mandatory size selection validation enforced before Add to Cart or Buy Now for Fashion products
  - Selected size tracked and displayed across Cart, Checkout, Order Summary, and Seller Orders
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_15_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for Fashion Size Selection across buyer and seller flows, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified Fashion size selection (S, M, L, XL, XXL, Free Size), red background strikethrough disabled state for out-of-stock sizes, mandatory size selection validation before purchasing, seller size checkboxes & stock toggles in SellerAddProductScreen, and end-to-end size tracking across Cart, Checkout, Order Summary, and Seller Orders. 26 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_16_FootwearCategoryAndDynamicSellerSizes: Add Footwear category with Indian Shoe Sizes (UK 6, UK 7, UK 8, UK 9, UK 10, UK 11), update SellerAddProductScreen to enable Footwear size selection and stock management, update ProductDetailsScreen to ONLY display seller-selected sizes, and format out-of-stock sizes as disabled chips with red background, red text, and strikethrough.
- **Status:** COMPLETED
- **Updates:** Added Footwear category with Indian Shoe Sizes (UK 6 to UK 11), updated SellerAddProductScreen to configure Footwear sizes and stock status, updated ProductDetailsScreen to ONLY render seller-selected sizes, formatted out-of-stock sizes as disabled chips with red background and strikethrough text, and verified size tracking across Cart, Checkout, Order Summary, and Seller Orders. 28 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Footwear category added with standard Indian Shoe Sizes (UK 6, UK 7, UK 8, UK 9, UK 10, UK 11)
  - Seller add product screen updated to support Footwear category size and stock configuration
  - Product Details page dynamically filters and ONLY displays sizes selected by the seller
  - Out-of-stock seller-selected sizes formatted as disabled chips with red background, red text, and strikethrough
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_17_SellerImageSelectionOptions: Implement 3 product image selection options in SellerAddProductScreen: 1) Gallery image picker (GetContent launcher), 2) Camera photo capture (TakePicture contract with FileProvider Uri), 3) Image URL text input with preset sample image chips, and live image preview card.
- **Status:** COMPLETED
- **Updates:** Implemented 3 image selection options on SellerAddProductScreen: 1) Gallery picker launcher (GetContent), 2) Camera photo capture (TakePicture contract with FileProvider), 3) Image URL text field with preset sample image chips, plus dynamic live image preview card with Coil and image source badge. 29 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Gallery image picker launcher integrated into SellerAddProductScreen
  - Camera photo capture launcher with FileProvider Uri support implemented
  - Image URL text field and preset sample image buttons integrated
  - Live image preview card displaying chosenUri or imageUrl using Coil
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_18_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for Seller product image options (Gallery, Camera, URL/Presets, dynamic preview), report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified Seller product image options (Gallery picker, Camera photo capture, URL preset chips, Coil preview card). All unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_19_BrandedSplashScreenAndUIPolish: Implement branded Animated Splash Screen with logo, 'SHOPPPCHOP' headline, 'Your One Shop Stop' tagline, loading animation, and splash state logic. Perform comprehensive UI polish across Customer and Seller apps fixing spacing, padding, icon margins, logo-text separation, card elevations, and text wrapping.
- **Status:** COMPLETED
- **Updates:** Implemented branded Animated SplashScreen featuring app logo, 'SHOPPPCHOP' headline, 'Your One Shop Stop' motto, smooth scale/fade animation, loading indicator, and 2s auto-transition. Performed full UI refinement pass across SearchBarComponent, ProductCard, ProductDetailsScreen, LoginScreen, SellerAuthScreen, SellerDashboardScreen, and SellerOrdersScreen fixing logo-text spacing, paddings, card elevations, and text wrapping. 29 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Branded Animated Splash Screen implemented with logo, SHOPPPCHOP headline, Your One Shop Stop tagline, and loading animation
  - Splash state logic handled on app launch/refresh
  - Comprehensive visual polish applied across Customer and Seller screens for padding, spacing, card elevations, and text wrapping
  - TopAppBar and SearchBarComponent polished with proper logo padding and aligned action icons
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_20_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for Splash Screen and UI Polish across Customer and Seller apps, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified unit tests pass 29/29 cleanly, assembleDebug build succeeded with 0 errors, and branded Splash Screen + full UI polish pass confirmed across Customer and Seller apps.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_21_RazorpayPaymentGatewayIntegration: Add Razorpay Android SDK dependency in build.gradle.kts, create RazorpayPaymentHandler utility to launch Razorpay Checkout modal using Key ID 'rzp_test_U5x7476WEzoq3i', implement PaymentResultListener in MainActivity to receive payment success and error callbacks, and trigger automated order creation & stock reduction upon payment success from CheckoutAddressScreen.
- **Status:** COMPLETED
- **Updates:** Added Razorpay Android SDK (com.razorpay:checkout:1.6.41), implemented RazorpayPaymentHandler using Key ID 'rzp_test_U5x7476WEzoq3i', implemented PaymentResultListener callbacks (onPaymentSuccess and onPaymentError) in MainActivity, connected Razorpay UPI/Card/NetBanking options to CheckoutAddressScreen, and verified automated order placement & stock reduction on payment success. 29 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Razorpay SDK dependency (com.razorpay:checkout) added to build.gradle.kts
  - Razorpay Key ID 'rzp_test_U5x7476WEzoq3i' integrated for test mode checkout
  - PaymentResultListener implemented in MainActivity for onPaymentSuccess and onPaymentError callbacks
  - Razorpay Checkout sheet launched from CheckoutAddressScreen when payment is initiated
  - Order creation and automated stock reduction executed upon payment success callback
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_22_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for Razorpay Payment Gateway integration, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified Razorpay Payment Gateway integration on device using Key ID 'rzp_test_U5x7476WEzoq3i'. Verified payment selection option in CheckoutAddressScreen, Razorpay Checkout modal launch (UPI, Cards, NetBanking, Wallets), MainActivity PaymentResultListener callbacks (onPaymentSuccess and onPaymentError), order creation, automated stock reduction, OrderSuccessScreen with tracking stepper, and Seller App fulfillment. 29 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_23_LocalDiskCatalogPersistence: Implement local disk persistence (using Jetpack DataStore / JSON local file storage with Kotlinx Serialization) in ProductRepository and SellerRepository for seller-added listings, catalog updates, size configurations, and stock changes so that seller products and inventory data persist permanently across app restarts and refreshes.
- **Status:** COMPLETED
- **Updates:** Implemented CatalogPersistenceManager using SharedPreferences and Moshi JSON serialization, updated ProductRepositoryImpl and SellerRepositoryImpl with initializePersistence(context) to load saved seller products from disk on startup, automatically saved published seller products and stock changes to disk, initialized RepositoryProvider in MainActivity and SellerActivity. 36 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Local disk catalog storage implemented for seller-added products and inventory updates
  - Seller products and stock changes persist across app restarts and refreshes in both Customer and Seller views
  - ProductRepository and SellerRepository initialized from local persistent store on app startup
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_24_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for Local Disk Catalog Persistence across Customer and Seller apps, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified Local Disk Catalog Persistence across app refreshes and cold restarts. Seller product listings, size configurations, stock updates, and checkout inventory deductions are automatically written to disk via CatalogPersistenceManager and reloaded upon app startup in both Customer and Seller apps. 36 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_25_RemoveRazorpayAndRestoreStandardCheckout: Completely remove all Razorpay SDK dependencies, payment handlers, Razorpay key references, payment activity callbacks, and Razorpay tests from SHOPPPCHOP, restoring clean standard checkout options.
- **Status:** COMPLETED
- **Updates:** Completely removed all Razorpay SDK dependencies, RazorpayPaymentHandler utility, Razorpay Key IDs, PaymentResultWithDataListener callbacks, and Razorpay unit tests from the application, restoring clean standard checkout options (Online Payment and Cash on Delivery). 32 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Razorpay SDK dependency removed from build.gradle.kts
  - Razorpay payment handler and key references removed from codebase
  - PaymentResultListener and Razorpay callbacks removed from MainActivity
  - Standard checkout (Online Payment and Cash on Delivery) updated cleanly without external gateway dependencies
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_26_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements after Razorpay removal, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified complete removal of Razorpay SDK dependencies, RazorpayPaymentHandler utility, Razorpay Key references, and Razorpay test files. Verified clean standard checkout flow (Online Payment / Cash on Delivery) with immediate order placement, stock reduction, OrderSuccessScreen with tracking stepper, and Seller App order fulfillment. 32 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment

### Task_27_RazorpaySellerHubStockAndImageFixes: Re-integrate Razorpay Payment SDK with Key ID 'rzp_test_U5zFftcq8FaWKX', fix Dark Mode text contrast in Seller Hub screens (SellerOrdersScreen, SellerDashboardScreen, SellerInventoryScreen), refine spacing/padding for Wishlist, Coupons, and Addresses on Home and Profile screens, fix custom seller photo rendering for buyers in Coil AsyncImage, and enforce stock limits (block quantities exceeding seller stock & auto display OUT OF STOCK badge when stock hits 0).
- **Status:** COMPLETED
- **Updates:** Successfully re-integrated Razorpay Payment SDK with Key ID rzp_test_U5zFftcq8FaWKX, updated Seller Hub typography colors with MaterialTheme mapping fixing Dark Mode contrast (SellerOrdersScreen, SellerDashboardScreen, SellerInventoryScreen, SellerAddProductScreen), refined spacing for Wishlist/Coupons/Addresses on HomeScreen to a proper spaced LazyRow, fixed Coil AsyncImage loading for custom seller URIs/URLs across Customer screens, and enforced stock limits capping cart quantities to seller stock with snackbar warnings. Auto OUT OF STOCK badge triggers correctly across Seller and Buyer pages when stock drops to 0. 33 unit tests passed, assembleDebug succeeded.
- **Acceptance Criteria:**
  - Razorpay SDK re-integrated with Key ID 'rzp_test_U5zFftcq8FaWKX'
  - Dark Mode text contrast fixed in Seller Hub screens (SellerOrdersScreen, SellerDashboardScreen, SellerInventoryScreen)
  - Custom seller photo rendering fixed with Coil AsyncImage for buyers
  - Spacing and padding refined for Wishlist, Coupons, and Addresses on Home and Profile screens
  - Stock limits enforced (cart capped to seller stock, OUT OF STOCK badge displayed when stock is 0)
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_28_SellerHubTypographyContrastFix: Fix Seller Hub font visibility and contrast by updating SellerDashboardScreen, SellerInventoryScreen, SellerOrdersScreen, and SellerAddProductScreen to use dynamic high-contrast MaterialTheme colors (onSurface, onPrimaryContainer) for all text elements, metrics, badges, and input labels.
- **Status:** COMPLETED
- **Updates:** Fixed Seller Hub font visibility and contrast by updating SellerDashboardScreen, SellerInventoryScreen, SellerOrdersScreen, and SellerAddProductScreen to use dynamic high-contrast Material 3 colors (onSurface, onSurfaceVariant, onPrimaryContainer, etc.) for all text elements, metrics, badges, and input labels ensuring optimal visibility in both Light and Dark modes. Unit tests and assembleDebug build passed successfully.
- **Acceptance Criteria:**
  - SellerDashboardScreen metrics and text use high-contrast Material 3 colors
  - SellerInventoryScreen and SellerOrdersScreen display items, badges, and order details legibly in both themes
  - SellerAddProductScreen input labels and placeholder text are fully visible in Dark and Light mode
  - Dynamic theme switching updates colors correctly across seller screens
  - build pass

### Task_29_RunAndVerify: Run and verify application stability (no crashes), confirm alignment with user requirements for Seller Hub Typography Contrast Fix in Light and Dark modes, report critical UI issues, and ensure build/tests pass.
- **Status:** COMPLETED
- **Updates:** Verified Seller Hub Typography Contrast Fix in both Light and Dark modes across SellerDashboardScreen, SellerInventoryScreen, SellerOrdersScreen, and SellerAddProductScreen. All text elements, metrics, badges, and input labels use dynamic high-contrast Material 3 color tokens. 33 unit tests passed, assembleDebug succeeded with 0 errors.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability and UI alignment
- **Duration:** N/A

