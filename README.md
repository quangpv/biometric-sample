# BiometricSample Android Application

A comprehensive Android application demonstrating biometric authentication integration with secure token management, payment processing, and modern Android development practices.

## 📱 Overview

This application showcases:
- **Biometric Authentication** (Fingerprint/Face ID)
- **Secure Token Management** with Android Keystore
- **Payment Processing** with digital signatures
- **MVVM Architecture** with Koin Dependency Injection
- **Modern Android Development** practices

## 🏗️ Code Structure

```
app/src/main/java/com/example/biometricsample/
├── MainApplication.kt                 # Application class with Koin setup
├── data/                             # Data layer
│   ├── api/                          # API services
│   │   ├── ApiService.kt            # API interface
│   │   └── SimulationApiService.kt  # Mock API implementation
│   ├── local/                        # Local data storage
│   │   └── SecureCache.kt           # Secure data cache
│   ├── model/                        # Data models
│   │   ├── LoginRequest.kt          # Login request model
│   │   ├── PaymentRequest.kt        # Payment request model
│   │   ├── RefreshTokenRequest.kt   # Token refresh model
│   │   ├── SecureKeys.kt            # Security key constants
│   │   └── TokenDTO.kt              # Token data transfer object
│   └── repository/                   # Repository pattern
│       ├── LoginRepository.kt       # Login data operations
│       ├── PaymentRepository.kt     # Payment data operations
│       ├── SettingsRepository.kt    # Settings data operations
│       └── TokenRepository.kt       # Token data operations
├── screen/                           # UI layer
│   ├── home/                         # Home screen
│   │   ├── HomeActivity.kt          # Home activity
│   │   └── HomeViewModel.kt         # Home view model
│   └── login/                        # Login screen
│       ├── LoginActivity.kt         # Login activity
│       └── LoginViewModel.kt        # Login view model
└── shared/                           # Shared utilities
    ├── ActivityRetriever.kt         # Activity reference management
    ├── AppCrypto.kt                 # Cryptographic operations
    ├── BaseActivity.kt              # Base activity class
    ├── BaseViewModel.kt             # Base view model class
    ├── BiometricAuthenticator.kt    # Biometric authentication
    ├── DialogNavigator.kt           # Dialog navigation
    ├── ScreenNavigator.kt           # Screen navigation
    └── SingleLiveEvent.kt           # Single live event utility
```

### Architecture Components

- **MVVM Pattern**: Separation of concerns with ViewModels managing business logic
- **Repository Pattern**: Data access abstraction layer
- **Dependency Injection**: Koin for managing dependencies
- **Secure Storage**: Android Keystore for sensitive data
- **Biometric Integration**: AndroidX Biometric library

## 🔄 Business Logic Flow

### Login Flow

The login flow supports two authentication methods: traditional username/password login and biometric authentication. The business logic ensures secure token management and proper fallback mechanisms.

#### Business Logic Description:

**Account Login Process:**
1. **Input Validation**: User enters username and password
2. **API Authentication**: Credentials are sent to the authentication service
3. **Token Management**: Upon successful authentication, both access and refresh tokens are received
4. **Secure Storage**: Access token is stored in secure preferences, refresh token is stored in plain text initially
5. **Key Cleanup**: Any existing biometric keys are deleted to ensure fresh setup
6. **Navigation**: User is redirected to the home screen

**Biometric Login Process:**
1. **Feature Check**: Verifies if biometric authentication is enabled in settings
2. **Key Validation**: Checks if biometric keys exist and haven't been changed
3. **Enrollment Check**: Ensures biometric hardware is still enrolled
4. **Security Validation**: If keys changed or biometric not enrolled, forces re-authentication
5. **Biometric Challenge**: Prompts user for fingerprint/face authentication
6. **Token Decryption**: Uses biometric-authenticated cipher to decrypt stored refresh token
7. **Token Renewal**: Uses decrypted refresh token to obtain new access token
8. **Session Update**: Saves new access token and navigates to home

**Security Considerations:**
- Biometric keys are hardware-backed and cannot be extracted
- Refresh tokens are encrypted using biometric-authenticated ciphers
- Automatic key invalidation on biometric changes prevents unauthorized access
- Fallback to account login when biometric authentication fails

### Home Flow

The home flow manages the main application functionality including biometric settings, secure payments, and session management. The business logic ensures proper security validation and user experience.

#### Business Logic Description:

**Application Startup:**
1. **Security Validation**: Checks if biometric keys are still valid and hardware is enrolled
2. **Key Status Check**: Validates that biometric keys haven't been changed since last use
3. **Automatic Cleanup**: If keys are invalid or biometric hardware changed, clears all tokens
4. **Re-authentication Prompt**: Forces user to re-login if security validation fails

**Biometric Settings Management:**
1. **Enable Fingerprint Process:**
   - **Hardware Check**: Verifies biometric hardware is available and enrolled
   - **Biometric Challenge**: Prompts user for fingerprint authentication to enable feature
   - **Token Encryption**: Encrypts refresh token using biometric-authenticated cipher
   - **Secure Storage**: Stores encrypted token and initialization vector
   - **Cleanup**: Removes plain text refresh token for security

2. **Disable Fingerprint Process:**
   - **Biometric Challenge**: Requires fingerprint authentication to disable feature
   - **Token Decryption**: Decrypts stored refresh token using biometric cipher
   - **Restoration**: Restores plain text refresh token
   - **Cleanup**: Removes encrypted data and initialization vector

**Payment Processing:**
1. **Feature Validation**: Ensures biometric authentication is enabled before payment
2. **Biometric Challenge**: Prompts user for fingerprint authentication
3. **Digital Signature**: Creates ECDSA signature of payment payload using biometric key
4. **Payment Request**: Constructs payment request with public key and signature
5. **API Submission**: Sends signed payment request to payment service
6. **Confirmation**: Displays success message upon successful payment

**Session Management:**
1. **Logout Process**: Clears all keys, stored tokens and encrypted data
2. **Navigation**: Returns user to login screen
3. **Security**: Ensures no sensitive data remains in memory

**Error Handling:**
- Comprehensive error messages for different biometric states
- Graceful fallbacks when biometric hardware is unavailable
- User-friendly prompts for biometric enrollment
- Automatic cleanup on security violations

**Security Features:**
- All sensitive operations require biometric authentication
- Hardware-backed keys prevent key extraction
- Automatic token invalidation on security changes
- ECDSA signatures for payment verification
- Secure storage of encrypted tokens

## 🛠️ Build Script

A convenient build script is provided to compile and install the APK:

### Usage

```bash
# Make the script executable (first time only)
chmod +x build_apk.sh

# Build and install the APK
./build_apk.sh
```

### What the script does:

1. **Clean Build**: Removes previous build artifacts
2. **Compile APK**: Builds debug APK using Gradle
3. **Verify Build**: Checks if APK was created successfully
4. **Auto Install**: Installs APK to connected Android device (if available)
5. **Provide Info**: Shows APK location and size

### Manual Build Commands

If you prefer to build manually:

```bash
# Clean and build debug APK
./gradlew clean assembleDebug

# Install to connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 🔧 Technical Requirements

- **Android SDK**: API 24+ (Android 7.0)
- **Target SDK**: API 36
- **Kotlin**: 2.2.20
- **Gradle**: 8.12.3
- **Biometric Hardware**: Required for full functionality

## 📚 Key Features

### Security Features
- **Android Keystore Integration**: Secure key storage
- **Biometric Authentication**: Fingerprint/Face ID support
- **Token Encryption**: Refresh tokens encrypted with biometric keys
- **Digital Signatures**: ECDSA for payment verification

### User Experience
- **Seamless Authentication**: Quick biometric login
- **Payment Processing**: Secure payment with biometric confirmation
- **Settings Management**: Enable/disable biometric features
- **Error Handling**: Comprehensive error messages and fallbacks

### Development Features
- **MVVM Architecture**: Clean separation of concerns
- **Dependency Injection**: Koin for testable code
- **Repository Pattern**: Data access abstraction
- **Coroutines**: Asynchronous operations
- **LiveData**: Reactive UI updates

## 🚀 Getting Started

1. **Clone the repository**
2. **Open in Android Studio**
3. **Sync Gradle files**
4. **Run on device with biometric hardware**
5. **Test login and payment flows**

## 📱 Testing

The app includes simulation APIs for testing without backend services. Test scenarios:

1. **Account Login**: Use any username/password
2. **Biometric Setup**: Enable fingerprint in settings
3. **Biometric Login**: Use fingerprint after account login
4. **Payment Flow**: Test payment with biometric confirmation
5. **Settings**: Toggle biometric features

## 🔒 Security Considerations

- Biometric keys are hardware-backed and cannot be extracted
- Refresh tokens are encrypted and tied to biometric authentication
- Payment signatures use ECDSA for cryptographic security
- All sensitive operations require biometric confirmation
- Keys are automatically invalidated on biometric changes

---

*This application demonstrates best practices for biometric authentication in Android applications with secure token management and payment processing capabilities.*
