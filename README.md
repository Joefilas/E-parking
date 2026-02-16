# 🚗 eParking – Smart Parking System

## 📄 Overview
**eParking** is a full-stack parking reservation system designed to streamline urban mobility. It allows drivers to search, reserve, and pay for parking spaces through a secure, role-based platform. The system features dedicated dashboards for drivers, parking owners, and administrators.

---

## 🛠 Tech Stack
* **Frontend:** React.js, Tailwind CSS  
* **Backend:** Java 17, Spring Boot, Spring Security  
* **Database:** MySQL 8.0  
* **Payments:** PayPal REST API  
* **Authentication:** Google OAuth2 (OpenID Connect)

---

## 📁 Project Structure
```text
eparking/
├── backend/        # Spring Boot application
│   ├── src/
│   ├── .env        # Backend environment variables
│   └── pom.xml
├── frontend/       # React application
│   ├── src/
│   ├── .env        # Frontend environment variables
│   └── package.json
└── README.md
```

---

## 🔧 Setup & Configuration

### 1. Database Setup
Ensure MySQL is running and create the schema:

```sql
CREATE DATABASE eparking;
```

### 2. Environment Variables
You must configure the following `.env` files for the system to function correctly.

#### Backend (`backend/.env`):
```env
DB_URL=jdbc:mysql://localhost:3306/eparking
DB_USERNAME=your_username
DB_PASSWORD=your_password
GOOGLE_CLIENT_ID=your_google_id
GOOGLE_CLIENT_SECRET=your_google_secret
PAYPAL_CLIENT_ID=your_paypal_id
PAYPAL_CLIENT_SECRET=your_paypal_secret
```

#### Frontend (`frontend/.env`):
```env
REACT_APP_GOOGLE_MAPS_API_KEY=your_google_maps_key
REACT_APP_PAYPAL_CLIENT_ID=your_paypal_client_id
```

---

## 🚀 Running the Application

### Backend Execution
Navigate to the backend directory:

```bash
cd backend
```

Build and package the application using the Maven Wrapper:

```bash
./mvnw clean package
```

Run the generated JAR file:

```bash
java -jar target/eparking-0.0.1-SNAPSHOT.jar
```

### Frontend Execution
Navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm start
```

The application will be accessible at `http://localhost:3000`.

---

## 🧪 Testing & Quality Assurance
The backend utilises JUnit 5 and Mockito for service-layer validation.

To run the test suite:

```bash
cd backend
./mvnw test
```

Test reports can be found in the `target/surefire-reports` directory.

## 🔑 Obtaining API Credentials

### Google OAuth2
1. Go to: https://console.cloud.google.com/
2. Create a new project
3. Enable the Google Identity Services API
4. Create OAuth 2.0 Client Credentials
5. Add:
   - Authorized redirect URI: http://localhost:8080/login/oauth2/code/google
6. Copy the Client ID and Secret into backend/.env

### PayPal REST API
1. Visit: https://developer.paypal.com/
2. Create a developer account
3. Create a Sandbox App
4. Copy:
   - Client ID
   - Secret
5. Add them to backend/.env and frontend/.env

### Google Maps API
1. Visit: https://console.cloud.google.com/
2. Enable the Maps JavaScript API
3. Create an API Key
4. Add it to frontend/.env
