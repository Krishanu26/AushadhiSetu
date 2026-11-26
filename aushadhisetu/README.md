# AushadhiSetu — Medicine Availability & Pharmacy Inventory Network

A full-stack portfolio application connecting patients, pharmacies and administrators through medicine discovery, pharmacy inventory, batch/expiry tracking and reservation workflows.

**Stack:** Java 21 · Spring Boot 3.5 · Spring Security · CSV file persistence (no database server) · React · TypeScript · Vite

## Local data storage

AushadhiSetu stores application records in readable CSV files under the `data/` directory at the project root by default. No MongoDB, PostgreSQL, pgAdmin or Docker installation is required. The backend writes one file per collection: `users.csv`, `pharmacies.csv`, `medicines.csv`, `inventory_batches.csv`, `reservations.csv` and `stock_movements.csv`. The CSV files include headers and use standard quoting for commas, quotation marks and multiline text. Writes use a temporary file followed by an atomic replacement where the operating system supports it.

The storage directory can be changed using `CSV_DATA_DIR`. The `data/` directory is ignored by Git so local user data and password hashes are not committed. Back it up separately; deleting it resets the demo data.

**Important limitations:** CSV files are suitable for a local single-user learning demo, not a production multi-user system. CSV does not provide database transactions, advanced concurrent writes, strong constraints or query indexes. The application serializes in-process file access, but do not run multiple backend instances against the same CSV directory. For a real multi-user deployment, use a database such as MongoDB or PostgreSQL.

## Features

- Role-based patient, pharmacy and administrator dashboards.
- JWT authentication and BCrypt password hashing.
- Medicine catalogue search and pharmacy availability lookup.
- Pharmacy-owned inventory with medicine batch and expiry tracking.
- Stock movement history for additions, adjustments and reservations.
- Reservation status workflow: pending → confirmed → ready for pickup → fulfilled, with cancellation and stock release.
- CSV persistence with separate, human-readable files.
- Responsive React + TypeScript frontend.

## Architecture

```text
React + TypeScript (localhost:5173)
          │ REST / JSON + JWT
          ▼
Spring Boot API (localhost:8080)
  ├─ Auth / Security
  ├─ Medicine catalogue
  ├─ Pharmacy inventory
  ├─ Reservation workflow
  └─ Dashboard / activity feed
          │ CSV repository abstraction
          ▼
Local project data/ directory
  ├─ users.csv
  ├─ pharmacies.csv
  ├─ medicines.csv
  ├─ inventory_batches.csv
  ├─ reservations.csv
  └─ stock_movements.csv
```

## Requirements

- Java 21 or later
- Maven 3.9 or later
- Node.js 20 or later and npm

No local database, Docker or cloud account is needed.

## Quick start on Windows

Open PowerShell in the project root (the folder containing `backend`, `frontend` and `README.md`).

Terminal 1 — backend:

```powershell
$env:CSV_DATA_DIR = "$PWD\data"
$env:JWT_SECRET = "replace-with-a-random-secret-at-least-32-characters"
mvn -f backend/pom.xml spring-boot:run
```

Terminal 2 — frontend:

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Backend health check: http://localhost:8080/api/health.

If you prefer to run Maven from inside `backend`, use `mvn spring-boot:run`. In that case the default `./data` directory will be `backend/data`; set `CSV_DATA_DIR` to a path of your choice if you want a different location.

## Demo credentials

| Role | Email | Password |
|---|---|---|
| Patient | patient@aushadhi.in | Patient@123 |
| Pharmacy | pharmacy@aushadhi.in | Pharmacy@123 |
| Admin | admin@aushadhi.in | Admin@123 |

Fictional demo data is inserted on first startup only when `users.csv` is empty.

## CSV files

| File | Contents |
|---|---|
| `users.csv` | Names, emails, BCrypt password hashes and roles |
| `pharmacies.csv` | Pharmacy profiles and locations |
| `medicines.csv` | Medicine catalogue and prescription flags |
| `inventory_batches.csv` | Per-pharmacy batch, quantity, price and expiry data |
| `reservations.csv` | Reservation history and status |
| `stock_movements.csv` | Append-style stock activity history |

To inspect the data, open the files in VS Code or Excel. Do not edit them while the backend is running. Stop the backend before manual edits.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Create patient account |
| POST | `/api/auth/login` | Login and receive JWT |
| GET | `/api/auth/me` | Current account |
| GET | `/api/catalog/medicines` | Search catalogue |
| GET | `/api/catalog/availability` | Search available pharmacy stock |
| GET | `/api/pharmacies` | List verified demo pharmacies |
| GET | `/api/inventory/mine` | Pharmacy inventory |
| POST | `/api/inventory/batches` | Add a batch |
| PATCH | `/api/inventory/batches/{id}/adjust` | Adjust stock |
| POST | `/api/reservations` | Reserve available stock |
| GET | `/api/reservations/mine` | Patient reservation history |
| GET | `/api/reservations/pharmacy` | Pharmacy work queue |
| PATCH | `/api/reservations/{id}/status` | Update reservation state |
| GET | `/api/dashboard/summary` | Role-specific summary |
| GET | `/api/dashboard/activity` | Stock activity |
| GET | `/api/health` | Health check |

## Tests and build

```powershell
mvn -f backend/pom.xml test
```

```powershell
cd frontend
npm run build
```

## Project limitations

This is an educational portfolio prototype using fictional sample records. It does not connect to real pharmacy POS systems, verify live stock, process payments, authorize prescription dispensing or provide medical advice. Availability timestamps are sample application data and must be confirmed with a pharmacy before a visit. Production deployment requires a transactional database, security review, monitoring, backups, privacy/legal review, stronger operational controls and performance testing.
