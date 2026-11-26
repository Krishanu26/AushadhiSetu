# AushadhiSetu CSV data model

The local persistence layer stores one entity type per CSV file under `data/`. Each file has a header row matching the entity fields. IDs are UUID strings and references between files are stored as ID columns.

| CSV file | Fields / purpose |
|---|---|
| users.csv | User identity, email, BCrypt password hash, role and creation time |
| pharmacies.csv | Owner ID, pharmacy name, address, city, state, pincode, coordinates and verification |
| medicines.csv | Name, brand, strength, dosage form and prescription flag |
| inventory_batches.csv | Pharmacy ID, medicine ID, batch number, expiry, quantity, MRP and updated time |
| reservations.csv | Patient/pharmacy/batch IDs, display snapshots, quantity, status and timestamps |
| stock_movements.csv | Pharmacy/medicine/batch IDs, movement type, quantity delta, actor and timestamp |

CSV is intentionally used only for this local learning/demo mode. It is not a transactional database and is not intended for concurrent multi-instance deployments.
