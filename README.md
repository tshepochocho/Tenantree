 # Tenantree Mobile Preview

Tenantree is a dual‑experience Android prototype that lets future residents explore available properties while giving current tenants tools to manage daily life in a building. The app is paired with the TenantTree ASP.NET Core backend and ships with rich demo data so that every screen feels alive during marketing walk‑throughs.

## What You Can Do

- **Browse as a prospect:** Swipe through the property gallery, view maps, chat with the virtual assistant, and submit rental applications with supporting documents.
- **Live like a tenant:** Track your dashboard cards (next rent, open maintenance tickets, building notices), review leases, capture payments, raise maintenance requests, talk to the in‑app assistant, and review notifications.
- **Stay informed everywhere:** The top app bar includes shortcuts to Notifications and Settings from both the Prospect and Tenant experiences. Shared screens – biometric setup, language selection, preferences, and communications – are available regardless of role.
- **Quick actions with FABs:** A prominent floating action button on the Prospect Applications screen starts a new application flow, while tenants can log a maintenance request from any maintenance list view without hunting through menus.

## Guided Tour (Non‑Technical)

| Role | Quick Start |
| ---- | ----------- |
| **New prospect** | Open the app ➜ choose a language ➜ browse featured properties via the bottom navigation (Browse / Map / Chat / Applications / Profile). Tap the green `+` button on “My Applications” to jump back to the gallery and start a fresh submission. |
| **Existing tenant** | Sign in with the seeded tenant account (see demo credentials below). The bottom bar exposes Home, Leases, Payments, Maintenance, and Profile. The top right bell surfaces tenant notifications, and the cog opens personal settings. |
| **Settings & preferences** | From any host screen tap the top right cog to manage profile, biometrics, and theme options. Notifications keeps a newsletter-style feed of building communications. |
| **Floating actions** | On “My Applications” tap the mint `+` button to begin a new prospect application. On “Maintenance” tap the mint wrench FAB to lodge a repair without leaving the list. |

### Demo Accounts

The backend seeder provisions friendly demo users:

- Prospect: `prospect.demo@tenantree.com` / `Prospect.1!`
- Tenant: `tenant.demo@tenantree.com` / `Tenant.1!`
- Property manager, admin, and caretaker accounts are also available when presenting the desktop admin portal.

## Navigation Cheatsheet

- **Bottom navigation** keeps you anchored in your role (prospect or tenant).
- **Top navigation bar** now appears on every host screen with live titles and quick actions:
  - bell → notifications (prospect newsfeed or tenant announcements)
  - cog → settings
- **Floating action buttons** surface context actions:
  - `My Applications` → Start new application
  - `Maintenance` → Log a maintenance request

## Working With Data

- **Local sample data:** The .NET Core seeder populates properties, units, leases, invoices, maintenance tickets, communications, and chat escalations so the mobile app feels lived-in straight out of the box.
- **RESTful API:** The Android client talks to `http://10.0.2.2:5142/` by default. Key endpoints include:
  - `/api/prospect/listings`, `/api/prospect/applications`, `/api/prospect/application` for the prospect journey
  - `/api/tenant/dashboard`, `/api/tenant/leases`, `/api/tenant/maintenance`, `/api/tenant/payments`, `/api/tenant/assistant` for tenant operations
  - `/api/auth/login`, `/api/auth/register`, `/api/auth/me` for authentication
  These endpoints are already wired into the repositories used throughout the app.
  - **Mapbox API:** The Defualt public token enables the application to call and display a geographical view for the users in the map section.

## Testing

- **Unit tests:** `RoleNavigatorTest` validates that role claims land users on the correct experience (admin, tenant, or prospect). Run with `./gradlew testDebugUnitTest`.
- **Instrumentation tests:** `PrefsInstrumentedTest` verifies the remember‑me and biometric flags persist inside encrypted shared preferences. Run with `./gradlew connectedDebugAndroidTest` when an emulator or device is attached.

## User Manual

1. **Install & launch.** Install the APK generated from `./gradlew assembleDebug`. First launch presents the splash and language picker.
2. **Choose your path.**
   - Tap **Browse** to explore properties. Use the chips to filter by bedrooms or search by city.
   - Switch to **Map** for a geographic view, **Chat** to ask the assistant questions, **Applications** to track submissions, or **Profile** for onboarding tips.
3. **Submit an application.** In “My Applications”, tap the floating `+` button. You will be guided back to the gallery to pick a unit and complete the form.
4. **Tenant dashboard.** Sign in as a tenant to view rent status, open maintenance tickets, and recent building activity.
5. **Pay and maintain.** Use the Payments tab for summaries/history, and the Maintenance tab (plus the FAB) to log new requests or check progress.
6. **Assistant & notifications.** Access the AI assistant from the bottom bar (tenant) or dedicated assistant tab (prospect). Use the bell icon for notices and the cog for settings any time.

## Running Locally

```bash
# Android client
./gradlew assembleDebug

# Unit tests
./gradlew testDebugUnitTest

# Instrumented tests (device/emulator required)
./gradlew connectedDebugAndroidTest
```

Point the app to the backend by updating `app/src/main/res/values/mapbox.xml` or the runtime settings screen. The default configuration already targets `10.0.2.2:5142`, which proxies to the seeded ASP.NET Core project when both are running on the same machine.

Thank you for taking the time to view the app.

## AI Tools

-ChatGPT/Codex (Included in reference list)

## References

Google LLC 2025, Use Google Sign-In for Android, viewed 7 October 2025, https://developers.google.com/identity/sign-in/android.

Mapbox 2025, Static Images API, viewed 7 October 2025, https://docs.mapbox.com/api/maps/static-images.

Microsoft 2025a, Build a web API with ASP.NET Core, Microsoft Learn, viewed 7 October 2025, https://learn.microsoft.com/aspnet/core/web-api.

Microsoft 2025b, Seed data in EF Core, Microsoft Learn, viewed 7 October 2025, https://learn.microsoft.com/ef/core/modeling/data-seeding.

Microsoft 2025c, Register an application with Microsoft Entra ID, Microsoft Learn, viewed 7 October 2025, https://learn.microsoft.com/entra/identity-platform/quickstart-register-app.

OpenAI 2025, ‘Tenantree architecture and implementation assistance’, ChatGPT conversation with M. Manga, 7 October.

Android Developers 2025, Jetpack Navigation: Build navigation between destinations, Google, viewed 7 October 2025, https://developer.android.com/guide/navigation.

JetBrains 2025, Testing Kotlin code: JUnit and instrumented tests, JetBrains Academy, viewed 7 October 2025, https://kotlinlang.org/docs/testing.html.

