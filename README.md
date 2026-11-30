# CareLink – Welfare Request Management App

An Android app for managing welfare and care requests, built with **Kotlin** and **Jetpack Compose**. Residents raise requests, coordinators assign them to support workers, workers record their visits, and reviewers check the outcome – with each role getting its own screens.

## Features

- **Role-based access** – separate home screens and navigation for each role:
  - **Resident / carer** – register, create requests (or save drafts) with a category and preferred contact method, track their progress, and edit their profile
  - **Coordinator** – request dashboard with status filters, a residents list, and **bulk assignment** of several requests to a support worker with a priority, deadline template and checklist
  - **Support worker** – today's visits, a **visit timer**, required outcome notes and visit history per resident
  - **Reviewer** – a review queue based on a **sampling policy** (e.g. 20% of completed visits), verify or **escalate** with a reason and priority override, and a notes history / visit timeline
  - **Admin** – dashboard stats, add, edit and disable staff accounts, manage concern categories (default deadlines and priorities), and view the audit log
- **Audit trail with CSV export** – key actions are logged and can be filtered and exported
- **Offline storage** – all data is stored locally in an SQLite database (users, categories, requests, assignments, visit records, reviewer decisions, audit logs and sessions)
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

### Sign in and sign up
<table>
<tr><td align="center"><img src="docs/screenshots/sign-in.png" width="220"><br><sub>Sign in</sub></td><td align="center"><img src="docs/screenshots/create-account.png" width="220"><br><sub>Create account</sub></td><td align="center"><img src="docs/screenshots/settings.png" width="220"><br><sub>Settings</sub></td></tr>
</table>

### Resident / carer
<table>
<tr><td align="center"><img src="docs/screenshots/resident-home.png" width="220"><br><sub>Resident home</sub></td><td align="center"><img src="docs/screenshots/resident-new-request.png" width="220"><br><sub>New request</sub></td><td align="center"><img src="docs/screenshots/resident-profile.png" width="220"><br><sub>Profile</sub></td></tr>
<tr><td align="center"><img src="docs/screenshots/carer-home-dark.png" width="220"><br><sub>Carer home (dark theme)</sub></td><td align="center"><img src="docs/screenshots/games.png" width="220"><br><sub>Games</sub></td><td align="center"><img src="docs/screenshots/coordinator-dashboard-dark.png" width="220"><br><sub>Coordinator (dark theme)</sub></td></tr>
</table>

### Admin
<table>
<tr><td align="center"><img src="docs/screenshots/admin-dashboard.png" width="220"><br><sub>Dashboard</sub></td><td align="center"><img src="docs/screenshots/admin-users.png" width="220"><br><sub>Manage users</sub></td><td align="center"><img src="docs/screenshots/admin-disable-user.png" width="220"><br><sub>Disable account</sub></td></tr>
<tr><td align="center"><img src="docs/screenshots/admin-categories.png" width="220"><br><sub>Category management</sub></td><td align="center"><img src="docs/screenshots/admin-new-category.png" width="220"><br><sub>New category</sub></td><td align="center"><img src="docs/screenshots/admin-add-staff.png" width="220"><br><sub>Add staff member</sub></td></tr>
<tr><td align="center"><img src="docs/screenshots/admin-audit.png" width="220"><br><sub>Audit review</sub></td><td align="center"><img src="docs/screenshots/admin-audit-export.png" width="220"><br><sub>Audit CSV export</sub></td><td align="center"><img src="docs/screenshots/admin-dashboard-tamil.png" width="220"><br><sub>Dashboard in Tamil</sub></td></tr>
<tr><td align="center"><img src="docs/screenshots/admin-settings.png" width="220"><br><sub>Settings</sub></td></tr>
</table>

### Coordinator
<table>
<tr><td align="center"><img src="docs/screenshots/coordinator-dashboard.png" width="220"><br><sub>Request dashboard</sub></td><td align="center"><img src="docs/screenshots/coordinator-assign.png" width="220"><br><sub>Bulk assignment</sub></td><td align="center"><img src="docs/screenshots/coordinator-assign-checklist.png" width="220"><br><sub>Deadline and checklist</sub></td></tr>
<tr><td align="center"><img src="docs/screenshots/coordinator-residents.png" width="220"><br><sub>Residents</sub></td></tr>
</table>

### Reviewer
<table>
<tr><td align="center"><img src="docs/screenshots/reviewer-queue.png" width="220"><br><sub>Review queue</sub></td><td align="center"><img src="docs/screenshots/reviewer-decision.png" width="220"><br><sub>Review decision</sub></td></tr>
<tr><td align="center"><img src="docs/screenshots/reviewer-escalate.png" width="220"><br><sub>Escalation reasons</sub></td><td align="center"><img src="docs/screenshots/reviewer-history.png" width="220"><br><sub>Notes history</sub></td></tr>
</table>

### Support worker
<table>
<tr><td align="center"><img src="docs/screenshots/worker-visits.png" width="220"><br><sub>My visits</sub></td><td align="center"><img src="docs/screenshots/worker-visit-in-progress.png" width="220"><br><sub>Visit in progress</sub></td><td align="center"><img src="docs/screenshots/worker-visit-history.png" width="220"><br><sub>Visit history</sub></td></tr>
</table>
