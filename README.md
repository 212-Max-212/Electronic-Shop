# Electronic Shop

**University Project**

An electronic shop application developed as a university project. 
It consists of a JavaFX desktop client, a Spring Boot REST API and a PostgreSQL database.

## Technologies

- Java 21
- JavaFX
- Spring Boot
- REST API
- JDBC
- PostgreSQL
- Docker and Docker Compose
- Maven

## Architecture

The application uses a three-tier architecture:

- **Client:** JavaFX desktop application responsible for the user interface.
- **Server:** Spring Boot REST API that handles application logic and communication with the database.
- **Database:** PostgreSQL for persistent data storage.

The client communicates with the server through HTTP requests. The server accesses the database using JDBC.

## Features

- Product catalogue with search, filtering and sorting
- Product details, specifications and images
- Product reviews and ratings
- Shopping cart and order management
- User registration and authentication
- User accounts and order history
- Administration of products, categories, brands, stock and orders

## Database

The PostgreSQL database stores information about:

- Users and their roles
- Products, brands and categories
- Product images and specifications
- Reviews and ratings
- Shopping carts and cart items
- Orders and order items
- Order statuses

## Running the Application

### Start the containers:
---

```
docker compose up --build -d
```

### Start the JavaFX client
---

```
Windows:
.\mvnw.cmd javafx:run

Linux:
chmod +x mvnw
./mvnw javafx:run
```

### Stop the containers
---

```
docker compose down
```

## Requirements

- Java 21
- Docker
- Docker Compose

### Start the server and database
---

Create a `.env` file in the project root:

```env
DB_NAME=electronic_shop
DB_USER=shop_user
DB_PASSWORD=shop_password
```

## Authors

- Maksym Demydov
- Denys Yakubets
