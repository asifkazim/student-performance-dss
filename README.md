# Student Performance Decision Support System (DSS)

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-13+-blue.svg)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1.3-green.svg)

**An AI-powered Decision Support System for predicting and improving student academic performance using comprehensive analytics and machine learning.**

[Features](#-features) • [Installation](#-installation) • [Usage](#-usage) • [Documentation](#-documentation)

</div>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [Technology Stack](#-technology-stack)
- [Prerequisites](#-prerequisites)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [Database Setup](#-database-setup)
- [Running the Application](#-running-the-application)
- [Project Structure](#-project-structure)
- [API Endpoints](#-api-endpoints)
- [Usage Guide](#-usage-guide)
- [Troubleshooting](#-troubleshooting)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🎯 Overview

The **Student Performance Decision Support System** is a comprehensive web application designed to help educational institutions predict, analyze, and improve student academic performance. The system leverages machine learning algorithms to provide actionable insights and predictions based on student data, academic history, and behavioral patterns.

### Key Capabilities

- **Performance Prediction**: AI-powered predictions for student performance in various subjects
- **Risk Assessment**: Early identification of at-risk students
- **Comprehensive Analytics**: Detailed analytics and insights into student performance patterns
- **Assessment Tracking**: Complete tracking of exams, homework, quizzes, projects, and labs
- **Class Management**: Organize and manage students by class sections
- **Data Visualization**: Interactive charts and graphs for performance analysis

---

## ✨ Features

### 🎓 Student Management
- Add, view, edit, and manage student records
- Search and filter students by name, class, or other criteria
- View detailed student profiles with academic history
- Class-based organization (Class A, B, C)

### 📊 Performance Analytics
- Overall performance metrics and trends
- Subject-specific performance analysis
- Assessment type breakdown (Exams, Homework, Quizzes, Projects, Labs)
- Attendance and participation tracking
- Grade distribution visualization

### 🤖 Machine Learning Predictions
- **Performance Prediction**: Predict future performance in specific subjects
- **Risk Classification**: Identify students at risk of underperforming
- **Grade Prediction**: Forecast final grades based on current performance
- **Subject-Specific Models**: Specialized ML models for different subjects (Math, Science, English, etc.)

### 📈 Data Visualization
- Interactive performance charts
- Subject performance distribution
- Assessment type breakdowns
- Class comparison analytics

### 🔍 Advanced Features
- Real-time performance monitoring
- Export capabilities
- Print-friendly views
- Responsive design for mobile and desktop

---

## 🛠 Technology Stack

### Backend
- **Java 17**: Core programming language
- **Spring Boot 3.5.7**: Application framework
- **Spring Data JPA**: Database abstraction layer
- **PostgreSQL**: Relational database
- **Apache Commons Math**: Mathematical operations for ML

### Frontend
- **Thymeleaf 3.1.3**: Server-side templating engine
- **Bootstrap 5.3.0**: CSS framework
- **Chart.js 4.4.0**: Data visualization
- **Font Awesome 6.4.0**: Icons

### Build Tools
- **Maven**: Dependency management and build tool
- **Spring Boot Maven Plugin**: Application packaging

---

## 📦 Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK) 17 or higher**
   ```bash
   java -version
   ```
   Download from: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)

2. **Maven 3.6+**
   ```bash
   mvn -version
   ```
   Download from: [Maven Download](https://maven.apache.org/download.cgi)

3. **PostgreSQL 13 or higher**
   ```bash
   psql --version
   ```
   Download from: [PostgreSQL Download](https://www.postgresql.org/download/)

4. **Git** (for cloning the repository)
   ```bash
   git --version
   ```

5. **IDE** (Optional but recommended)
   - IntelliJ IDEA
   - Eclipse
   - VS Code with Java extensions

---

## 🚀 Installation

### Step 1: Clone the Repository

```bash
git clone https://github.com/asifkazim/student-performance-dss.git
cd student-performance-dss
```

### Step 2: Database Setup

1. **Create PostgreSQL Database**

   ```sql
   -- Connect to PostgreSQL
   psql -U postgres
   
   -- Create database
   CREATE DATABASE student;
   
   -- Exit psql
   \q
   ```

2. **Initialize Database Schema**

   ```bash
   # Navigate to database directory
   cd database
   
   # Run the initialization script
   psql -U postgres -d student -f Database_Init.sql
   ```

3. **Load Sample Data** (Optional but recommended for testing)

   ```bash
   # Load sample data with 100 students
   psql -U postgres -d student -f sample_data.sql
   ```

### Step 3: Configure Application

1. **Edit `src/main/resources/application.properties`**

   Update the database connection details:

   ```properties
   # Database Configuration
   spring.datasource.url=jdbc:postgresql://localhost:5432/student
   spring.datasource.username=your_postgres_username
   spring.datasource.password=your_postgres_password
   ```

   **Important**: Replace `your_postgres_username` and `your_postgres_password` with your actual PostgreSQL credentials.

2. **Verify Server Port** (default is 8085)

   ```properties
   server.port=8085
   ```

   You can change this if port 8085 is already in use.

### Step 4: Build the Project

```bash
# Using Maven Wrapper (recommended)
./mvnw clean install

# Or using system Maven
mvn clean install
```

### Step 5: Run the Application

```bash
# Using Maven Wrapper
./mvnw spring-boot:run

# Or using system Maven
mvn spring-boot:run

# Or run the JAR file directly
java -jar target/student-performance-dss-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8085`

---

## ⚙️ Configuration

### Application Properties

Key configuration options in `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8085

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/student
spring.datasource.username=postgres
spring.datasource.password=123456789

# JPA Configuration
spring.jpa.hibernate.ddl-auto=none
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

# Thymeleaf Configuration
spring.thymeleaf.cache=false  # Set to true in production
```

### Environment Variables (Optional)

For production, consider using environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/student
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_password
```

---

## 🗄️ Database Setup

### Database Schema

The system uses the following main tables:

- **students**: Student personal information
- **subjects**: Available subjects/courses
- **assessment_types**: Types of assessments (Exam, Homework, Quiz, Project, Lab)
- **assessments**: Individual assessment records
- **student_assessments**: Student performance on assessments
- **student_subject_performance**: Overall subject performance
- **student_features**: ML features and behavioral metrics

### Sample Data

The `database/sample_data.sql` file includes:
- 100 sample students across 3 classes (A, B, C)
- 8 subjects (Mathematics, English, Science, History, Computer Science, Physics, Chemistry, Biology)
- 5 assessment types
- Complete performance records and assessments

### Database Scripts Location

- **Schema**: `database/Database_Init.sql`
- **Sample Data**: `database/sample_data.sql`

---

## 🏃 Running the Application

### Development Mode

```bash
# Start the application
./mvnw spring-boot:run

# Or with hot reload (if using IDE)
# Just run the main class: StudentPerformanceDssApplication
```

### Production Mode

```bash
# Build JAR
./mvnw clean package

# Run JAR
java -jar target/student-performance-dss-0.0.1-SNAPSHOT.jar
```

### Access the Application

Once running, open your browser and navigate to:

- **Home Page**: http://localhost:8085
- **Students List**: http://localhost:8085/students
- **Analytics**: http://localhost:8085/analytics
- **ML Service Status**: http://localhost:8085/ml/status

---

## 📁 Project Structure

```
student-performance-dss/
│
├── src/main/
│   ├── java/pl/wsb/studentperformancedss/
│   │   ├── controller/          # REST and Web controllers
│   │   │   ├── ApiController.java
│   │   │   ├── HomeController.java
│   │   │   ├── MLController.java
│   │   │   ├── StudentController.java
│   │   │   └── MLServiceController.java
│   │   ├── model/              # JPA entities
│   │   │   ├── Student.java
│   │   │   ├── Subject.java
│   │   │   ├── Assessment.java
│   │   │   ├── StudentFeatures.java
│   │   │   └── ...
│   │   ├── repository/         # Data access layer
│   │   │   ├── StudentRepository.java
│   │   │   ├── SubjectRepository.java
│   │   │   └── ...
│   │   ├── service/            # Business logic
│   │   │   ├── StudentService.java
│   │   │   ├── MLModelService.java
│   │   │   └── MLServiceClient.java
│   │   ├── dto/                # Data transfer objects
│   │   │   ├── PredictionRequest.java
│   │   │   └── PredictionResponse.java
│   │   └── ml/                 # ML model implementation
│   │       └── MLModel.java
│   │
│   └── resources/
│       ├── application.properties    # Configuration
│       ├── templates/                # Thymeleaf templates
│       │   ├── layout.html
│       │   ├── home.html
│       │   ├── students/
│       │   │   ├── list.html
│       │   │   ├── view.html
│       │   │   ├── performance.html
│       │   │   └── prediction.html
│       │   └── ml/
│       │       ├── status.html
│       │       └── feature-importance.html
│       └── static/                  # Static resources (CSS, JS, images)
│
├── database/
│   ├── Database_Init.sql        # Database schema
│   └── sample_data.sql         # Sample data
│
├── pom.xml                     # Maven configuration
├── mvnw                        # Maven wrapper (Unix)
├── mvnw.cmd                    # Maven wrapper (Windows)
└── README.md                   # This file
```

---

## 🔌 API Endpoints

### Student Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/students` | List all students |
| GET | `/students/{id}` | Get student by ID |
| GET | `/students/class/{classSection}` | Get students by class |
| GET | `/students/search?query={name}` | Search students |
| GET | `/students/{studentId}/performance` | Get student performance |
| POST | `/students/add` | Add new student |

### Performance & Predictions

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/students/{studentId}/predict/{subjectCode}` | Generate performance prediction |
| GET | `/analytics` | View analytics dashboard |
| GET | `/api/analytics/class/{classSection}` | Get class analytics (JSON) |

### ML Service

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/ml/status` | ML service status |
| POST | `/api/ml/predict` | Generate ML prediction |
| GET | `/api/ml/feature-importance` | View feature importance |

---

## 📖 Usage Guide

### Adding a Student

1. Navigate to **Students** → **Add New Student**
2. Fill in student information:
   - Student ID (unique)
   - Name, Age, Gender
   - Contact information
   - Class section (A, B, or C)
3. Click **Save**

### Viewing Student Performance

1. Go to **Students** list
2. Click on a student's **View Performance** button
3. View:
   - Overall average
   - Subject-wise performance
   - Assessment history
   - Performance charts

### Generating Predictions

1. Navigate to a student's performance page
2. Click **Generate Prediction** dropdown
3. Select a subject (Mathematics, Science, English, etc.)
4. View predicted performance with confidence level

### Filtering by Class

1. Use the **Filter by Class** dropdown in the Students page
2. Or click **Quick Classes** in the sidebar
3. View students filtered by Class A, B, or C

### Analytics Dashboard

1. Navigate to **Analytics** from the main menu
2. View:
   - Overall statistics
   - Subject performance trends
   - Class comparisons
   - Risk assessment metrics

---

## 🐛 Troubleshooting

### Common Issues

#### 1. Database Connection Error

**Error**: `Connection refused` or `Authentication failed`

**Solution**:
- Verify PostgreSQL is running: `pg_isready` or `sudo systemctl status postgresql`
- Check credentials in `application.properties`
- Ensure database `student` exists: `psql -U postgres -l`
- Verify PostgreSQL is listening on port 5432

#### 2. Port Already in Use

**Error**: `Port 8085 is already in use`

**Solution**:
- Change port in `application.properties`: `server.port=8086`
- Or stop the process using port 8085:
  ```bash
  # Windows
  netstat -ano | findstr :8085
  taskkill /PID <PID> /F
  
  # Linux/Mac
  lsof -ti:8085 | xargs kill -9
  ```

#### 3. Schema Not Found

**Error**: `relation "students" does not exist`

**Solution**:
- Run the database initialization script:
  ```bash
  psql -U postgres -d student -f database/Database_Init.sql
  ```

#### 4. Template Parsing Error

**Error**: `TemplateInputException` or parsing errors

**Solution**:
- Clear Thymeleaf cache: Set `spring.thymeleaf.cache=false` in `application.properties`
- Restart the application
- Check for syntax errors in template files

#### 5. Maven Build Fails

**Error**: `Could not resolve dependencies`

**Solution**:
- Update Maven: `./mvnw clean install -U`
- Check internet connection
- Verify Maven settings.xml configuration

### Getting Help

If you encounter issues not listed here:

1. Check the application logs in the console
2. Review the `HELP.md` file in the project root
3. Check existing issues in the GitHub repository
4. Create a new issue with:
   - Error message
   - Steps to reproduce
   - Environment details (OS, Java version, etc.)

---

## 🤝 Contributing

We welcome contributions! Please follow these steps:

1. **Fork the repository**
2. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **Make your changes**
4. **Commit with descriptive messages**
   ```bash
   git commit -m "Add: Description of your changes"
   ```
5. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```
6. **Create a Pull Request**

### Code Style Guidelines

- Follow Java naming conventions
- Add comments for complex logic
- Write unit tests for new features
- Update documentation as needed

---

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 👥 Authors

- **Asif Kazim** - *Initial work* - [@asifkazim](https://github.com/asifkazim)

---

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- PostgreSQL community
- All open-source contributors whose libraries made this project possible

---

## 📞 Contact & Support

- **Repository**: [https://github.com/asifkazim/student-performance-dss](https://github.com/asifkazim/student-performance-dss)
- **Issues**: [GitHub Issues](https://github.com/asifkazim/student-performance-dss/issues)
- **Documentation**: See `HELP.md` for additional help

---

<div align="center">

**Made with ❤️ for better education**

⭐ Star this repo if you find it helpful!

</div>

