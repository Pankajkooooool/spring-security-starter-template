# Book Management System

A comprehensive Spring Boot application for managing books, authors, and borrowing operations with JWT-based authentication and authorization.

## Features

- **JWT Authentication & Authorization**: Secure API endpoints with Bearer token authentication
- **User Management**: User registration and login with role-based access control (USER/ADMIN)
- **Book Management**: CRUD operations for books with search functionality
- **Author Management**: CRUD operations for authors
- **Borrowing System**: Complete borrowing workflow with limits and overdue tracking
- **Exception Handling**: Global exception handling with proper HTTP status codes
- **Comprehensive Testing**: Unit tests for services, repositories, and controllers

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Security**: Spring Security with JWT
- **Database**: H2 (in-memory for development)
- **ORM**: Spring Data JPA
- **Testing**: JUnit 5, Mockito
- **Build Tool**: Maven
- **Java Version**: 17

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Installation

1. Clone the repository
2. Navigate to the project directory
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

### Default Users

The application comes with pre-configured users:

- **Admin User**:
  - Username: `admin`
  - Password: `admin123`
  - Role: ADMIN

- **Regular User**:
  - Username: `user`
  - Password: `user123`
  - Role: USER

## API Endpoints

### Authentication

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "email": "user@example.com",
  "password": "password123"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin",
  "role": "ADMIN"
}
```

### Books

#### Get All Books
```http
GET /api/books
Authorization: Bearer {token}
```

#### Get Book by ID
```http
GET /api/books/{id}
Authorization: Bearer {token}
```

#### Search Books
```http
GET /api/books/search?query=java
Authorization: Bearer {token}
```

#### Get Available Books
```http
GET /api/books/available
Authorization: Bearer {token}
```

#### Create Book (Admin Only)
```http
POST /api/books
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "New Book",
  "isbn": "978-1234567890",
  "description": "Book description",
  "totalCopies": 5,
  "author": {
    "id": 1
  }
}
```

#### Update Book (Admin Only)
```http
PUT /api/books/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Updated Book",
  "isbn": "978-1234567890",
  "description": "Updated description",
  "totalCopies": 10,
  "author": {
    "id": 1
  }
}
```

#### Delete Book (Admin Only)
```http
DELETE /api/books/{id}
Authorization: Bearer {token}
```

### Authors

#### Get All Authors
```http
GET /api/authors
Authorization: Bearer {token}
```

#### Get Author by ID
```http
GET /api/authors/{id}
Authorization: Bearer {token}
```

#### Search Authors
```http
GET /api/authors/search?name=martin
Authorization: Bearer {token}
```

#### Create Author (Admin Only)
```http
POST /api/authors
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "New Author",
  "biography": "Author biography"
}
```

#### Update Author (Admin Only)
```http
PUT /api/authors/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Updated Author",
  "biography": "Updated biography"
}
```

#### Delete Author (Admin Only)
```http
DELETE /api/authors/{id}
Authorization: Bearer {token}
```

### Borrowings

#### Get My Borrowings
```http
GET /api/borrowings/my-borrowings
Authorization: Bearer {token}
```

#### Borrow Book
```http
POST /api/borrowings/borrow?bookId=1
Authorization: Bearer {token}
```

#### Return Book
```http
POST /api/borrowings/{borrowingId}/return
Authorization: Bearer {token}
```

#### Renew Borrowing
```http
POST /api/borrowings/{borrowingId}/renew?days=7
Authorization: Bearer {token}
```

#### Get All Borrowings (Admin Only)
```http
GET /api/borrowings
Authorization: Bearer {token}
```

#### Get Overdue Borrowings (Admin Only)
```http
GET /api/borrowings/overdue
Authorization: Bearer {token}
```

#### Update Overdue Status (Admin Only)
```http
POST /api/borrowings/update-overdue
Authorization: Bearer {token}
```

## Business Rules

### Borrowing Rules
- Users can borrow a maximum of 5 books simultaneously
- Users cannot borrow the same book twice while it's active
- Books must have available copies to be borrowed
- Default borrowing period is 14 days
- Borrowings can be renewed if they are active

### Security Rules
- All endpoints except authentication require JWT token
- Admin users can perform all operations
- Regular users can only access their own borrowings
- Book and author management is restricted to admin users

## Database Schema

### Users Table
- id (Primary Key)
- username (Unique)
- email (Unique)
- password (Encrypted)
- role (USER/ADMIN)

### Authors Table
- id (Primary Key)
- name
- biography

### Books Table
- id (Primary Key)
- title
- isbn (Unique)
- description
- total_copies
- available_copies
- author_id (Foreign Key)

### Borrowings Table
- id (Primary Key)
- user_id (Foreign Key)
- book_id (Foreign Key)
- borrowed_at
- due_date
- returned_at
- status (ACTIVE/RETURNED/OVERDUE)

## Testing

Run all tests:
```bash
mvn test
```

The application includes comprehensive tests for:
- Service layer (business logic)
- Repository layer (data access)
- Controller layer (API endpoints)

## H2 Database Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:bookdb`
- Username: `sa`
- Password: `password`

## Error Handling

The application provides comprehensive error handling with appropriate HTTP status codes:

- `400 Bad Request`: Validation errors, illegal state
- `401 Unauthorized`: Invalid credentials
- `403 Forbidden`: Access denied
- `404 Not Found`: Resource not found
- `409 Conflict`: Business rule violations (book not available, borrowing limit exceeded)
- `500 Internal Server Error`: Unexpected errors

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License.