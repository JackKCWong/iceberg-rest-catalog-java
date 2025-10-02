# Iceberg REST Catalog

A simple implementation of the Apache Iceberg REST Catalog API using Java 17, Spring Boot, and PostgreSQL.

## Features

- Implements key Iceberg REST Catalog endpoints
- Uses PostgreSQL with Hive metastore schema for persistence
- Minimal external dependencies
- Java 17 + Spring Boot 3.2
- Configuration via application.yml

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL database with Hive metastore schema

## Database Setup

1. Create a PostgreSQL database:
```sql
CREATE DATABASE hive;
```

2. Load the Hive metastore schema:
```bash
psql -h localhost -U your_username -d hive -f hive-schema-3.1.0.postgres.sql
```

3. Update the database configuration in `src/main/resources/application.yml`:
```yaml
iceberg:
  catalog:
    jdbc-url: jdbc:postgresql://localhost:5432/hive
    username: your_username
    password: your_password
```

## Running the Application

1. Build the project:
```bash
mvn clean install
```

2. Run the application:
```bash
mvn spring-boot:run
```

The application will start on port 8181.

## API Endpoints

The following Iceberg REST Catalog endpoints are implemented:

### Configuration
- `GET /v1/config` - Get catalog configuration

### Namespaces
- `GET /v1/namespaces` - List all namespaces
- `POST /v1/namespaces` - Create a namespace
- `GET /v1/namespaces/{namespace}` - Get namespace details
- `DELETE /v1/namespaces/{namespace}` - Drop a namespace
- `POST /v1/namespaces/{namespace}/properties` - Update namespace properties

### Tables
- `GET /v1/namespaces/{namespace}/tables` - List tables in namespace
- `GET /v1/namespaces/{namespace}/tables/{table}` - Load table metadata
- `POST /v1/namespaces/{namespace}/tables/{table}` - Create table
- `DELETE /v1/namespaces/{namespace}/tables/{table}` - Drop table
- `POST /v1/tables/rename` - Rename table

## Example Usage

### Get catalog configuration
```bash
curl -X GET http://localhost:8181/v1/config
```

### Create a namespace
```bash
curl -X POST http://localhost:8181/v1/namespaces \
  -H "Content-Type: application/json" \
  -d '{"name": "my_namespace", "properties": {"location": "/tmp/my_namespace"}}'
```

### List namespaces
```bash
curl -X GET http://localhost:8181/v1/namespaces
```

### Create a table
```bash
curl -X POST http://localhost:8181/v1/namespaces/my_namespace/tables/my_table \
  -H "Content-Type: application/json" \
  -d '{
    "name": "my_table",
    "location": "/tmp/my_namespace/my_table",
    "properties": {
      "format": "iceberg",
      "owner": "user1"
    }
  }'
```

### List tables in a namespace
```bash
curl -X GET http://localhost:8181/v1/namespaces/my_namespace/tables
```

## Project Structure

```
src/main/java/com/example/iceberg/
├── IcebergRestCatalogApplication.java  # Main application class
├── config/
│   └── DatabaseConfig.java             # Database configuration
├── controller/
│   └── CatalogController.java          # REST endpoints
├── model/
│   ├── CatalogConfig.java              # Configuration model
│   ├── Namespace.java                  # Namespace model
│   └── TableMetadata.java              # Table metadata model
└── service/
    └── CatalogService.java             # Business logic
```

## Testing

The project includes comprehensive unit and integration tests using an in-memory H2 database.

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test classes
mvn test -Dtest=CatalogServiceTest
mvn test -Dtest=CatalogControllerTest
mvn test -Dtest=IntegrationTestDemo

# Run tests using the test runner script
chmod +x test-runner.sh
./test-runner.sh
```

### Test Features

- **In-Memory Database**: Uses H2 database for fast, isolated testing
- **Test Data Factory**: Provides utility methods for creating test data
- **Comprehensive Coverage**: Tests all major functionality including:
  - Namespace operations (CRUD)
  - Table operations (CRUD)
  - Configuration endpoints
  - Error handling
  - Complex workflows

### Test Structure

```
src/test/java/com/example/iceberg/
├── TestBase.java                    # Base test class with database setup
├── TestDataFactory.java            # Factory for creating test data
├── IntegrationTestDemo.java        # Integration test examples
├── service/
│   └── CatalogServiceTest.java     # Service layer unit tests
└── controller/
    └── CatalogControllerTest.java  # Controller integration tests
```

## Notes

- This is a minimal implementation intended for demonstration and development
- The service uses the Hive metastore database schema for compatibility
- Tests use H2 in-memory database for fast, isolated testing
- Authentication and authorization are not implemented in this version
- Error handling can be enhanced for production use
- The implementation focuses on the core endpoints required for basic Iceberg operations
- All tests pass with comprehensive coverage of the API endpoints