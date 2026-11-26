# Start AushadhiSetu with local CSV files (Windows)

## 1. Install required developer tools

Check Java and Maven:

```powershell
java -version
mvn -version
```

Check Node.js and npm:

```powershell
node -v
npm -v
```

Use Java 21+, Maven 3.9+, Node.js 20+. No MongoDB, PostgreSQL, Docker or pgAdmin is required.

## 2. Open the correct folder

Extract the ZIP. In VS Code, open the folder containing `backend`, `frontend`, `README.md` and `START_HERE.md`. Do not run a folder path as a command. Use `cd` to change directory.

## 3. Start the backend

Open PowerShell in the project root and execute:

```powershell
$env:CSV_DATA_DIR = "$PWD\data"
$env:JWT_SECRET = "replace-with-a-random-secret-at-least-32-characters"
mvn -f backend/pom.xml spring-boot:run
```

Keep this terminal open. The first run creates `data/` and writes the demo CSV files.

Expected health endpoint: http://localhost:8080/api/health

## 4. Start the frontend

Open a second terminal at the project root:

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

## 5. Demo accounts

- Patient: `patient@aushadhi.in` / `Patient@123`
- Pharmacy: `pharmacy@aushadhi.in` / `Pharmacy@123`
- Admin: `admin@aushadhi.in` / `Admin@123`

## 6. Find your local data

The default CSV directory is `<project-root>\data`. It contains:

- `users.csv`
- `pharmacies.csv`
- `medicines.csv`
- `inventory_batches.csv`
- `reservations.csv`
- `stock_movements.csv`

You can open these with VS Code or Excel. Stop the backend before editing them manually. Back up this folder if you want to keep your data. The folder is ignored by Git.

## Troubleshooting

- `mvn` not recognized: install Maven and add its `bin` folder to PATH.
- `npm` not recognized: install Node.js LTS and reopen VS Code.
- Port 8080 busy: close the other backend process or set `$env:PORT = "8081"`; if changing the port, update `VITE_API_URL` in the frontend environment as well.
- CSV parse or permission error: stop the backend, check that the `data` folder is writable, and do not open the files in another program with an exclusive lock.
