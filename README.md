# SideQuest/s Backend

Spring Boot backend for SideQuest/s, the CIT-U quest board. The database is **Supabase** (PostgreSQL).

This repo holds the backend only. The other two repos:

| Repo | What's in it |
|---|---|
| `sidequest-backend` (this one) | Spring Boot API, graded in App Development |
| `sidequest-frontend` | React + Vite pages, graded in Industry Elective |
| `sidequest` | Both together, for the client to test the whole app |

## Branches

Each person builds their objective one layer at a time. Each layer's branch starts from the one before it, so the last branch (`4-controller`) is that person's full working backend.

| Owner | Objectives | Branches, in order |
|---|---|---|
| Chad Ellie Sanchez | 5: Community, Moderation & Guild Rank | `objective-5/1-entity` → `objective-5/2-repository` → `objective-5/3-service` → `objective-5/4-controller` |
| Hynes Gavin Daugdaug | 1: Account, 2: Quest Management | `objective-1-2/1-entity` → `objective-1-2/2-repository` → `objective-1-2/3-service` → `objective-1-2/4-controller` |
| Sean Riley Dela Cruz | 3: Discovery, 4: Transaction & Energy | `objective-3-4/1-entity` → `objective-3-4/2-repository` → `objective-3-4/3-service` → `objective-3-4/4-controller` |

What goes in each layer:

1. **entity**: the `@Entity` classes and enums, one per ERD table. Running the app creates the tables.
2. **repository**: the Spring Data interfaces that read and save rows, plus sample data.
3. **service**: the rules from the workbook, the DTOs, and the unit tests.
4. **controller**: the `/api/...` endpoints the React pages call.

`main` only has what everyone shares: the Maven setup, the database settings, error handling (`common/web`), CORS, and the health check.

### Folders and tables per person (from the ERD)

Everyone has their own folder, named after their surname, under `src/main/java/com/sidequest/`. Each objective is a package inside it.

| Owner | Folder | Packages | ERD tables |
|---|---|---|---|
| Hynes | `Daugdaug/` | `account`, `quest` | users, profiles, student_verifications, categories, quests, quest_photos |
| Riley | `DelaCruz/` | `discovery`, `transaction` | saved_quests, category_follows, notifications, quest_acceptances, payments, energy_transactions |
| Chad | `Sanchez/` | `community`, `admin` | guild_ranks, messages, reviews, reports |

```
src/main/java/com/sidequest/
├── SidequestSApplication.java
├── common/            shared by everyone: config, error handling (web)
├── Sanchez/
│   ├── community/     entity, repository, service, dto, controller
│   └── admin/
├── Daugdaug/
│   ├── account/
│   └── quest/
└── DelaCruz/
    ├── discovery/
    └── transaction/
```

Tests follow the same folders under `src/test/java/com/sidequest/`. Work only inside your own folder; `common/` changes go through `main`.

### Stand-ins (working without your groupmates)

Each person's part must run on its own (the professor's rule). Some tables point to another person's tables, for example `messages.quest_id → quests`. So a branch may carry **copies** of another person's entity or repository files as stand-ins, in that person's folder (for example `Daugdaug/quest/entity/Quest.java` on Chad's branches). A stand-in file:

- sits at the owner's path and matches the owner's file, so merging later causes no conflicts;
- is never edited by the borrower. If the owner changes it, copy their new version over.

The first stand-ins were copied from the combined repo (`ellienanachi/sidequest`), which still uses the old package names (`com.sidequest.quest` instead of `com.sidequest.Daugdaug.quest`). Only their `package` and `import` lines were changed to the new folders. Once the owner has the file on their own branch, copy theirs.

## How to run

Needs JDK 25. No other installs: the Maven wrapper downloads everything.

**Quick start, no database setup (H2 in memory, resets every run):**

```powershell
.\mvnw.cmd spring-boot:run
```

**With Supabase:**

1. Copy `.env.example` to `.env` and fill in the three `SUPABASE_` values (Supabase: your project > **Connect** > **Session pooler**).
2. Run:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=supabase"
```

The API is at `http://localhost:8080/api/...`. Check it with `http://localhost:8080/api/health`.

**Sample accounts:** the dev seeder (`common/config/DevDataSeeder`) creates students and an admin, all with the password `sidequest123`, e.g. `juan.delacruz@cit.edu` (student) and `admin@cit.edu` (admin). Log in with `POST /api/accounts/login`.

The tables go in a schema called `sidequest`, not `public`. Supabase puts tables in `public` on a public web API (the Data API), and we don't use that API: only this app talks to the database. In the Supabase Table Editor, switch the schema to `sidequest` to see them.

**Tests:**

```powershell
.\mvnw.cmd test
```

## Rules for the code

- Controllers return DTOs (Java records), never entities. `passwordHash` never leaves the server.
- Errors are JSON: `{"error": "..."}`. Throw `NotFoundException` (404), `BadRequestException` (400) or `ConflictException` (409) from `common/web`.
- Table and column names follow the ERD exactly.
- Never commit secrets. `.env` is in `.gitignore`; only `.env.example` is committed.
- Commit messages follow Conventional Commits: `feat(community): let adventurers leave a review`.
