# Voice Command Shopping Assistant

A voice-based shopping assistant that helps users manage their shopping list, search for products, and receive useful shopping recommendations.

**Stack:** Java 17 · Spring Boot 3 · Spring Data JPA · H2/PostgreSQL · React + Vite · Tailwind CSS · Web Speech API

## Features

- **Voice commands** using the browser Web Speech API
- **Multilingual voice input** with English, Hindi, and Telugu
- **Natural language processing** for ADD, REMOVE, UPDATE, and SEARCH commands
- **Shopping list management** with add, remove, update, and purchase actions
- **Quantity and unit support** such as "Add 2 bottles of water"
- **Automatic categorization** into Dairy, Produce, Bakery, Snacks, Beverages, Household, Personal Care, and Other
- **Voice-based product search** with name, brand, organic, and price filters
- **Smart suggestions** based on shopping history
- **Seasonal recommendations**
- **Product substitutes** for commonly purchased items
- **Live speech transcript** and confirmation messages
- **Loading and error states**
- **Responsive UI** for desktop and mobile devices

## Project Structure

```text
voice-shopping-assistant/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/voiceshopping/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── model/
│       ├── dto/
│       ├── parser/
│       ├── config/
│       └── exception/
│
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/
│       ├── hooks/
│       ├── components/
│       └── App.jsx
│
├── .gitignore
└── README.md
```

## Quick Start

### Requirements

- Java 17+
- Maven 3.8+
- Node.js 18+
- npm

### 1. Start the Backend

Open a terminal and run:

```bash
cd backend
mvn spring-boot:run
```

The backend runs at:

**http://localhost:8080**

The application uses an in-memory H2 database by default, so no separate database installation is required for local testing.

H2 Console:

**http://localhost:8080/h2-console**

JDBC URL:

```text
jdbc:h2:mem:voiceshopping
```

### 2. Start the Frontend

Open another terminal and run:

```bash
cd frontend
npm install
npm run dev
```

Open the application at:

**http://localhost:5173**

> Voice recognition works best in Google Chrome or Microsoft Edge. Allow microphone access when prompted.

## Example Voice Commands

### Shopping List

| Voice Command | Action |
|---|---|
| "Add milk" | Adds milk to the shopping list |
| "I need apples" | Adds apples to the shopping list |
| "Add 2 bottles of water" | Adds 2 bottles of water |
| "Buy 5 oranges" | Adds 5 oranges |
| "Remove milk" | Removes milk from the list |
| "Change milk quantity to 3" | Updates the quantity of milk |

### Product Search

| Voice Command | Action |
|---|---|
| "Find organic apples" | Searches for organic apples |
| "Find toothpaste under 200" | Filters products below ₹200 |
| "Find Nike shoes" | Searches products by brand |

## Natural Language Processing

The backend uses a lightweight rule-based command parser to process common shopping commands.

The parser identifies:

- Action
- Product or item name
- Quantity
- Unit
- Brand
- Maximum price
- Organic requirement

For example:

```text
Add 2 bottles of water
```

is processed as:

```text
Action: ADD
Item: Water
Quantity: 2
Unit: Bottles
```

Another example:

```text
Find toothpaste under 200
```

is processed as:

```text
Action: SEARCH
Item: Toothpaste
Maximum Price: 200
```

The parser uses keyword matching and regular expressions to process common shopping commands.

## Multilingual Voice Input

The application supports:

- English
- Hindi
- Telugu

Users can select their preferred language before starting voice input.

The selected language is used by the browser Web Speech API for speech recognition.

## Smart Suggestions

Shopping history is used to provide frequently purchased product suggestions.

For example:

> You usually buy Bread. Add it to your list?

Users can add suggested products directly to their shopping list.

## Seasonal Recommendations

The application provides recommendations based on the current season.

### Summer

- Mango
- Watermelon
- Lemon
- Cucumber
- Coconut Water

### Winter

- Oranges
- Carrots
- Spinach

## Product Substitutes

The application provides alternatives for commonly purchased products.

| Product | Alternative |
|---|---|
| Milk | Almond Milk |
| Butter | Margarine |
| Sugar | Jaggery |
| Bread | Whole Wheat Bread |

## API Overview

| Method | Path | Description |
|---|---|---|
| GET | `/api/items` | Get shopping list |
| POST | `/api/items` | Add shopping item |
| PUT | `/api/items/{id}` | Update or mark item purchased |
| DELETE | `/api/items/{id}` | Delete shopping item |
| POST | `/api/commands` | Process voice command |
| GET | `/api/products/search` | Search products |
| GET | `/api/suggestions` | Get shopping suggestions |
| GET | `/api/seasonal` | Get seasonal recommendations |
| GET | `/api/substitutes/{product}` | Get product alternatives |

### Product Search Filters

The product search endpoint supports filters such as:

```text
/api/products/search?name=apples
```

```text
/api/products/search?brand=Nike
```

```text
/api/products/search?maxPrice=200
```

```text
/api/products/search?organic=true
```

Multiple filters can also be combined.

## Database

The application uses H2 for local development and testing.

The main entities are:

- `ShoppingItem`
- `Product`
- `ShoppingHistory`

Sample product and shopping-history data are loaded when the application starts.

## PostgreSQL Support

PostgreSQL can be configured by updating:

```text
backend/src/main/resources/application.properties
```

Example configuration:

```properties
spring.datasource.url=${DATABASE_URL:jdbc:postgresql://localhost:5432/voiceshopping}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

## User Interface

The interface is designed around quick voice interaction and simple shopping-list management.

The main screen includes:

- Large microphone button
- Listening indicator
- Live speech transcript
- Shopping list
- Category-based organization
- Quantity controls
- Smart suggestions
- Seasonal recommendations
- Product search
- Product alternatives
- Confirmation messages
- Error messages
- Loading states

The layout is responsive and optimized for both desktop and mobile devices.

## Error Handling

Basic error handling is included for:

- Invalid voice commands
- Empty input
- Speech recognition errors
- Failed API requests
- Products not found
- Invalid quantities

The interface provides loading, success, and error feedback during operations.

## Deployment

### Frontend

The React frontend can be deployed using Vercel.

Build the frontend:

```bash
npm run build
```

The production build is generated in:

```text
dist/
```

### Backend

The Spring Boot backend can be deployed using Render or Railway.

Build the application:

```bash
mvn -DskipTests package
```

Start the application:

```bash
java -jar target/voice-shopping-assistant-1.0.0.jar
```

Production database credentials should be provided through environment variables.

## Project Scope

This project focuses on the core functionality of a voice-based shopping assistant.

The application uses a React frontend and Spring Boot REST backend architecture.

Authentication, payment processing, microservices, and complex machine-learning infrastructure are outside the scope of this assessment project.

## Author

**Manikanta**

Software Engineering Technical Assessment
