# Gestion des Surveillances de Séances d'Examens

This is a Spring Boot application for managing exam session surveillances. It provides REST APIs for managing calendars, wishes, assignments, and more.

## Features

- **Calendar Management**: Create and manage exam calendars
- **Wish Management**: Teachers can express wishes for surveillance sessions
- **Automatic Assignment**: Assign surveillants based on priorities
- **Packet-based load calculation**: Required surveillants per session follow the paquets × 1.5 rule
- **Secure transport ready**: Built-in HTTPS configuration to protect data in transit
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
3. (Optional but recommended) Generate a TLS keystore to serve the API over HTTPS:
   ```bash
   keytool -genkeypair -alias gestion-surveillance -keyalg RSA -keysize 2048 ^
     -storetype PKCS12 -keystore ./server/src/main/resources/keystore.p12 ^
     -validity 3650
   ```
   Then export the following environment variables before starting the server:
   ```bash
   set SERVER_SSL_ENABLED=true
   set SERVER_SSL_KEY_STORE=classpath:keystore.p12
   set SERVER_SSL_KEY_STORE_PASSWORD=<your_password>
   set SERVER_SSL_KEY_ALIAS=gestion-surveillance
   ```
4. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
5. The API will be available at `https://localhost:8443` when SSL is enabled, otherwise `http://localhost:8080`.

### Front-end configuration

Set the API base URL that the React client should call:

```bash
VITE_API_BASE_URL=https://localhost:8443/api
```

If HTTPS is disabled, use `http://localhost:8080/api` instead.

## Technologies Used

- Spring Boot 3.5.7
- Spring Data JPA
- MySQL
- Lombok
- Maven