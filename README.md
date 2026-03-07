# 🎬 Streaming Vidéo en Microservices avec API REST

Application backend de streaming vidéo composée de microservices avec API REST.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Gateway Service (:8080)                   │
│                  Point d'entrée unique API                   │
└─────────────┬──────────────────────────┬────────────────────┘
              │                          │
   ┌──────────▼──────────┐    ┌──────────▼──────────┐
   │  Video Service      │    │  User Service        │
   │     (:8081)         │    │     (:8082)          │
   │  ┌──────────────┐   │    │  ┌──────────────┐   │
   │  │  PostgreSQL  │   │    │  │  PostgreSQL  │   │
   │  │  video_db    │   │    │  │  user_db     │   │
   │  └──────────────┘   │    │  └──────────────┘   │
   └──────────────────────┘    └──────────────────────┘
              │                          │
   ┌──────────▼──────────────────────────▼────────────┐
   │            Discovery Service (Eureka :8761)       │
   └──────────────────────┬───────────────────────────┘
              │
   ┌──────────▼──────────┐
   │  Config Service     │
   │     (:8888)         │
   │  ┌──────────────┐   │
   │  │  config-repo │   │
   │  │  (Git)       │   │
   │  └──────────────┘   │
   └──────────────────────┘
```

## Technologies

| Technologie | Usage |
|---|---|
| **Spring Boot 4.0.3** | Framework principal |
| **Spring Cloud 2025.1.0** | Eureka, Config, Gateway |
| **Spring Data JPA** | Accès aux données |
| **OpenFeign** | Communication inter-services |
| **PostgreSQL 15** | Base de données |
| **Docker & Docker Compose** | Conteneurisation |
| **Lombok** | Réduction du boilerplate |
| **JUnit 5 & Mockito** | Tests unitaires |

## Services

### 1. Discovery Service (Eureka) — Port 8761
Service de découverte permettant l'enregistrement et la résolution des services.

### 2. Config Service — Port 8888
Configuration centralisée via un repository Git local (`config-repo/`).

### 3. Gateway Service — Port 8080
Point d'entrée unique API avec routage vers les microservices via Eureka.

### 4. Video Service — Port 8081
Gestion CRUD des contenus vidéo.

### 5. User Service — Port 8082
Gestion des utilisateurs, watchlist, historique et statistiques de visionnage.
Communication avec video-service via OpenFeign.

## Entités

### Video
| Champ | Type |
|---|---|
| id | Long |
| title | String |
| description | String |
| thumbnailUrl | String |
| trailerUrl | String (YouTube embed) |
| duration | Integer |
| releaseYear | Integer |
| type | Enum: FILM, SERIE |
| category | Enum: ACTION, COMEDIE, DRAME, SCIENCE_FICTION, THRILLER, HORREUR |
| rating | Double |
| director | String |
| cast | String |

### User
| Champ | Type |
|---|---|
| id | Long |
| username | String (unique) |
| email | String (unique) |
| password | String |

### Watchlist
| Champ | Type |
|---|---|
| id | Long |
| userId | Long |
| videoId | Long |
| addedAt | LocalDateTime |

### WatchHistory
| Champ | Type |
|---|---|
| id | Long |
| userId | Long |
| videoId | Long |
| watchedAt | LocalDateTime |
| progressTime | Integer |
| completed | Boolean |

## API Endpoints

### Video Service (`/api/videos`)

| Méthode | Endpoint | Description |
|---|---|---|
| `POST` | `/api/videos` | Créer une vidéo |
| `GET` | `/api/videos` | Lister toutes les vidéos |
| `GET` | `/api/videos/{id}` | Obtenir une vidéo par ID |
| `PUT` | `/api/videos/{id}` | Mettre à jour une vidéo |
| `DELETE` | `/api/videos/{id}` | Supprimer une vidéo |
| `GET` | `/api/videos/type/{type}` | Filtrer par type |
| `GET` | `/api/videos/category/{category}` | Filtrer par catégorie |
| `GET` | `/api/videos/search?title=...` | Recherche par titre |

### User Service (`/api/users`)

| Méthode | Endpoint | Description |
|---|---|---|
| `POST` | `/api/users` | Créer un utilisateur |
| `GET` | `/api/users` | Lister tous les utilisateurs |
| `GET` | `/api/users/{id}` | Obtenir un utilisateur par ID |
| `PUT` | `/api/users/{id}` | Mettre à jour un utilisateur |
| `DELETE` | `/api/users/{id}` | Supprimer un utilisateur |

### Watchlist (`/api/watchlist`)

| Méthode | Endpoint | Description |
|---|---|---|
| `POST` | `/api/watchlist?userId=X&videoId=Y` | Ajouter à la watchlist |
| `DELETE` | `/api/watchlist?userId=X&videoId=Y` | Retirer de la watchlist |
| `GET` | `/api/watchlist/{userId}` | Consulter la watchlist |

### Historique (`/api/history`)

| Méthode | Endpoint | Description |
|---|---|---|
| `POST` | `/api/history` | Enregistrer un visionnage |
| `GET` | `/api/history/{userId}` | Consulter l'historique |

### Statistiques (`/api/stats`)

| Méthode | Endpoint | Description |
|---|---|---|
| `GET` | `/api/stats/{userId}` | Statistiques de visionnage |

## Démarrage

### Avec Docker Compose

```bash
# Lancer tous les services
docker-compose up --build

# Vérifier Eureka Dashboard
# http://localhost:8761
```

### En local (sans Docker)

```bash
# 1. Démarrer discovery-service
cd discovery-service && ./mvnw spring-boot:run

# 2. Démarrer config-service
cd config-service && ./mvnw spring-boot:run

# 3. Démarrer gateway-service
cd gateway-service && ./mvnw spring-boot:run

# 4. Démarrer video-service (PostgreSQL requis)
cd video-service && ./mvnw spring-boot:run

# 5. Démarrer user-service (PostgreSQL requis)
cd user-service && ./mvnw spring-boot:run
```

### Tests

```bash
# Tests unitaires video-service
cd video-service && ./mvnw test

# Tests unitaires user-service
cd user-service && ./mvnw test
```

## Exemples de requêtes (Postman/curl)

### Créer une vidéo
```json
POST http://localhost:8080/api/videos
Content-Type: application/json

{
    "title": "Inception",
    "description": "A mind-bending thriller by Christopher Nolan",
    "thumbnailUrl": "https://example.com/inception.jpg",
    "trailerUrl": "https://www.youtube.com/embed/YoHD9XEInc0",
    "duration": 148,
    "releaseYear": 2010,
    "type": "FILM",
    "category": "SCIENCE_FICTION",
    "rating": 8.8,
    "director": "Christopher Nolan",
    "cast": "Leonardo DiCaprio, Tom Hardy, Joseph Gordon-Levitt"
}
```

### Créer un utilisateur
```json
POST http://localhost:8080/api/users
Content-Type: application/json

{
    "username": "cinephile01",
    "email": "cinephile@example.com",
    "password": "password123"
}
```

### Ajouter à la watchlist
```
POST http://localhost:8080/api/watchlist?userId=1&videoId=1
```

### Enregistrer un visionnage
```json
POST http://localhost:8080/api/history
Content-Type: application/json

{
    "userId": 1,
    "videoId": 1,
    "progressTime": 90,
    "completed": true
}
```

### Consulter les statistiques
```
GET http://localhost:8080/api/stats/1
```

## Structure du projet

```
microservice/
├── config-repo/              # Fichiers de configuration YAML (repo Git)
├── config-service/           # Configuration centralisée
├── discovery-service/        # Eureka Server
├── gateway-service/          # Spring Cloud Gateway
├── video-service/            # Gestion des vidéos
│   └── src/main/java/com/backend/video_service/
│       ├── controller/       # REST Controllers
│       ├── dto/              # Data Transfer Objects
│       ├── entity/           # JPA Entities
│       ├── enums/            # VideoType, VideoCategory
│       ├── exception/        # Exception handling
│       ├── mapper/           # Entity ↔ DTO mappers
│       ├── repository/       # Spring Data JPA
│       └── service/          # Business logic
├── user-service/             # Gestion des utilisateurs
│   └── src/main/java/com/backend/user_service/
│       ├── client/           # OpenFeign (VideoClient)
│       ├── controller/       # REST Controllers
│       ├── dto/              # Data Transfer Objects
│       ├── entity/           # JPA Entities
│       ├── exception/        # Exception handling
│       ├── mapper/           # Entity ↔ DTO mappers
│       ├── repository/       # Spring Data JPA
│       └── service/          # Business logic
├── docker-compose.yml        # Orchestration Docker
└── README.md
```

## Design Patterns

- **Repository Pattern** — Spring Data JPA repositories
- **DTO Pattern** — Séparation entre entités et objets de transfert
- **Mapper Pattern** — Conversion Entity ↔ DTO
- **Service Layer** — Interface + Implémentation
- **API Gateway** — Point d'entrée unique
- **Service Discovery** — Eureka
- **Centralized Configuration** — Spring Cloud Config
