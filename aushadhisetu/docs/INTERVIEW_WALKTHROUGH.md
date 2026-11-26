# AushadhiSetu — Interview Walkthrough

## 1. Problem
AushadhiSetu is a portfolio prototype that helps patients discover medicine stock reported by participating pharmacies and lets pharmacy users track batches, expiry dates, stock movements and reservation requests.

## 2. Architecture
- React + TypeScript frontend calls the backend through REST/JSON APIs.
- Java 21 + Spring Boot implements authentication, authorization and business workflows.
- A small repository abstraction persists domain records in six local CSV files.
- UUID identifiers connect related records across CSV files.

## 3. Useful engineering topics to explain
- **Authentication:** Spring Security, JWT access tokens and BCrypt password hashes.
- **Role-based authorization:** PATIENT, PHARMACY and ADMIN roles protect API routes and workflows.
- **Inventory tracking:** batch-level quantity, expiry date, MRP and stock movement history are persisted separately.
- **Reservation workflow:** a reservation reduces available demo stock; cancellation returns the reserved quantity and writes a corresponding movement record.
- **CSV storage:** records are serialized as header-based CSV files with quoted fields, shared in-process file locking and atomic file replacement where supported.
- **Data traceability:** stock movements are stored as a separate activity history with actor, time, type and quantity delta.

## 4. Be transparent about CSV limitations
CSV is chosen for the local learning/demo build because it requires no database installation. It is not a database engine: it has no multi-file ACID transactions, indexes, robust concurrent multi-user writes or scalable query planning. The shared JVM lock protects individual file operations, but the app should run as a single backend instance and is not production-ready for real pharmacy transactions. A production version should use MongoDB or PostgreSQL and transaction/concurrency tests.

## 5. Demo flow
1. Sign in as a patient and search for a demo medicine in Siliguri.
2. Reserve a quantity from a non-prescription demo batch.
3. Sign in as the pharmacy and confirm the request.
4. Inspect inventory and stock activity.
5. Cancel or fulfil the reservation and explain how the stock/history files change.
6. Open the `data` folder to show persisted CSV records.

## 6. CV honesty
Describe the implementation as a local CSV-backed full-stack prototype. Do not claim database transactions, concurrent stock guarantees, live pharmacy integrations, production readiness or real-time verified inventory.
