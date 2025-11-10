# Quick Start Guide - FinTrust

## 🚀 Quick Start (3 steps)

### Option 1: Using Docker (Recommended)

```bash
# Start all services
docker-compose up -d

# Stop all services
docker-compose down
```

Access:
- Frontend: http://localhost:5173
- Backend: http://localhost:8080  
- Swagger: http://localhost:8080/swagger-ui.html

### Option 2: Local Development

#### Step 1: Setup Database

Start MySQL and create database:
```sql
CREATE DATABASE IF NOT EXISTS fintrust;
```

#### Step 2: Start Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs on: http://localhost:8080

#### Step 3: Start Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on: http://localhost:5173

## 🔑 Default Credentials

You need to register a new account or create test accounts via API.

### Test Admin Account (Create via SQL)
```sql
INSERT INTO users (username, email, password, role, created_at, updated_at)
VALUES ('admin', 'admin@fintrust.com', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'ADMIN', NOW(), NOW());

INSERT INTO admins (username, email, user_id, created_at)
VALUES ('admin', 'admin@fintrust.com', 1, NOW());
```
Password: `admin123`

### Register Customer
Use the registration form at http://localhost:5173/register

## 📝 API Testing

### Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "email": "john@example.com",
    "password": "password123",
    "name": "John Doe",
    "phone": "1234567890",
    "address": "123 Main St"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "password123"
  }'
```

## 🛠️ Development Commands

### Backend
```bash
cd backend

# Run tests
mvn test

# Build JAR
mvn clean package

# Run application
mvn spring-boot:run
```

### Frontend
```bash
cd frontend

# Install dependencies
npm install

# Development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

## 🐳 Docker Commands

```bash
# Build and start all services
docker-compose up -d --build

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Remove volumes (clean slate)
docker-compose down -v
```

## 📦 Project Features

✅ User authentication (JWT)  
✅ Role-based access (Customer/Admin)  
✅ Account management  
✅ Transactions (Deposit/Withdraw/Transfer)  
✅ Beneficiary management  
✅ Admin dashboard  
✅ Responsive UI with Tailwind  
✅ API documentation (Swagger)  
✅ Docker deployment ready  

## 🔧 Troubleshooting

### Port already in use
```bash
# Check what's using port 8080
netstat -ano | findstr :8080

# Check what's using port 5173
netstat -ano | findstr :5173
```

### Database connection failed
- Ensure MySQL is running on port 3306
- Check database credentials in `backend/src/main/resources/application.yml`

### Frontend can't connect to backend
- Verify backend is running on http://localhost:8080
- Check CORS configuration in SecurityConfig.java

## 📚 Additional Resources

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev)
- [Tailwind CSS](https://tailwindcss.com)

---

Happy coding! 🚀
