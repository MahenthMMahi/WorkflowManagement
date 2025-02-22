# Puppa Transport Management System

## 🚀 Project Overview
The Puppa Transport Management System is a Spring Boot-based application designed to manage transport operations efficiently. It uses PostgreSQL as the primary database and Redis for token blacklisting (logout functionality). The project also integrates Swagger for API documentation and supports CORS for cross-origin requests.

---

## 📦 Project Setup

### 1. **Clone the repository**
```bash
$ https://github.com/Praveen1993912/puppaTm.git
```

### 2. **Environment setup**
Ensure you have the following installed:
- Java 17
- Maven
- Docker (optional, for containerized deployment)
- Redis
- PostgreSQL

---

## 🌿 Running the Application

### 1. **Start Redis server**
If Redis is installed locally, start the server:
```bash
$ redis-server
```
Or use Docker:
```bash
docker run --name redis -p 6379:6379 -d redis
```

### 2. **Configure PostgreSQL**
Ensure PostgreSQL is running and create the database:
```sql
CREATE DATABASE puppa;
CREATE USER puppa WITH PASSWORD 'root';
ALTER ROLE puppa SET client_encoding TO 'utf8';
ALTER ROLE puppa SET default_transaction_isolation TO 'read committed';
ALTER ROLE puppa SET timezone TO 'UTC';
GRANT ALL PRIVILEGES ON DATABASE puppa TO puppa;
```

---

## 🏃‍♀️ Running the Spring Boot App

To run the application locally:
```bash
mvn clean package
java -jar target/tm-0.0.1-SNAPSHOT.jar
```
The app should now be running on:
- Backend API: [http://localhost:8080](http://localhost:8080)

### **Swagger UI**
Swagger documentation can be accessed at:
- [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### **CORS Configuration**
The backend allows requests from the frontend at:
- [http://localhost:3000](http://localhost:3000)

---

## 🐋 Running with Docker

To build and run the app using Docker:
```bash
docker build -t puppa-transport-management .
docker run -p 8080:8080 puppa-transport-management
```
You can also use Docker Compose if you have a `docker-compose.yml` file.

---

## ✅ Testing API Endpoints
You can test API endpoints using tools like **Postman** or **curl**.

Example (GET all areas):
```bash
curl -X GET http://localhost:8080/api/areas
```

---

## 🔥 Troubleshooting

- **CORS errors:** Ensure the frontend is running at `localhost:3000` and the backend CORS config allows this origin.
- **Redis errors:** Verify Redis is running by testing the connection:
```bash
redis-cli ping
```
- **PostgreSQL errors:** Double-check the database credentials in `application.properties`.

---

## 📚 Additional Info

- **JWT Token:** Secret and token validity can be configured in `application.properties`.
- **Logging:** Debug logging is enabled for Hibernate and Spring Security.
- **Swagger:** Uses `springdoc-openapi` for auto-generating API docs.

---
