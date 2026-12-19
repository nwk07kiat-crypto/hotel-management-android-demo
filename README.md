# Hotel Reservation & Staff Management App

An Android application built with **Kotlin** and **Jetpack Compose** for managing multi-branch hotel bookings, real-time room availability, staff workflows, and guest reviews. Uses **Room (SQLite)** for local persistence synchronized with **Supabase** as the cloud backend.

> **Academic Project** — Developed collaboratively as part of Mobile Application Development coursework at TAR UMT. My primary focus was leading the **Room Status & Reservation Workflow** module.

## Key Features
- **Multi-Branch Support:** Manage bookings and room inventory across hotel branches (Subang, Puchong Jaya, KL Sentral).
- **Scrollable Room Availability Matrix:** Visual overview of fixed-room occupancy and status across dates.
- **Reservation Validation:** Prevents overlapping bookings, enforces guest capacity limits (1–6 guests), and triggers automatic extra-bed notices for groups of 5–6.
- **Billing & Cancellation Handling:** Generates booking invoices and handles invoice cleanup upon reservation cancellation.
- **Guest Ratings & Reviews:** Supports optional guest feedback synced with the backend.
- **Staff Access Control:** Dedicated staff workflows with direct logout handling.
- **Local + Cloud Sync:** Room (SQLite) local caching paired with Supabase REST synchronization.

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Local Database:** Room (SQLite)
- **Backend / Sync:** Supabase
- **IDE & Build:** Android Studio, Gradle (Kotlin DSL)

## Setup & Configuration
1. Clone this repository:
   ```bash
   git clone [https://github.com/nwk07kiat-crypto/hotel-management-android.git](https://github.com/nwk07kiat-crypto/hotel-management-android.git)
