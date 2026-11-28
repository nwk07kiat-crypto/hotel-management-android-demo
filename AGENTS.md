# Sunny Hotel (Sun Inns Hotel) — Android Project Guide

## 1. Project Overview & Tech Stack
- **App Type:** Native Android Mobile Application (brand: "Sunny Hotel" for Sun Inns Hotel branch operations).
- **Languages:** Kotlin (primary: UI, ViewModels, coroutines, Room, Supabase) + Java (supporting utilities/logic).
- **SDK:** Min SDK API 26 (Android 8.0), Target SDK API 33 (Android 13).
- **Architecture:** Three-Tier Architecture using Android MVVM (Presentation: Jetpack Compose (Material 3); Domain: ViewModels + Repositories; Data: Room + Supabase).
- **Hybrid Database:** Local offline-first SQLite via Android Jetpack Room + External cloud sync via Supabase (PostgreSQL). Never hardcode Supabase API keys in source files; keep them in `local.properties` / `BuildConfig`.
- **Performance Target:** Local queries and UI lookups must complete within <= 2 seconds.

## 2. UI Design System
- **Primary Color:** Royal Blue (`#2563EB`) on clean white cards with light grey borders.
- **Status Pills:** `Available` (Green), `Occupied` (Red), `Dirty` (Amber), `Maintenance` (Grey).
- **Navigation:** Role login (`Front-Desk`, `Housekeeping`, `Guest`), persistent bottom nav (`Home`, `Rooms`, `Stays`, `Tasks`, `More`), and standardized inline validation errors, confirmation dialogs, and status toasts.

## 3. Normalized 10-Table 3NF Database Schema
Implement these exact 10 tables in Room (`@Entity`) and Supabase (PostgreSQL) with FK integrity:
1. `ROOM_CATEGORY` (`CategoryID` PK, `CategoryName`, `BaseRate`, `MaxOccupancy`, `WindowType`)
2. `ROOM` (`RoomID` PK, `RoomNumber` UNIQUE, `FloorNumber` [1-4], `RoomStatus`, `CategoryID` FK)
3. `GUEST` (`GuestID` PK, `FullName`, `IcPassportNo` UNIQUE, `PhoneNo`, `Email`, `VipPreference`)
4. `RESERVATION` (`ReservationID` PK, `BookingDate`, `CheckInDate`, `CheckOutDate`, `NumGuests`, `BookingStatus`, `GuestID` FK, `RoomID` FK)
5. `ADDON` (`AddOnCode` PK, `AddOnName`, `UnitPrice`)
6. `RESERVATION_ADDON` (`ReservationID` PK/FK, `AddOnCode` PK/FK, `Quantity`) — Associative entity resolving M:N between `RESERVATION` and `ADDON`
7. `STAY_CHECKIN` (`StayID` PK, `ActualCheckInTime`, `ActualCheckOutTime`, `KeyCardNo`, `StayStatus`, `ReservationID` FK, `RoomID` FK)
8. `GUEST_REVIEW` (`ReviewID` PK, `StarRating` [1-5], `ReviewComment`, `IssueCategory`, `IsFlagged`, `ResolutionStatus`, `StayID` FK)
9. `INVOICE_PAYMENT` (`InvoiceID` PK, `RoomTotalAmount`, `AddOnAmount`, `LateCheckOutFee`, `GrandTotal`, `PaymentMethod`, `PaymentStatus`, `PaymentDate`, `StayID` FK)
10. `HOUSEKEEPING_AND_MAINTENANCE` (`TaskID` PK, `TaskType`, `PriorityLevel`, `AssignedStaffName`, `ScheduledDate`, `TaskStatus`, `Remarks`, `RoomID` FK, `ReviewID` FK nullable)

## 4. Modules, Unique Features & Core Business Rules
All 6 modules require full CRUD + complete input validation (error + success messages):
- **Module 1 (Room Management + Unique Feature: Live Floor & Room Availability Matrix):** Filter by Floor/Tier/Status; tapping an `Available` tile opens booking bottom sheet. Block duplicate `RoomNumber`; block delete if occupied or booked.
- **Module 2 (Guest Directory):** Block duplicate `IcPassportNo`, validate email/phone format; block delete if guest has active bookings.
- **Module 3 (Reservation & Add-Ons):** Prevent overlapping dates on the same room; enforce `CheckOutDate > CheckInDate` and `NumGuests <= MaxOccupancy`; block delete if checked in.
- **Module 4 (Check-In/Out & Reviews + Unique Feature: Automated Check-Out Watch):** Amber warning at `>= 11:30 AM`, Red overdue alert at `> 12:00 PM`; check-out sets room status to `Dirty`; block delete if billed or reviewed. Post-stay review sets `IsFlagged = true` if `StarRating <= 2` or `IssueCategory != "None"`.
- **Module 5 (Housekeeping & Maintenance + Unique Feature: Problem Resolution Tracker):** Surfaces flagged reviews for staff assignment and resolution; completing a task transitions room from `Dirty` to `Available`; block delete if task is active or linked to a flagged review.
- **Module 6 (Billing & Payment):** Auto-compute `GrandTotal = RoomTotalAmount + AddOnAmount + LateCheckOutFee` (late fee applies past `12:00 PM`); support `Cash`, `Card`, `QR e-Wallet`; block delete/void if `PaymentStatus == "Paid"`.