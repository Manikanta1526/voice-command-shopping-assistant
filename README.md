# Voice Command Shopping Assistant (MVP)

A clean, mobile-responsive voice-based shopping list app built for a technical assessment.

**Stack:** Java 17 · Spring Boot 3 · Spring Data JPA · H2/PostgreSQL · React + Vite · Tailwind CSS · Web Speech API

## Features

- **Voice commands** via browser Web Speech API (English, Hindi, Telugu)
- **Rule-based NLP** parser: ADD / REMOVE / UPDATE / SEARCH with quantity, unit, brand, max price
- **Shopping list** CRUD with auto-categorization (Dairy, Produce, Bakery, …)
- **Product search** with sample catalog
- **Smart suggestions** from purchase history
- **Seasonal recommendations**
- **Substitutes** (Milk → Almond Milk, etc.)
- Minimalist responsive UI with live transcript & loading states

## Project structure

```
voice-shopping-assistant/
├── backend/                 # Spring Boot 3
│   ├── pom.xml
│   └── src/main/java/com/voiceshopping/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── model/
│       ├── dto/
│       ├── parser/          # CommandParser (NLP)
│       ├── config/          # CORS + DataSeeder
│       └── exception/
└── frontend/                # React + Vite + Tailwind
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api/client.js
        ├── hooks/useSpeechRecognition.js
        ├── components/
        └── App.jsx
```

## Quick start (local)

### 1. Backend

Requirements: **Java 17+** and **Maven 3.8+**

```bash
cd backend
mvn spring-boot:run
```

Backend runs at **http://localhost:8080**  
Uses in-memory **H2** by default (no PostgreSQL needed for demo).  
H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:voiceshopping`)

### 2. Frontend

Requirements: **Node.js 18+**

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**  
Vite proxies `/api` → `http://localhost:8080`.

> Speech recognition works best in **Chrome** or **Edge**. Allow microphone access.

### Example voice commands

| Say | Result |
|-----|--------|
| "Add milk" | Adds Milk to list |
| "Add 2 bottles of water" | Adds Water qty 2 unit bottles |
| "I need apples" | Adds Apples |
| "Remove milk" | Removes Milk |
| "Change milk quantity to 3" | Updates qty |
| "Find toothpaste under 200" | Product search |
| "Find organic apples" | Organic filter |
| "Find Nike shoes" | Brand search |

## API overview

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/items` | List items |
| POST | `/api/items` | Add item |
| PUT | `/api/items/{id}` | Update / mark purchased |
| DELETE | `/api/items/{id}` | Delete |
| POST | `/api/commands` | Process voice text `{ "text": "...", "language": "en" }` |
| GET | `/api/products/search?name=&brand=&maxPrice=&organic=` | Search products |
| GET | `/api/suggestions` | Smart suggestions |
| GET | `/api/seasonal` | Seasonal picks |
| GET | `/api/substitutes/{product}` | Alternatives |

## PostgreSQL (optional / production)

In `backend/src/main/resources/application.properties` comment out H2 and enable:

```properties
spring.datasource.url=${DATABASE_URL:jdbc:postgresql://localhost:5432/voiceshopping}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

## Deploy

### Frontend → Vercel

1. Push repo to GitHub.
2. Import `frontend` folder in Vercel.
3. Set env: `VITE_API_URL=https://your-backend.onrender.com`
4. Build command: `npm run build` · Output: `dist`

### Backend → Render / Railway

1. Create a Web Service from the `backend` folder.
2. Build: `mvn -DskipTests package`
3. Start: `java -jar target/voice-shopping-assistant-1.0.0.jar`
4. Add PostgreSQL addon and set `DATABASE_URL` (or keep H2 for quick demo).
5. Set env `PORT` if required (Spring uses `server.port` or `PORT`).

## Notes for interview

- NLP is intentionally **rule-based** (regex + keyword sets) — easy to explain, no ML dependency.
- Categories and substitutes are static maps — sufficient for MVP.
- H2 is used so the app runs with zero external DB setup.
- CORS is open (`*`) for assessment simplicity.
- No auth — scoped out of 8-hour MVP.

Built as a focused, explainable MVP.
