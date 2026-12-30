# Cyber-Commute — Project 1 (TM2213)

**Course:** TM2213 Mobile Programming / Mobile Application Programming  
**Student:** Muhammad Irfan Naufal (`A211432`)  
**Instructor:** Dr. Norizal  
**Package:** `com.example.a211432_irfannaufal_drnorizal_project1`

## Project Overview & SDG Theme
**SDG 11: Sustainable Cities and Communities**

Short-distance commuters often rely on private petrol cars for last-mile travel to transit stations, worsening urban congestion and emissions. **Cyber-Commute** encourages greener commuting by letting users plan micro-mobility trips (such as e-scooters and bikes), calculate estimated CO₂ savings compared to a petrol car, and track confirmed eco-tickets.

## Features
- **5-Screen Navigation Flow (`NavHost`):**
  1. **Home (`home`)** — Map hub displaying matric number (`A211432`), total CO₂ saved, expandable eco-metrics panel, and quick trip entry.
  2. **Booking (`book`)** — Set destination, trip distance (km), and micro-mobility mode to calculate CO₂ offset.
  3. **Confirmation (`confirm`)** — Review estimated CO₂ savings and confirm the trip to add it as a ticket.
  4. **Tickets History (`tickets`)** — View all confirmed eco-tickets in real time.
  5. **Trip Detail (`detail/{tripId}`)** — Inspect trip breakdown and cancel/delete a ticket, dynamically updating metrics across screens.
- **Shared In-Memory State:** `CommuteViewModel` uses `StateFlow` (`uiState`) as a single source of truth holding `activeTrip` and `loggedTrips` strictly in memory (no local database or cloud storage).
- **Custom Dark Eco-Tech UI:** Built with Jetpack Compose Material 3 and the Theme 3 color palette (`NeonCyan`, `VividLime`, `CoralOrange`, `DeepCharcoal`, `ObsidianDark`) with vector map drawable (`map.xml`).

## Screenshots
> Add labelled screenshots of your 5 screens here (e.g., `./screenshots/home.png`).

| Home | Booking | Confirmation | Tickets | Trip Detail |
| :---: | :---: | :---: | :---: | :---: |
| <img width="402" height="883" alt="image" src="https://github.com/user-attachments/assets/b7790b65-eb11-44c5-b88f-a5ef3effc6cc" /> | <img width="397" height="885" alt="image" src="https://github.com/user-attachments/assets/81c9fe52-3c66-4d12-ba7b-4d816e9be737" /> | <img width="398" height="890" alt="image" src="https://github.com/user-attachments/assets/457d399b-54b3-4783-837e-d846b377efc0" /> | <img width="395" height="873" alt="image" src="https://github.com/user-attachments/assets/84b884fa-d135-417a-8c54-3cfd96b159d9" /> | <img width="398" height="885" alt="image" src="https://github.com/user-attachments/assets/8798e646-5b94-41a2-a0e8-981b5e1b636f" /> |

## Tech Stack
- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Material Icons Extended
- **Navigation:** Navigation Compose (`androidx.navigation:navigation-compose:2.8.5`)
- **State Management:** Lifecycle ViewModel Compose (`androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7`) & `StateFlow`

## Setup Instructions
1. Clone this repository:
   ```bash
   git clone [https://github.com/YOUR-USERNAME/A211432_IrfanNaufal_DrNorizal_Project1.git](https://github.com/YOUR-USERNAME/A211432_IrfanNaufal_DrNorizal_Project1.git)
   ```
2. Open the folder in **Android Studio**.
3. Wait for Gradle to finish syncing (`Sync Now` if prompted).
4. Select an Android Emulator or connected physical device and click **Run**.

## Links
- **Project 1 VSR Video (YouTube Unlisted):** `[PASTE YOUTUBE UNLISTED LINK]`
- **Student e-Portfolio (GitHub Pages):** `[PASTE GITHUB PAGES URL]`

## AI Assistance Acknowledgement
AI tools were used as a thought partner to help structure the 5-screen `NavHost` routes, `StateFlow` state management, and starter layout, while integration, customization, and testing were performed and verified in Android Studio.
