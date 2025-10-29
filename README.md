# Gestion des Surveillances de Séances d'Examens

This is a Spring Boot application for managing exam session surveillances. It provides REST APIs for managing calendars, wishes, assignments, and more.

## Features

- **Calendar Management**: Create and manage exam calendars
- **Wish Management**: Teachers can express wishes for surveillance sessions
- **Automatic Assignment**: Assign surveillants based on priorities
- **CRUD Operations**: Full CRUD for all entities

## Architecture

The application follows a layered architecture:
- **Entities**: JPA entities representing the domain model
- **Repositories**: Data access layer using Spring Data JPA
- **Services**: Business logic layer
- **Controllers**: REST API endpoints
- **Validation**: Input validation and error handling

## API Endpoints

### CalendrierExamen
- `GET /api/calendriers` - Get all calendars
- `POST /api/calendriers` - Create a new calendar
- `PUT /api/calendriers/{id}` - Update a calendar
- `DELETE /api/calendriers/{id}` - Delete a calendar

### Voeu
- `GET /api/voeux` - Get all wishes
- `POST /api/voeux` - Create a new wish
- `PUT /api/voeux/{id}` - Update a wish
- `DELETE /api/voeux/{id}` - Delete a wish

### Surveillance
- `POST /api/surveillance/assign` - Assign surveillants automatically

### Enseignant
- `GET /api/enseignants` - Get all teachers
- `POST /api/enseignants` - Create a new teacher

### SeanceExamen
- `GET /api/seances` - Get all exam sessions
- `POST /api/seances` - Create a new exam session

## Database Configuration

The application uses MySQL database. Configure the connection in `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gestion_surveillance?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
```

## Running the Application

1. Ensure MySQL is running
2. Update database credentials in `application.properties`
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. The API will be available at `http://localhost:8080`

## Technologies Used

- Spring Boot 3.5.7
- Spring Data JPA
- MySQL
- Lombok
- Maven