# Sunny Hotel (Sun Inns Hotel) — Android Project Guide

## 1. Project Overview & Tech Stack
- **App Type:** Native Android Mobile Application ("Sunny Hotel" for Sun Inns Hotel multi-branch operations across Subang, Puchong Jaya, and KL Sentral).
- **Languages:** Kotlin (primary: UI, ViewModels, coroutines, Room, Supabase) + Java (supporting utilities).
- **SDK:** Min SDK API 26 (Android 8.0), Target SDK API 33 (Android 13).
- **Architecture:** Three-Tier MVVM (Presentation: Jetpack Compose Material 3; Domain: ViewModels + Repositories; Data: Room SQLite + Supabase PostgreSQL).
- **Hybrid Database & Sync:** Local offline-first SQLite via Room + two-way sync via `SupabaseSyncManager`. Every create, update, and delete must await syncing to Supabase. Never hardcode Supabase API keys; keep them in `local.properties` / `BuildConfig`.
- **Room Migration Rule:** Whenever any `@Entity` column or index changes, ALWAYS increment `@Database(version = ...)` in `SunnyHotelDatabase.kt` and keep `.fallbackToDestructiveMigration(dropAllTables = true)`.
- **Authentication:**
    - **Staff (Local-Only, No Supabase Table):** Front-Desk (`FDstaff123@gmail.com` / `123456fd`) and Housekeeping (`HKstaff123@gmail.com` / `123456hk`) authenticated locally in `AuthRepository.kt`.
    - **Guest (Room + Supabase):** Registered guests and default demo guest (`guest123@gmail.com` / `123456g`).

## 2. UI Design System
- **Primary Color:** Royal Blue (`#2563EB`) on clean white cards with light grey borders.
- **Physical Room Statuses (Strict 4 Values Only):** `Available` (Green), `Occupied` (Red), `Dirty` (Amber), `Maintenance` (Grey). Never add a 5th `Reserved` value to `ROOM.RoomStatus`; display active `Confirmed` bookings as a visual `"Reserved"` badge on cards/matrix tiles.
- **Navigation:** Role login (`Front-Desk`, `Housekeeping`, `Guest`), persistent bottom nav (`Home`, `Rooms`, `Stays`, `Tasks`, `More`), and standardized inline validation errors, confirmation dialogs, and snackbars.

## 3. Normalized 10-Table 3NF Database Schema (Room & Supabase)
1. `ROOM_CATEGORY` (`CategoryID` PK, `CategoryName`, `BaseRate`, `MaxOccupancy`, `WindowType`)
2. `ROOM` (`RoomID` PK, `RoomNumber`, `FloorNumber` [1–4], `RoomStatus`, `CategoryID` FK, `BranchName`) — Composite UNIQUE `(BranchName, RoomNumber)`; fixed 36 rooms (3 branches × 12 rooms across Floors 1–4)
3. `GUEST` (`GuestID` PK, `FullName`, `IcPassportNo` UNIQUE, `PhoneNo`, `Email`, `VipPreference`, `Password`)
4. `RESERVATION` (`ReservationID` PK, `BookingDate`, `CheckInDate`, `CheckOutDate`, `NumGuests`, `BookingStatus`, `GuestID` FK, `RoomID` FK, `BranchName`)
5. `ADDON` (`AddOnCode` PK, `AddOnName`, `UnitPrice`) — `ADD01` Extra Bed (40), `ADD02` Buffet Breakfast (15), `ADD03` Airport Shuttle (55), `ADD04` Early Check-In (25)
6. `RESERVATION_ADDON` (`ReservationID` PK/FK, `AddOnCode` PK/FK, `Quantity`)
7. `STAY_CHECKIN` (`StayID` PK, `ActualCheckInTime`, `ActualCheckOutTime`, `KeyCardNo`, `StayStatus`, `ReservationID` FK, `RoomID` FK)
8. `GUEST_REVIEW` (`ReviewID` PK, `StarRating` [1–5], `ReviewComment`, `IssueCategory`, `IsFlagged`, `ResolutionStatus`, `StayID` FK, `ResolutionRemarks`)
9. `INVOICE_PAYMENT` (`InvoiceID` PK, `RoomTotalAmount`, `AddOnAmount`, `LateCheckOutFee`, `GrandTotal`, `PaymentMethod`, `PaymentStatus`, `PaymentDate`, `StayID` FK)
10. `HOUSEKEEPING_AND_MAINTENANCE` (`TaskID` PK, `TaskType`, `PriorityLevel`, `AssignedStaffName`, `ScheduledDate`, `TaskStatus`, `Remarks`, `RoomID` FK, `ReviewID` FK nullable)

## 4. Modules, Unique Features & Current Business Rules
- **Module 1 (Room & Category Management + Live Floor & Room Availability Matrix):**
    - Fixed 36-room physical inventory: **NO adding or deleting physical rooms**. Staff can retrieve/search, upgrade/downgrade room tier, update category rates, and update room status.
    - `Occupied` is ONLY set via Check-In and locked until Check-Out. Updating a room with a `Confirmed` reservation to `Dirty`/`Maintenance` auto-creates/escalates an `Urgent` task.
    - Live Room Matrix (both Staff and Guest): Must require branch selection (`"Select a branch"` default) before rendering Floors 1–4 tiles.
- **Module 2 (Guest Profile Management):** Full CRUD with IC `XXXXXX-XX-XXXX` `VisualTransformation`, unique IC/email validation, preserving `Password` on staff edits, and blocking delete if linked to active reservations.
- **Module 3 (Reservation & Add-Ons):**
    - Strict **inclusive** date-range overlap blocking (`CheckInDate <= :checkOutDate AND CheckOutDate >= :checkInDate`) per specific `RoomID` (never by `RoomNumber` alone). One guest CAN hold multiple reservations across different rooms/branches.
    - Block `Maintenance` rooms (and rooms with unresolved flagged reviews); block `Dirty`/`Occupied` rooms on same-day check-in.
    - Guest capacity cap: `hardMax = minOf(6, MaxOccupancy + 2)` with mandatory `ADD01` Extra Beds (`requiredExtraBeds..2`) when `NumGuests > MaxOccupancy`. Add-on caps: `ADD01` max 2, `ADD02` max `numGuests`, `ADD03` max 2, `ADD04` max 1.
    - Guests choose Branch (required when browsing `"All Branches"`) and specific available Room Number during checkout.
    - Deleting a permitted (`Cancelled`) reservation must delete in strict child-to-parent FK order (`HOUSEKEEPING` unlink -> `GUEST_REVIEW` -> `INVOICE_PAYMENT` -> `STAY_CHECKIN` -> `RESERVATION_ADDON` -> `RESERVATION`) on both Room and Supabase.
- **Module 4 (Check-In/Out & Reviews + Automated Check-Out Watch):**
    - Check-In requires `Available` room (with 1-tap room swap if `Dirty`/`Maintenance`), creates/updates strictly ONE `STAY_CHECKIN` row (write `StayStatus = "Checked-In"`; read queries match `IN ('Checked-In', 'In-House')`), sets room to `Occupied`, and auto-fills `KC-{Room}A`.
    - Check-Out Watch: Amber at `>= 11:30 AM`, Red overdue past `12:00 PM` (+ `RM 30.00` late fee). Check-out sets room to `Dirty`, generates invoice if missing, and creates/reuses a single `Pending` cleaning task.
    - Guest Review: Only allowed for `Checked-In`/`Checked-Out` stays; `ReviewComment` is **optional** (only 1–5 `StarRating` required). Rating `<= 2` or defect sets `IsFlagged = true`, `ResolutionStatus = "Pending"`, and creates/escalates a single task. Rated bookings are hidden from Guest My Bookings and shown in Guest Profile → My Reviews.
- **Module 5 (Housekeeping & Maintenance + Problem Resolution Tracker):**
    - Full CRUD + Staff views ALL reviews (`All`, `Flagged / Pending`, `Resolved`). Completing a task or resolving a flagged review restores the room to `Available` only if no other active tasks or unresolved reviews remain. Block task delete if `In Progress` or tied to an unresolved review.
- **Module 6 (Billing & Payment):**
    - Auto-compute `GrandTotal = RoomTotalAmount + AddOnAmount + LateCheckOutFee`; support `Cash`, `Card`, `QR e-Wallet`; handle `"Unpaid"`/`"Pending"` and `"Paid"` consistently (clearing `PaymentDate` if reverted from `"Paid"`); block void/delete if `"Paid"`. Guests can view itemized invoice/payment status from My Bookings.