# Minimal Launcher 2

A performance-oriented launcher for the Minimal MP01, optimized for E-ink displays and physical QWERTY keyboards.

## Architecture & Design (Architectural Blueprint)

This section outlines the technical architecture to ensure parallel development, loose coupling, and consistency across the team.

### 1. Overall Architecture
We follow **Clean Architecture** principles combined with **MVVM (Model-View-ViewModel)**.

- **Presentation Layer:** Jetpack Compose, ViewModels.
- **Domain Layer:** Use Cases (business logic).
- **Data Layer:** Repositories (Package Manager, DataStore).

### 2. Core Features

- **E-ink Optimized UI**: High-contrast, monochromatic, and text-only interface.
- **Zero-Latency Navigation**: Static layouts with no animations.
- **Paginated App Discovery**: Paginated lists to minimize screen ghosting.
- **Customizable Alignment**: Global Left/Right text alignment support.
- **Shortcut Management**: Home screen shortcuts for quick access.
- **Gesture-Centric Control**: Vertical swipes for notifications and app list.
- **Custom Font Selection**: Support for custom typefaces.
- **Hardware Key Remapping**: Remap back and recent apps keys.

### 3. Core Components & Responsibilities

#### A. Data Layer

**Core Models**
- **`AppModel`**: Application data (package, label, shortcut status).
- **`SettingsModel`**: User preferences (keys, fonts, alignment).

**`AppRepository`**
Single source of truth for apps and shortcuts. Handles launching and management.

**`SettingsRepository`**
Single source of truth for user preferences (remapping, fonts, alignment).

**`NotificationService`**
Abstracts system notification actions.

#### B. UI Components
- **`TextOnlyItem`**: High-performance, text-based list item. Supports dynamic alignment.
- **`PaginationPips`**: Vertical indicator for paginated lists.

#### C. Feature Screens & ViewModels

- **`HomeViewModel`**: Manages main screen state, clock, and shortcuts.
- **`AppListViewModel`**: Handles paginated app discovery and layouts.
- **`SettingsViewModel`**: Connects UI with `SettingsRepository`.

### 4. Navigation & Gestures
Navigation is handled by a central `NavHost` in `MainActivity`.

**Routes:**
- `home`: The default landing screen.
- `app_list`: Full list of installed apps.
- `settings`: System and launcher configuration.

**Gesture Mapping:**
- **Home Screen:**
    - Swipe Down -> Notifications
    - Swipe Up -> App list
- **App List Screen:**
    - Swipe Down -> Previous page / Home
    - Swipe Up -> Next page

### 5. Key Implementation Guidelines
1. **Dynamic Alignment:** All text must support user-selectable left/right alignment.
2. **Paginated Navigation:** Use paginated lists (~10 items/page) to minimize E-ink ghosting.
3. **Monochromatic Text UI:** Strictly text-based. No icons or complex graphics.
4. **Custom Dialog Styling:** High-contrast, rectangular dialogs (black borders, white backgrounds).
5. **Raw Key Events:** Intercept hardware key events for consistent cross-device behavior.

### 6. Loose Coupling Strategy
- **Dependency Injection**: Use Hilt/Koin to inject interfaces, not implementations.
- **Interface-First**: Define Repository and Use Case interfaces before implementation. This allows UI developers to use `FakeRepository` while the Data layer is being built.
- **Event Bus / Navigation Hub**: Use a dedicated `Navigator` to handle screen transitions without screens knowing about each other.

### 7. Best Practices & Standards
- **E-Ink First**: 
    - No animations (0ms transitions).
    - Black (#000000) and White (#FFFFFF) only.
    - **Layout**: 2:3 aspect ratio.
    - **Alignment**: Support user-selectable Left/Right alignment (Default: Right).
- **Performance**: 
    - Minimize recompositions.
    - Use `Immutable` annotations on data classes.
- **Gestures**: 
    - Centralize detection in `GestureModifier`.

### 8. Styling Guidelines
To provide a cohesive and premium feel on e-ink, we follow these specific styling rules:

- **Typography**: 
    - **Primary Font**: Serif-based font.
    - **Time (Home)**: 64sp.
    - **Date/Day (Home)**: 16sp (single row).
    - **List Items**: 18sp.
- **Spacing**:
    - **Global Gutter**: 24dp horizontal padding.
    - **Row Height**: Fixed 48dp for all list items.
- **Visual Flair**:
    - Strictly monochromatic.
    - **Stylistic Divider (Home)**: 1dp thick, 50% opacity, 8dp vertical spacing.
    - No pseudo-dividers (hyphens/dashes) at line ends.

---

## Development Guidelines (General)

The following principles must be followed to ensure a consistent and optimized experience on the Minimal MP01.

### 1. E-Ink Optimization
- **No Animations:** Transitions must be instantaneous.
- **High Contrast:** Black-and-white only. No grays or gradients.
- **Minimize Refreshes:** Prefer partial updates to mitigate ghosting.
- **Static Layouts:** Prefer pagination over smooth scrolling.

### 2. UI/UX Principles
- **Minimalism:** Show only necessary information.
- **Clarity:** Bold typography, legible on E-ink.
- **Responsiveness:** Instant feedback for keyboard input.

### 3. Technical Standards
- **Compose-First:** Use Jetpack Compose for all UI.
- **Architecture:** Use modern Android components (ViewModel, StateFlow).
- **Efficiency:** Optimize for low power consumption.

---

## Getting Started
The current implementation is a functional launcher for E-ink devices. To test on a device:
1. Build the APK using `./gradlew assembleDebug`.
2. Install it on the target device.
3. Select "Minimal Launcher 2" as the default home app.
