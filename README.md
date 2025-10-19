# Player Class Hierarchy API

## Overview

A production-ready Spring Boot microservice that manages hierarchical player class data with an efficient tree-building
algorithm. The service uses H2 in-memory database and implements parent-child relationships programmatically without ORM
mappings, achieving O(n) time complexity.

## Key Features

- RESTful API with comprehensive OpenAPI documentation
- Efficient O(n) hierarchy building algorithm
- Transaction management for data consistency
- Custom AOP-based method parameter logging
- Comprehensive validation and error handling
- SOLID principles implementation
- Production-ready configuration with externalized properties

## Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Controller    │───▶│     Service      │───▶│   Repository    │
│   (REST API)    │    │ (Business Logic) │    │  (Data Access)  │
└─────────────────┘    └──────────────────┘    └─────────────────┘
         │                       │                       │
         ▼                       ▼                       ▼
  HTTP Endpoints          Hierarchy Algorithm         H2 Database
  Input Validation        @Transactional              JPA Entities
  API Versioning          Error Handling              Auto DDL
```

## Technical Stack

| Component     | Technology        | Version |
|---------------|-------------------|---------|
| Framework     | Spring Boot       | 3.2.0   |
| Database      | H2 (In-Memory)    | Runtime |
| ORM           | Hibernate JPA     | -       |
| Build Tool    | Maven             | 3.6+    |
| Java          | OpenJDK           | 17+     |
| Documentation | SpringDoc OpenAPI | 2.1.0   |
| Logging       | SLF4J + Logback   | -       |

## API Endpoints

### Base URL: `/api/v1/player-classes`

| Method | Endpoint     | Description                   | Request Body                      |
|--------|--------------|-------------------------------|-----------------------------------|
| POST   | `/`          | Create single player class    | PlayerClassRequestDto             |
| POST   | `/bulk`      | Bulk create player classes    | List&lt;PlayerClassRequestDto&gt; |
| GET    | `/{id}`      | Get player class by ID        | -                                 |
| GET    | `/`          | Get all player classes (flat) | -                                 |
| GET    | `/hierarchy` | Get hierarchical structure    | -                                 |

## Request/Response Examples

### Create Player Class

```json
POST /api/v1/player-classes
Content-Type: application/json

{
  "name": "Paladin",
  "color": "lightblue",
  "parentId": 1
}
```

**Response (201 Created):**

```json
{
  "id": 6,
  "name": "Paladin",
  "color": "lightblue",
  "parentId": 1
}
```

### Get Hierarchical Structure

```json
GET /api/v1/player-classes/hierarchy

[
  {
    "Name": "Warrior",
    "Color": "red",
    "Sub Classes": [
      {
        "Name": "Fighter",
        "Color": "blue"
      },
      {
        "Name": "Paladin",
        "Color": "lightblue"
      }
    ]
  }
]
```

### Sample Data Hierarchy

```
Warrior (red)
├── Fighter (blue)
├── Paladin (lightblue)
└── Ranger (lightgreen)

Wizard (green)
├── Mage (grey)
└── Specialist wizard (lightgrey)

Priest (white)
├── Cleric (red)
├── Druid (green)
└── Priest of specific mythos (white)

Rogue (yellow)
├── Thief (yellow)
│   └── Assassin (lightblue)
└── Bard (blue)
```

## Running the Application

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Build & Run

```bash
# Clean and build
mvn clean package

# Run the application
mvn spring-boot:run

```

### Access Points

- **API Base URL**: http://localhost:8080/api/v1/player-classes
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs
- **H2 Console**: http://localhost:8080/h2-console (if enabled)
    - JDBC URL: `jdbc:h2:mem:testdb`
    - Username: `sa`
    - Password: _(empty)_