# InvoiceGuard – AI-Powered Invoice Management

InvoiceGuard is a full-stack invoice management application that uses Google Gemini AI to extract key information from PDF invoices, identify potential duplicates, and support a human review workflow.

The project is built with **React**, **Spring Boot**, **PostgreSQL**, and **Google Gemini**.

## Live Demo

- **Frontend:** https://invoice-guard-ai-eight.vercel.app/
- **Backend:** https://invoiceguard-backend-1a5n.onrender.com/

> The backend is hosted on Render's free instance, which may spin down after inactivity. The first request after a period of inactivity can take longer than usual.
>
> This is a demonstration deployment. Do not upload confidential or sensitive business invoices. The current deployment uses local container storage for uploaded PDF files; files stored there are not guaranteed to survive a service restart or redeployment.

## Features

- **PDF invoice upload** – Upload individual invoices or multiple PDF files. The upload limit is 10 MB per file.
- **AI-powered data extraction** – Uses Google Gemini to extract invoice information from uploaded PDFs.
- **Invoice management** – View invoice records and their extracted details.
- **Human review workflow** – Extracted invoices are placed into a review workflow rather than being automatically approved.
- **Duplicate detection** – Flags invoices that may be duplicates for human verification.
- **Dashboard** – Displays invoice totals, pending reviews, approved invoices, and potential duplicates.
- **Search and filtering** – Find invoices and filter the invoice list by status.

## Technology Stack

| Layer | Technology |
| --- | --- |
| Frontend | React 19, Vite |
| Routing | React Router |
| HTTP client | Axios |
| Icons | Lucide React |
| Backend | Java 21, Spring Boot 4 |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| PDF processing | Apache PDFBox |
| AI integration | Google Gemini API (google-genai) |
| Build tool | Maven |
| Frontend hosting | Vercel |
| Backend hosting | Render |
| Database hosting | Neon |

## Application Architecture

The React frontend communicates with the Spring Boot REST API using Axios. The backend handles invoice operations, PDF processing, Gemini integration, and persistence through Spring Data JPA. Invoice records are stored in PostgreSQL.

```mermaid
flowchart LR
    U[User] --> FE[React + Vite Frontend]
    FE -->|HTTP / REST API| BE[Spring Boot Backend]
    BE --> PDF[Apache PDFBox]
    BE --> AI[Google Gemini API]
    BE --> JPA[Spring Data JPA / Hibernate]
    JPA --> DB[(PostgreSQL)]
```

## Repository Structure

The repository contains the Spring Boot backend at the root and the React application in the frontend/ directory.

```text
InvoiceGuard-AI/
├── src/
│   ├── main/
│   │   ├── java/com/invoiceguard/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   └── test/
├── frontend/
│   └── src/
├── Dockerfile
├── .dockerignore
└── pom.xml
```

## Run Locally

### Prerequisites

- Java Development Kit (JDK) 21
- Maven (or use the Maven Wrapper included in the repository)
- Node.js and npm
- PostgreSQL
- A Google Gemini API key from Google AI Studio

### 1. Clone the repository

```bash
git clone https://github.com/Mohammed-Gouse-11/InvoiceGuard-AI.git
cd InvoiceGuard-AI
```

### 2. Configure the backend environment

Create a PostgreSQL database, for example invoiceguard_db.

Set the following environment variables before starting the backend. Use your own local database credentials and Gemini API key; never commit secrets to Git.

**PowerShell:**

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/invoiceguard_db"
$env:DB_USERNAME="your_postgres_username"
$env:DB_PASSWORD="your_postgres_password"
$env:GEMINI_API_KEY="your_gemini_api_key"
```

The backend reads these variables:

| Variable | Purpose |
| --- | --- |
| DB_URL | JDBC connection URL for PostgreSQL |
| DB_USERNAME | PostgreSQL username |
| DB_PASSWORD | PostgreSQL password |
| GEMINI_API_KEY | Google Gemini API key |
| PORT | Optional server port; defaults to 8080 |

The JDBC URL should begin with jdbc:postgresql://. For a hosted database such as Neon, use the JDBC-compatible connection URL and the credentials supplied by the database provider.

### 3. Start the backend

From the repository root:

```powershell
.\mvnw.cmd spring-boot:run
```

If Maven is installed globally, you can use:

```bash
mvn spring-boot:run
```

The backend runs on http://localhost:8080.

### 4. Configure and start the frontend

Open a second terminal:

```powershell
cd frontend
```

Create a .env file inside the frontend/ directory:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

Install dependencies and start Vite:

```bash
npm install
npm run dev
```

The frontend runs on http://localhost:5173.

## Deployment Configuration

The current demonstration deployment uses:

- **Vercel** to host the React frontend.
- **Render** to run the Spring Boot backend using the repository's Dockerfile.
- **Neon** to host the PostgreSQL database.

### Frontend environment variable

Configure this in the Vercel project:

```env
VITE_API_BASE_URL=https://invoiceguard-backend-1a5n.onrender.com/api
```

### Backend environment variables

Configure these in the Render service:

- DB_URL
- DB_USERNAME
- DB_PASSWORD
- GEMINI_API_KEY

Render provides the PORT environment variable. The application is configured to use it and fall back to port 8080 for local development.

**Important:** Keep API keys and database credentials in the hosting provider's environment-variable settings. Never put them in frontend code, README files, screenshots, or Git commits.

## Important Notes

- AI-extracted invoice information should be checked by a human before approval.
- Potential duplicate detection is a review aid; a flagged invoice should be verified rather than assumed to be a duplicate.
- The current hosted demo is not intended for confidential production documents.
- Render's free web service can spin down when inactive.
- Uploaded PDFs are currently stored in the backend's local uploads/invoices directory. The free Render filesystem is ephemeral, so uploaded files may be lost after a restart or redeployment. Use persistent or object storage before relying on file retention.
- For a production deployment, add appropriate authentication and authorization, secure configuration, persistent file storage, and database migration management.

## Future Production Improvements

The current feature set is intentionally focused on demonstrating the invoice-processing workflow. Possible production-readiness improvements include:

- Authentication and role-based access control.
- Persistent object storage for uploaded invoice PDFs.
- Database schema migrations.
- Stronger audit logging and operational monitoring.
- Automated tests for critical invoice workflows.

## Author

**Mohammed Gouse**

GitHub: https://github.com/Mohammed-Gouse-11

---

If you find this project useful, feel free to explore the code and the live demonstration.
