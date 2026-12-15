# 🛍️ RupnixHub – Full-Stack E-Commerce Platform

### A Full-Stack Online Shopping Application Built with React, Spring Boot & MySQL

<p align="center">
  <strong>Turning ideas into functional web applications.</strong>
</p>

<p align="center">
  <a href="https://rupnixhub-frontend.onrender.com">🌐 Live Demo</a> •
  <a href="https://github.com/Rupa-Myneni/RupnixHub">💻 GitHub Repository</a>
</p>

---

## 📌 About the Project

**RupnixHub** is a full-stack e-commerce web application developed to provide customers with a convenient online shopping experience and administrators with an interface to manage products and customer orders.

The project demonstrates the integration of a modern React frontend with a Java Spring Boot backend, RESTful APIs, database management, authentication, and cloud deployment.

I developed this project to gain practical experience in full-stack web development and understand how real-world web applications are designed, developed, connected, and deployed.

---

## 🚀 Live Application

**Visit RupnixHub:**  
https://rupnixhub-frontend.onrender.com

**Backend:**  
https://rupnixhub-backend.onrender.com

**GitHub Source Code:**  
https://github.com/Rupa-Myneni/RupnixHub

*Note: The application is hosted on Render. The first request after a period of inactivity may take some time while the backend starts.*

---

## ✨ Key Features

### 👤 Customer Module

- Customer registration and login.
- Secure authentication using JWT.
- Browse available products.
- Add products to the shopping cart.
- Manage shopping cart items.
- Place orders.
- View personal order information.

### 🛠️ Admin Module

- Dedicated administrator login.
- Product management.
- View customer orders.
- Access customer information.
- View individual order details.
- View ordered products and quantities.
- View order totals.

### 🔐 Authentication & Security

- Spring Security integration.
- JWT-based authentication.
- Role-based access control.
- Separate customer and administrator permissions.
- Backend API security.

---

## 🧰 Technology Stack

| Category | Technologies |
|---|---|
| Frontend | React.js, JavaScript, HTML5, CSS3 |
| Frontend Tooling | Vite, npm |
| Backend | Java 21, Spring Boot |
| Security | Spring Security, JWT |
| API | RESTful APIs |
| Database | TiDB Cloud (MySQL compatible) |
| Build Tool | Maven |
| Version Control | Git, GitHub |
| Deployment | Render |

---

## 🏗️ Application Architecture

RupnixHub follows a frontend-backend architecture.

```text
          CUSTOMER / ADMIN
                 |
                 |
                 v
        REACT FRONTEND
             (Vite)
                 |
                 |
          REST API REQUESTS
                 |
                 v
        SPRING BOOT BACKEND
                 |
        -------------------
        |        |        |
        v        v        v
     Security  Services  Controllers
       (JWT)              |
                          |
                          v
                     Repositories
                          |
                          v
                    TiDB DATABASE
                      (MySQL)
```

### How the Application Works

1. Customers and administrators interact with the React frontend.
2. The frontend communicates with the backend through REST APIs.
3. Spring Boot handles business logic and API requests.
4. Spring Security and JWT handle authentication and authorization.
5. The backend communicates with the database through repository components.
6. The frontend displays the response to the user.

---

## 📂 Project Structure

```text
RupnixHub/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/ecommerce/
│   │   │   │       ├── controller/
│   │   │   │       ├── service/
│   │   │   │       ├── repository/
│   │   │   │       ├── security/
│   │   │   │       └── ...
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── pages/
│   │   ├── components/
│   │   └── ...
│   ├── public/
│   ├── package.json
│   └── vite.config.js
│
└── README.md
```

---

## ⚙️ Running the Project Locally

Follow these steps to run RupnixHub on your local machine.

### Prerequisites

Make sure you have installed:

- Java 21
- Node.js and npm
- Git
- MySQL-compatible database access

### 1. Clone the Repository

```bash
git clone https://github.com/Rupa-Myneni/RupnixHub.git
```

Navigate into the project:

```bash
cd RupnixHub
```

### 2. Configure the Backend

Navigate to the backend directory:

```bash
cd backend
```

Configure the required database connection and application environment variables.

Keep database passwords and JWT secrets outside the source code.

### 3. Run the Backend

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs on its configured local port.

### 4. Run the Frontend

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Open the local frontend URL displayed in your terminal, usually:

```text
http://localhost:5173
```

---

## 🗄️ Database

RupnixHub uses TiDB Cloud with MySQL compatibility.

The database manages application information such as:

- Users
- Products
- Shopping cart items
- Orders
- Order items

Database credentials are configured separately and should never be committed to GitHub.

---

## ☁️ Deployment

The application is deployed using Render.

| Component | Deployment |
|---|---|
| Frontend | Render Static Site |
| Backend | Render Web Service |
| Database | TiDB Cloud |

This deployment setup demonstrates the separation of frontend hosting, backend services, and database infrastructure.

---

## 🧠 Technical Skills Demonstrated

Through this project, I gained practical experience with:

- Full-stack web application development.
- React component-based development.
- Java and Spring Boot.
- REST API development and integration.
- Authentication and authorization.
- JWT implementation.
- Database connectivity and management.
- Git and GitHub version control.
- Cloud deployment using Render.
- Debugging and troubleshooting frontend-backend integration issues.

---

## 🔮 Future Enhancements

The project is actively being improved.

Planned enhancements include:

- Order status management.
- Online payment gateway integration.
- Advanced product search and filtering.
- Improved responsive design.
- Additional customer and administrator features.
- More comprehensive automated testing.

---

## 👩‍💻 About the Developer

**Rupa Myneni**

Aspiring Software Developer | Full-Stack Development Enthusiast

I am a fresher passionate about software development and building practical applications.

RupnixHub is one of my hands-on projects, where I explored frontend development, backend engineering, database integration, authentication, and application deployment.

I enjoy learning new technologies, solving problems, and turning ideas into working software.

### Connect With Me

- GitHub: https://github.com/Rupa-Myneni

---

## ⭐ Thank You for Visiting!

Thank you for taking the time to explore RupnixHub.

Feedback, suggestions, and opportunities to learn and collaborate are always welcome.

**Built with curiosity, dedication, and a passion for learning.**
