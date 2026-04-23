# ExpenseTracker

A comprehensive RESTful API application for tracking personal or organizational expenses, built with Spring Boot and PostgreSQL.

## 📋 Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Project Structure](#project-structure)
- [API Endpoints](#api-endpoints)

## ✨ Features

- **User Management**: Create, read, update, and delete user accounts
- **User Profiles**: Manage detailed user profile information
- **Expense Tracking**: Record and manage expenses with detailed information
- **Category Management**: Organize expenses into customizable categories
- **Tag System**: Add multiple tags to expenses for better organization
- **RESTful API**: Well-structured REST endpoints with proper HTTP methods
- **Input Validation**: Comprehensive request validation using Jakarta Bean Validation
- **Exception Handling**: Global exception handling with meaningful error responses
- **API Documentation**: Interactive Swagger/OpenAPI documentation
- **Health Check**: Application health monitoring endpoint

## 🛠️ Tech Stack

- **Java**: 17
- **Spring Boot**: 4.0.5
- **Spring Data JPA**: Database interaction and ORM
- **Spring Web**: RESTful web services
- **Spring Validation**: Request validation
- **PostgreSQL**: Relational database
- **Lombok**: Reduce boilerplate code
- **Springdoc OpenAPI**: API documentation (Swagger UI)
- **Spring Dotenv**: Environment variables management from .env file
- **Maven**: Build and dependency management

## 📦 Prerequisites

Before running this application, ensure you have the following installed:

- **Java Development Kit (JDK)**: Version 17 or higher
- **Maven**: Version 3.6+ (or use the included Maven Wrapper)
- **PostgreSQL**: Version 12+ 
- **Git**: For version control

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd ExpenseTracker
```

### 2. Set Up PostgreSQL Database

Create a new PostgreSQL database:

```sql
CREATE DATABASE expense_tracker;
```

### 3. Configure Application Properties

**Option 1: Using Environment Variables (Recommended)**

1. Update your `.env` file in the project root with your actual credentials:

```env
DB_URL=jdbc:postgresql://localhost:5432/expense_tracker
DB_USERNAME=your_actual_username
DB_PASSWORD=your_actual_password
SERVER_PORT=8080
```

2. Update `src/main/resources/application.properties` to use environment variables:

```properties
# Server Configuration
server.port=${SERVER_PORT:8080}

# Database Configuration
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=${HIBERNATE_DDL_AUTO:update}
spring.jpa.show-sql=${SHOW_SQL:true}
spring.jpa.properties.hibernate.dialect=${HIBERNATE_DIALECT}
spring.jpa.properties.hibernate.format_sql=true

# Logging Configuration
logging.level.com.ExpenseTracker=${LOG_LEVEL_APP:DEBUG}
logging.level.org.springframework.web=${LOG_LEVEL_WEB:INFO}
```

**Option 2: Direct Configuration (Not Recommended for Production)**

Create an `application.properties` file in `src/main/resources/`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/expense_tracker
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.format_sql=true

# Logging Configuration
logging.level.com.ExpenseTracker=DEBUG
logging.level.org.springframework.web=INFO
```

### 4. Build the Project

Using Maven:
```bash
mvn clean install
```

Or using Maven Wrapper:
```bash
# On Windows
mvnw.cmd clean install

# On Linux/Mac
./mvnw clean install
```

## ⚙️ Configuration

### Environment Variables

The application uses the `spring-dotenv` library to load environment variables from a `.env` file. This keeps sensitive information secure and separate from your code.

**Setup:**
1. A `.env` file has been created in the project root
2. Update the values in `.env` with your actual credentials
3. The `.env` file is automatically excluded from Git (never commit it!)
4. Use `.env.example` as a template for required variables

**Available Variables:**
- `DB_URL`: Database connection URL
- `DB_USERNAME`: PostgreSQL username
- `DB_PASSWORD`: PostgreSQL password  
- `SERVER_PORT`: Application port (default: 8080)
- `HIBERNATE_DDL_AUTO`: Schema management strategy
- `SHOW_SQL`: Show SQL queries in logs
- `HIBERNATE_DIALECT`: Hibernate dialect for PostgreSQL
- `LOG_LEVEL_APP`: Application logging level
- `LOG_LEVEL_WEB`: Spring Web logging level

### Database Configuration

Update the following in your `.env` file based on your PostgreSQL setup:

```env
DB_URL=jdbc:postgresql://localhost:5432/expense_tracker
DB_USERNAME=your_actual_username
DB_PASSWORD=your_actual_password
```

### Hibernate DDL Mode

The `spring.jpa.hibernate.ddl-auto` property can be set to:
- `update`: Updates the schema (recommended for development)
- `create`: Drops and recreates the schema on startup
- `create-drop`: Creates schema on startup, drops on shutdown
- `validate`: Validates the schema, makes no changes
- `none`: Disables DDL handling

## 🏃 Running the Application

### Using Maven

```bash
mvn spring-boot:run
```

### Using Maven Wrapper

```bash
# On Windows
mvnw.cmd spring-boot:run

# On Linux/Mac
./mvnw spring-boot:run
```

### Using Java

```bash
java -jar target/ExpenseTracker-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080` (or the port specified in your configuration).

## 📚 API Documentation

Once the application is running, you can access the interactive API documentation:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs

The Swagger UI provides an interactive interface to explore and test all API endpoints.

## 📁 Project Structure

```
ExpenseTracker/
├── src/
│   ├── main/
│   │   ├── java/com/ExpenseTracker/
│   │   │   ├── controller/          # REST Controllers
│   │   │   │   ├── ExpenseController.java
│   │   │   │   ├── ExpenseCategoryController.java
│   │   │   │   ├── TagController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── UserProfileController.java
│   │   │   │   └── HealthController.java
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   │   ├── ExpenseRequestDTO.java
│   │   │   │   ├── ExpenseResponseDTO.java
│   │   │   │   └── ...
│   │   │   ├── entity/              # JPA Entities
│   │   │   │   ├── Expense.java
│   │   │   │   ├── ExpenseCategory.java
│   │   │   │   ├── Tag.java
│   │   │   │   ├── User.java
│   │   │   │   └── UserProfile.java
│   │   │   ├── exception/           # Exception Handling
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── DuplicateResourceException.java
│   │   │   │   └── ErrorResponse.java
│   │   │   ├── repository/          # JPA Repositories
│   │   │   │   ├── ExpenseRepository.java
│   │   │   │   ├── ExpenseCategoryRepository.java
│   │   │   │   ├── TagRepository.java
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── UserProfileRepository.java
│   │   │   ├── service/             # Service Layer
│   │   │   │   ├── impl/            # Service Implementations
│   │   │   │   │   ├── ExpenseServiceImpl.java
│   │   │   │   │   ├── ExpenseCategoryServiceImpl.java
│   │   │   │   │   ├── TagServiceImpl.java
│   │   │   │   │   ├── UserServiceImpl.java
│   │   │   │   │   └── UserProfileServiceImpl.java
│   │   │   │   ├── ExpenseService.java
│   │   │   │   ├── ExpenseCategoryService.java
│   │   │   │   ├── TagService.java
│   │   │   │   ├── UserService.java
│   │   │   │   └── UserProfileService.java
│   │   │   └── ExpenseTrackerApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/
│   │       └── templates/
│   └── test/
│       └── java/com/ExpenseTracker/
│           └── ExpenseTrackerApplicationTests.java
├── pom.xml
├── README.md
├── .env                         # Environment variables (DO NOT COMMIT)
├── .env.example                 # Template for environment variables
├── .gitignore                   # Git ignore rules
└── application.properties.template  # Template for Spring Boot configuration
```

### Key Files

- **`.env`**: Contains actual environment variables (excluded from Git)
- **`.env.example`**: Template showing required environment variables (committed to Git)
- **`application.properties.template`**: Complete configuration template using environment variables
- **`application.properties`**: Spring Boot configuration in `src/main/resources/`

## 🔗 API Endpoints

### Health Check
- `GET /api/health` - Check application health status

### User Management
- `POST /api/users` - Create a new user
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### User Profile Management
- `POST /api/user-profiles` - Create a user profile
- `GET /api/user-profiles` - Get all user profiles
- `GET /api/user-profiles/{id}` - Get user profile by ID
- `PUT /api/user-profiles/{id}` - Update user profile
- `DELETE /api/user-profiles/{id}` - Delete user profile

### Expense Category Management
- `POST /api/expense-categories` - Create a new category
- `GET /api/expense-categories` - Get all categories
- `GET /api/expense-categories/{id}` - Get category by ID
- `PUT /api/expense-categories/{id}` - Update category
- `DELETE /api/expense-categories/{id}` - Delete category

### Tag Management
- `POST /api/tags` - Create a new tag
- `GET /api/tags` - Get all tags
- `GET /api/tags/{id}` - Get tag by ID
- `PUT /api/tags/{id}` - Update tag
- `DELETE /api/tags/{id}` - Delete tag

### Expense Management
- `POST /api/expenses` - Create a new expense
- `GET /api/expenses` - Get all expenses
- `GET /api/expenses/{id}` - Get expense by ID
- `PUT /api/expenses/{id}` - Update expense
- `DELETE /api/expenses/{id}` - Delete expense
- `GET /api/expenses/user/{userId}` - Get expenses by user
- `GET /api/expenses/category/{categoryId}` - Get expenses by category
- `POST /api/expenses/{expenseId}/tags/{tagId}` - Add tag to expense
- `DELETE /api/expenses/{expenseId}/tags/{tagId}` - Remove tag from expense

## 🧪 Testing

Run tests using Maven:

```bash
mvn test
```

Or using Maven Wrapper:

```bash
# On Windows
mvnw.cmd test

# On Linux/Mac
./mvnw test
```

## 🔒 Security

### Environment Variables
- **Never commit `.env`** file to version control
- The `.env` file is automatically excluded via `.gitignore`
- Use `.env.example` to document required variables
- For production, use platform-specific secret management services

### Best Practices
- Rotate database passwords regularly
- Use strong passwords for database access
- Enable SSL/TLS for database connections in production
- Implement proper authentication and authorization
- Keep dependencies up to date

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Verify PostgreSQL is running
   - Check database credentials in `application.properties`
   - Ensure the database exists

2. **Port Already in Use**
   - Change the port in `application.properties`: `server.port=8081`
   - Or stop the service using port 8080

3. **Build Failures**
   - Ensure Java 17+ is installed: `java -version`
   - Clear Maven cache: `mvn clean`
   - Delete `target/` folder and rebuild

## 📝 License

This project is available for educational and personal use.

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Contact

For questions or support, please open an issue in the repository.

---

**Built with ❤️ using Spring Boot**
