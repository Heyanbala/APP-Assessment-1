# CareLink – Welfare Request Management App

An Android app for managing welfare and care requests, built with **Kotlin** and **Jetpack Compose**. Residents raise requests, coordinators assign them to support workers, workers record their visits, and reviewers check the outcome – with each role getting its own screens.

## Features

- **Role-based access** – separate home screens and navigation for each role:
  - **Resident** – create new requests and track their progress
  - **Coordinator** – view residents and assign requests to support workers
  - **Support worker** – see assigned visits, run a visit timer, complete visits and view visit history
  - **Reviewer** – review completed work and record decisions
  - **Admin** – dashboard stats, manage users and categories, and view the audit log
- **Offline storage** – all data is stored locally in an SQLite database (users, categories, requests, assignments, visit records, reviewer decisions, audit logs and sessions)
- **Audit trail** – key actions are logged for admins to review
- **Light and dark themes**, plus a **Tamil translation** (`values-ta`)
- **Mini games** – a small Games section (Guess the Number and a Dice game)

## Tech stack

| | |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Database | SQLite (`SQLiteOpenHelper` with DAO classes) |
| Min / target SDK | 25 / 36 |

## Project structure

```
app/src/main/java/com/example/example/
├── MainActivity.kt
├── data/
│   ├── WelfareDatabaseHelper.kt   # database setup
│   ├── DatabaseContract.kt        # table and column names
│   ├── DatabaseSeedData.kt        # demo data added on first launch
│   ├── dao/                       # database queries per area
│   └── model/                     # data classes
└── ui/
    ├── auth/  admin/  coordinator/  worker/  reviewer/  resident/
    ├── profile/  setting/  games/  components/
    └── theme/
```

## How to run

1. Clone the repo and open the folder in **Android Studio**.
2. Wait for Gradle to sync.
3. Choose an emulator or connect an Android phone, then click **Run ▶**.

## Demo accounts

The app adds sample users the first time it runs. These are **fake test accounts** for trying out each role – they all use the password `password123`.

| Role | Email |
|---|---|
| Admin | `admin@mail.com` |
| Coordinator | `coordinator@mail.com` |
| Reviewer | `reviewer@mail.com` |
| Support worker | `daniel.green@mail.com` |
| Resident | `sarah.johnson@mail.com` |
| Carer | `emily.carter@mail.com` |

## Screenshots

_Add screenshots here – e.g. login, resident home, worker visits and admin dashboard._
