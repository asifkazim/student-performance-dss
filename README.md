# Student Performance Decision Support System (DSS)

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen.svg)
![Python](https://img.shields.io/badge/Python-3.8+-blue.svg)
![FastAPI](https://img.shields.io/badge/FastAPI-0.100+-green.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-13+-blue.svg)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1.3-green.svg)

**An AI-powered Decision Support System for predicting and improving student academic performance using comprehensive analytics and machine learning.**

[Features](#-features) • [Installation](#-installation) • [Architecture](#-architecture) • [ML Models](#-machine-learning-models) • [API Documentation](#-api-endpoints) • [Usage Guide](#-usage-guide)

</div>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Key Features](#-key-features)
- [Architecture](#-architecture)
- [Machine Learning Models](#-machine-learning-models)
- [Technology Stack](#-technology-stack)
- [Prerequisites](#-prerequisites)
- [Installation](#-installation)
  - [Database Setup](#step-1-database-setup)
  - [Spring Boot Application](#step-2-spring-boot-application)
  - [Python ML Service](#step-3-python-ml-service)
- [Configuration](#-configuration)
- [Running the Application](#-running-the-application)
- [Project Structure](#-project-structure)
- [API Endpoints](#-api-endpoints)
- [Usage Guide](#-usage-guide)
- [Recent Changes](#-recent-changes)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🎯 Overview

The **Student Performance Decision Support System** is a comprehensive web application designed to help educational institutions predict, analyze, and improve student academic performance. The system leverages advanced machine learning algorithms provided by a Python FastAPI microservice to deliver actionable insights and predictions based on student data, academic history, and behavioral patterns.

### System Architecture

The application follows a **microservices architecture** with two main components:

1. **Spring Boot Application** (Port 8085): Main web application providing UI, student management, and business logic
2. **Python FastAPI ML Service** (Port 8000): Dedicated machine learning service handling all AI/ML operations

### Key Capabilities

- **5 Advanced ML Models**: Prediction, Classification, Clustering, Forecasting, and NLP Sentiment Analysis
- **Performance Prediction**: AI-powered predictions for student performance in various subjects
- **Risk Assessment**: Early identification of at-risk students with risk level classification
- **Comprehensive Analytics**: Detailed analytics and insights into student performance patterns
- **Assessment Tracking**: Complete tracking of exams, homework, quizzes, projects, and labs
- **Class Management**: Organize and manage students by class sections
- **Data Visualization**: Interactive charts and graphs for performance analysis
- **Student Clustering**: Group students into behavioral/performance clusters
- **Sentiment Analysis**: Analyze student feedback to understand emotional state

---

## ✨ Key Features

### 🎓 Student Management
- Add, view, edit, and manage student records
- Search and filter students by name, class, or other criteria
- View detailed student profiles with academic history
- Class-based organization (Class A, B, C)
- Student performance tracking across all subjects

### 📊 Performance Analytics
- Overall performance metrics and trends
- Subject-specific performance analysis
- Assessment type breakdown (Exams, Homework, Quizzes, Projects, Labs)
- Attendance and participation tracking
- Grade distribution visualization
- Class comparison analytics

### 🤖 Machine Learning Models (5 Types)

#### 1. **Prediction Model**
- Predicts future performance percentage and grade in specific subjects
- Provides personalized recommendations for improvement
- Subject-specific models for accurate predictions

#### 2. **Classification Model**
- Classifies pass/fail risk levels (LOW_RISK, MEDIUM_RISK, HIGH_RISK)
- Provides probability scores for pass/fail outcomes
- Early warning system for at-risk students

#### 3. **Clustering Model**
- Groups students into behavioral/performance clusters
- Identifies patterns in academic behavior
- Helps in targeted intervention strategies

#### 4. **Forecasting Model**
- Time-series forecasting of future semester performance
- Predicts performance for multiple future semesters
- Based on historical performance trends

#### 5. **NLP Sentiment Analysis**
- Analyzes student feedback sentiment (positive, neutral, negative)
- Provides sentiment scores and sample feedbacks
- Helps understand student emotional state and concerns

### 📈 Data Visualization
- Interactive performance charts using Chart.js
- Subject performance distribution
- Assessment type breakdowns
- Class comparison analytics
- Forecasting trend visualization

### 🔍 Advanced Features
- Real-time performance monitoring
- Service health monitoring
- Model training management
- Export capabilities
- Print-friendly views
- Responsive design for mobile and desktop
- Unified AI Analysis interface

---

## 🏗️ Architecture

### System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    Client Browser                             │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       │ HTTP/HTTPS
                       │
┌──────────────────────▼──────────────────────────────────────┐
│           Spring Boot Application (Port 8085)               │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Controllers (Web + REST)                           │  │
│  │  - HomeController                                    │  │
│  │  - StudentController                                 │  │
│  │  - PythonMLController                                │  │
│  │  - ApiController                                     │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Services                                            │  │
│  │  - StudentService                                     │  │
│  │  - PythonDssClient (HTTP Client)                     │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Data Layer (JPA/Hibernate)                         │  │
│  │  - Repositories                                      │  │
│  │  - Entities                                          │  │
│  └──────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       │ JDBC
                       │
┌──────────────────────▼──────────────────────────────────────┐
│              PostgreSQL Database                             │
│  - students, subjects, assessments, etc.                   │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│        Python FastAPI ML Service (Port 8000)                │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  FastAPI Endpoints                                    │  │
│  │  - /predict                                           │  │
│  │  - /classify                                          │  │
│  │  - /cluster                                            │  │
│  │  - /forecast                                           │  │
│  │  - /nlp-analyze                                        │  │
│  │  - /train-prediction                                   │  │
│  │  - /train-classification                               │  │
│  │  - /train-clustering                                   │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  ML Models (scikit-learn)                             │  │
│  │  - XGBoost (Prediction)                               │  │
│  │  - Random Forest (Classification)                     │  │
│  │  - K-Means (Clustering)                                │  │
│  │  - ARIMA/Prophet (Forecasting)                         │  │
│  │  - VADER (NLP Sentiment)                               │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Database Connection (psycopg2)                      │  │
│  └──────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       │ JDBC/psycopg2
                       │
                       ▼
              (Same PostgreSQL Database)
```

### Communication Flow

1. **User Request** → Spring Boot Controller
2. **Controller** → Calls StudentService or PythonDssClient
3. **PythonDssClient** → Makes HTTP REST call to Python FastAPI service
4. **Python Service** → Queries database, runs ML models, returns results
5. **Results** → Returned to Spring Boot, rendered in Thymeleaf templates

### Key Design Decisions

- **Microservices Architecture**: Separates ML logic from main application for scalability
- **RESTful Communication**: HTTP/REST between Spring Boot and Python service
- **Shared Database**: Both services connect to the same PostgreSQL database
- **Service Health Monitoring**: Built-in health checks for Python service
- **Error Handling**: Graceful degradation when ML service is unavailable
- **Model Training**: On-demand training through web interface

---

## 🤖 Machine Learning Models

### 1. Prediction Model

**Purpose**: Predicts a student's future performance percentage and grade in a specific subject.

**Algorithm**: XGBoost Regressor

**Input Features**:
- Student demographics (age, gender, class)
- Historical performance in the subject
- Study time and attendance
- Parent support indicators
- Previous assessment scores
- Overall academic performance

**Output**:
- `predicted_percentage`: Predicted performance percentage (0-100)
- `predicted_grade`: Predicted letter grade (A+, A, B+, B, C+, C, D, F)
- `recommendations`: List of personalized improvement recommendations

**Use Case**: Help teachers identify students who may need additional support before final exams.

**Training**: Train separate models for each subject using historical data.

---

### 2. Classification Model

**Purpose**: Classifies students into risk categories for pass/fail outcomes.

**Algorithm**: Random Forest Classifier

**Input Features**: Same as Prediction Model

**Output**:
- `prob_pass`: Probability of passing (0.0-1.0)
- `prob_fail`: Probability of failing (0.0-1.0)
- `risk_level`: One of:
  - `LOW_RISK`: High probability of passing (>70% pass probability)
  - `MEDIUM_RISK`: Moderate risk (50-70% pass probability)
  - `HIGH_RISK`: High risk of failing (<50% pass probability)

**Use Case**: Early intervention system to identify at-risk students who need immediate support.

**Training**: Train separate classifiers for each subject.

---

### 3. Clustering Model

**Purpose**: Groups students into behavioral/performance clusters based on academic patterns.

**Algorithm**: K-Means Clustering

**Input Features**:
- Overall academic performance
- Study habits
- Attendance patterns
- Assessment participation
- Performance consistency

**Output**:
- `cluster_id`: Cluster assignment (0, 1, 2, etc.)
- Cluster interpretation:
  - **Cluster 0**: High Performance Group - Excellent academic performance
  - **Cluster 1**: Average Performance Group - Moderate performance, may need support
  - **Cluster 2**: At-Risk Group - Needs intervention and additional support

**Use Case**: Identify groups of students with similar learning patterns for targeted teaching strategies.

**Training**: Single model trained on all students across all subjects.

---

### 4. Forecasting Model

**Purpose**: Time-series forecasting of future semester performance.

**Algorithm**: ARIMA/Prophet (Time-series forecasting)

**Input**: Historical semester-by-semester performance data for a student in a specific subject

**Output**:
- `forecasts`: List of forecast items, each containing:
  - `semester`: Future semester identifier (format: "YYYY-S", e.g., "2024-1")
  - `predicted_percentage`: Predicted performance for that semester
  - `predicted_grade`: Predicted grade for that semester

**Use Case**: Long-term academic planning and identifying students who may struggle in future semesters.

**Training**: Uses historical time-series data, no separate training required (uses historical patterns).

---

### 5. NLP Sentiment Analysis Model

**Purpose**: Analyzes sentiment of student feedback to understand emotional state and concerns.

**Algorithm**: VADER (Valence Aware Dictionary and sEntiment Reasoner)

**Input**: Student feedback text from assessments, surveys, or comments

**Output**:
- `sentiment_label`: Overall sentiment ("positive", "neutral", "negative")
- `sentiment_score`: Compound sentiment score (-1.0 to +1.0)
  - Positive: > 0.05
  - Neutral: -0.05 to 0.05
  - Negative: < -0.05
- `feedback_count`: Number of feedback entries analyzed
- `sample_feedbacks`: Sample feedback texts analyzed

**Use Case**: Understand student satisfaction, identify concerns, and improve teaching methods based on feedback.

**Training**: Pre-trained VADER model, no training required.

---

## 🛠 Technology Stack

### Backend (Spring Boot)
- **Java 17**: Core programming language
- **Spring Boot 3.5.7**: Application framework
- **Spring Data JPA**: Database abstraction layer
- **Spring Web**: RESTful web services
- **Thymeleaf 3.1.3**: Server-side templating engine
- **PostgreSQL**: Relational database
- **RestTemplate**: HTTP client for Python service communication

### ML Service (Python)
- **Python 3.8+**: Programming language
- **FastAPI**: Modern, fast web framework for building APIs
- **scikit-learn**: Machine learning library
- **XGBoost**: Gradient boosting framework for prediction
- **pandas**: Data manipulation and analysis
- **psycopg2**: PostgreSQL adapter for Python
- **nltk**: Natural language processing (for sentiment analysis)
- **joblib**: Model serialization and loading

### Frontend
- **Bootstrap 5.3.0**: CSS framework for responsive design
- **Chart.js 4.4.0**: Data visualization library
- **Font Awesome 6.4.0**: Icon library
- **Thymeleaf**: Server-side templating
- **JavaScript**: Client-side interactivity

### Build Tools
- **Maven**: Dependency management and build tool
- **Spring Boot Maven Plugin**: Application packaging
- **pip**: Python package manager

### Database
- **PostgreSQL 13+**: Relational database management system

---

## 📦 Prerequisites

Before you begin, ensure you have the following installed:

### Required Software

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

4. **Python 3.8 or higher**
   ```bash
   python --version
   # or
   python3 --version
   ```
   Download from: [Python Download](https://www.python.org/downloads/)

5. **pip** (Python package manager)
   ```bash
   pip --version
   # or
   pip3 --version
   ```

6. **Git** (for cloning the repository)
   ```bash
   git --version
   ```

### Optional but Recommended

- **IDE**: IntelliJ IDEA, Eclipse, or VS Code with Java extensions
- **PostgreSQL GUI Tool**: pgAdmin, DBeaver, or similar
- **Python IDE**: PyCharm, VS Code with Python extensions

---

## 🚀 Installation

### Step 1: Database Setup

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

### Step 2: Spring Boot Application

1. **Clone the Repository**

   ```bash
   git clone https://github.com/asifkazim/student-performance-dss.git
   cd student-performance-dss
   ```

2. **Configure Database Connection**

   Edit `src/main/resources/application.properties`:

   ```properties
   # Database Configuration
   spring.datasource.url=jdbc:postgresql://localhost:5432/student
   spring.datasource.username=your_postgres_username
   spring.datasource.password=your_postgres_password
   ```

   **Important**: Replace `your_postgres_username` and `your_postgres_password` with your actual PostgreSQL credentials.

3. **Configure Python ML Service URL** (if different from default)

   ```properties
   # Python FastAPI ML Service Configuration
   python.ml.service.url=http://localhost:8000
   python.ml.service.timeout.connect=5000
   python.ml.service.timeout.read=10000
   ```

4. **Build the Project**

   ```bash
   # Using Maven Wrapper (recommended)
   ./mvnw clean install
   
   # Or using system Maven
   mvn clean install
   ```

### Step 3: Python ML Service

1. **Navigate to ML Service Directory**

   ```bash
   cd ml-service
   ```

2. **Create Virtual Environment** (Recommended)

   ```bash
   # Create virtual environment
   python -m venv venv
   
   # Activate virtual environment
   # On Windows:
   venv\Scripts\activate
   # On Linux/Mac:
   source venv/bin/activate
   ```

3. **Install Dependencies**

   ```bash
   pip install -r requirements.txt
   ```

   This will install:
   - fastapi
   - uvicorn[standard]
   - pydantic
   - psycopg2-binary
   - pandas
   - scikit-learn
   - joblib
   - python-dotenv
   - nltk

4. **Download NLTK Data** (Required for NLP)

   ```bash
   python -c "import nltk; nltk.download('vader_lexicon')"
   ```

5. **Configure Database Connection**

   The Python service uses environment variables or defaults. You can:

   **Option A**: Set environment variables
   ```bash
   # On Windows (PowerShell)
   $env:DB_HOST="localhost"
   $env:DB_PORT="5432"
   $env:DB_NAME="student"
   $env:DB_USER="postgres"
   $env:DB_PASSWORD="123456789"
   
   # On Linux/Mac
   export DB_HOST=localhost
   export DB_PORT=5432
   export DB_NAME=student
   export DB_USER=postgres
   export DB_PASSWORD=123456789
   ```

   **Option B**: Edit `ml-service/app/config.py` directly

6. **Create Models Directory**

   ```bash
   # Ensure models directory exists
   mkdir -p ml-service/models
   ```

---

## ⚙️ Configuration

### Application Properties (`src/main/resources/application.properties`)

```properties
# Server Configuration
server.port=8085
spring.application.name=student-performance-dss

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/student
spring.datasource.username=postgres
spring.datasource.password=123456789
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=none
spring.jpa.properties.hibernate.format_sql=true

# Thymeleaf Configuration
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
spring.thymeleaf.mode=HTML
spring.thymeleaf.encoding=UTF-8
spring.thymeleaf.cache=false  # Set to true in production

# Python FastAPI ML Service Configuration
python.ml.service.url=http://localhost:8000
python.ml.service.timeout.connect=5000    # Connection timeout in milliseconds
python.ml.service.timeout.read=10000       # Read timeout in milliseconds

# Logging Configuration
logging.level.com.studentdss=INFO
logging.level.org.springframework.web=INFO
logging.level.org.hibernate=WARN

# Actuator
management.endpoints.web.exposure.include=health,info,metrics
```

### Python Service Configuration (`ml-service/app/config.py`)

The Python service can be configured via environment variables or by editing `config.py`:

```python
DB_HOST: str = os.getenv("DB_HOST", "localhost")
DB_PORT: int = int(os.getenv("DB_PORT", "5432"))
DB_NAME: str = os.getenv("DB_NAME", "student")
DB_USER: str = os.getenv("DB_USER", "postgres")
DB_PASSWORD: str = os.getenv("DB_PASSWORD", "123456789")
MODELS_DIR: str = os.getenv("MODELS_DIR", "models")
```

---

## 🏃 Running the Application

### Starting the Python ML Service

1. **Navigate to ML Service Directory**

   ```bash
   cd ml-service
   ```

2. **Activate Virtual Environment** (if using one)

   ```bash
   # On Windows:
   venv\Scripts\activate
   # On Linux/Mac:
   source venv/bin/activate
   ```

3. **Start the FastAPI Service**

   ```bash
   # Using uvicorn directly
   uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
   
   # Or using Python
   python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
   ```

   The service will start on `http://localhost:8000`

   **Note**: The `--reload` flag enables auto-reload on code changes (development only).

4. **Verify Service is Running**

   - Open browser: `http://localhost:8000/docs` (FastAPI automatic documentation)
   - Or check health: `http://localhost:8000/docs` (Swagger UI)

### Starting the Spring Boot Application

1. **Navigate to Project Root**

   ```bash
   cd student-performance-dss
   ```

2. **Run the Application**

   ```bash
   # Using Maven Wrapper
   ./mvnw spring-boot:run
   
   # Or using system Maven
   mvn spring-boot:run
   
   # Or run the JAR file directly (after building)
   java -jar target/student-performance-dss-0.0.1-SNAPSHOT.jar
   ```

   The application will start on `http://localhost:8085`

### Access the Application

Once both services are running:

- **Home Page**: http://localhost:8085
- **Students List**: http://localhost:8085/students
- **Analytics**: http://localhost:8085/analytics
- **AI Analysis**: http://localhost:8085/ml/analyze
- **Python ML Service Docs**: http://localhost:8000/docs

### Running in Production

1. **Build Spring Boot JAR**

   ```bash
   ./mvnw clean package
   ```

2. **Start Python Service** (use a process manager like systemd, supervisor, or PM2)

   ```bash
   # Example with nohup
   nohup uvicorn app.main:app --host 0.0.0.0 --port 8000 > ml-service.log 2>&1 &
   ```

3. **Start Spring Boot Application**

   ```bash
   java -jar target/student-performance-dss-0.0.1-SNAPSHOT.jar
   ```

---

## 📁 Project Structure

```
student-performance-dss/
│
├── src/main/
│   ├── java/pl/wsb/studentperformancedss/
│   │   ├── controller/              # Web and REST controllers
│   │   │   ├── HomeController.java          # Home page controller
│   │   │   ├── StudentController.java       # Student management
│   │   │   ├── PythonMLController.java      # AI Analysis page
│   │   │   ├── MLServiceController.java     # ML service status (redirects)
│   │   │   ├── MLController.java            # REST API for ML
│   │   │   └── ApiController.java           # General REST API
│   │   │
│   │   ├── model/                   # JPA entities
│   │   │   ├── Student.java
│   │   │   ├── Subject.java
│   │   │   ├── Assessment.java
│   │   │   ├── AssessmentType.java
│   │   │   ├── StudentAssessment.java
│   │   │   ├── StudentSubjectPerformance.java
│   │   │   ├── StudentFeatures.java
│   │   │   └── PerformancePrediction.java
│   │   │
│   │   ├── repository/              # Data access layer
│   │   │   ├── StudentRepository.java
│   │   │   ├── SubjectRepository.java
│   │   │   ├── AssessmentRepository.java
│   │   │   ├── AssessmentTypeRepository.java
│   │   │   ├── StudentAssessmentRepository.java
│   │   │   ├── StudentSubjectPerformanceRepository.java
│   │   │   └── StudentFeaturesRepository.java
│   │   │
│   │   ├── service/                 # Business logic
│   │   │   ├── StudentService.java          # Student operations
│   │   │   ├── PythonDssClient.java         # Python service HTTP client
│   │   │   ├── MLModelService.java           # Deprecated Java ML
│   │   │   └── MLServiceClient.java         # Legacy client
│   │   │
│   │   ├── dto/                     # Data transfer objects
│   │   │   ├── PredictionRequest.java
│   │   │   ├── PredictionResponse.java
│   │   │   ├── PythonPredictRequest.java
│   │   │   ├── PythonPredictResponse.java
│   │   │   ├── PythonClassificationResponse.java
│   │   │   ├── PythonClusterRequest.java
│   │   │   ├── PythonClusterResponse.java
│   │   │   ├── PythonForecastRequest.java
│   │   │   ├── PythonForecastResponse.java
│   │   │   ├── PythonForecastItem.java
│   │   │   ├── PythonNlpRequest.java
│   │   │   ├── PythonNlpResponse.java
│   │   │   ├── PythonErrorResponse.java
│   │   │   └── TrainingRequest.java
│   │   │
│   │   └── ml/                      # Legacy Java ML (deprecated)
│   │       └── MLModel.java
│   │
│   └── resources/
│       ├── application.properties    # Configuration
│       ├── templates/                # Thymeleaf templates
│       │   ├── layout.html                  # Main layout
│       │   ├── home.html                   # Dashboard
│       │   ├── analytics.html              # Analytics page
│       │   ├── students/
│       │   │   ├── list.html               # Student list
│       │   │   ├── add.html                # Add student
│       │   │   ├── view.html               # Student profile
│       │   │   ├── performance.html        # Performance view
│       │   │   └── prediction.html        # Prediction view
│       │   └── ml/
│       │       ├── analyze.html            # AI Analysis (unified)
│       │       ├── analyze-result.html     # Analysis results
│       │       ├── status.html              # Legacy status page
│       │       └── feature-importance.html # Feature importance
│       └── static/                   # Static resources (CSS, JS, images)
│
├── ml-service/                      # Python FastAPI ML Service
│   ├── app/
│   │   ├── __init__.py
│   │   ├── main.py                  # FastAPI application & endpoints
│   │   ├── ml_models.py             # ML model implementations
│   │   ├── db.py                    # Database connection utilities
│   │   └── config.py                # Configuration settings
│   ├── models/                      # Trained model files (.joblib)
│   │   ├── subject_1.joblib
│   │   ├── subject_2.joblib
│   │   ├── ...
│   │   └── students_cluster.joblib
│   ├── sql/
│   │   └── training_dataset.sql     # SQL for training data
│   └── requirements.txt             # Python dependencies
│
├── database/
│   ├── Database_Init.sql           # Database schema
│   └── sample_data.sql             # Sample data (100 students)
│
├── pom.xml                          # Maven configuration
├── mvnw                             # Maven wrapper (Unix)
├── mvnw.cmd                         # Maven wrapper (Windows)
├── README.md                        # This file
└── HELP.md                          # Additional help documentation
```

---

## 🔌 API Endpoints

### Spring Boot Application Endpoints

#### Student Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/students` | List all students |
| GET | `/students/{id}` | Get student by ID |
| GET | `/students/class/{classSection}` | Get students by class (A, B, C) |
| GET | `/students/search?query={name}` | Search students by name |
| GET | `/students/{studentId}/performance` | Get student performance data |
| GET | `/students/{studentId}/predict/{subjectCode}` | Generate performance prediction |
| GET | `/students/add` | Show add student form |
| POST | `/students/add` | Create new student |

#### Analytics

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/analytics` | View analytics dashboard |
| GET | `/api/analytics/class/{classSection}` | Get class analytics (JSON) |

#### AI Analysis (Unified ML Interface)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/ml/analyze` | Show AI Analysis page with service status |
| POST | `/ml/analyze` | Run ML analysis (all 5 model types) |
| POST | `/ml/train-prediction` | Train prediction models |
| POST | `/ml/train-classification` | Train classification models |
| POST | `/ml/train-clustering` | Train clustering model |
| GET | `/ml/status` | Redirects to `/ml/analyze` (backward compatibility) |

#### REST API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/ml/predict` | Generate prediction (JSON) |
| GET | `/api/ml/status` | Get ML service status (JSON) |

### Python FastAPI ML Service Endpoints

All endpoints are available at `http://localhost:8000`

| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|----------|
| POST | `/predict` | Predict performance | `{student_id, subject_id}` | `{student_id, subject_id, predicted_percentage, predicted_grade, recommendations[]}` |
| POST | `/classify` | Classify risk level | `{student_id, subject_id}` | `{student_id, subject_id, prob_pass, prob_fail, risk_level}` |
| POST | `/cluster` | Cluster student | `{student_id}` | `{student_id, cluster_id}` |
| POST | `/forecast` | Forecast future performance | `{student_id, subject_id, n_future}` | `{student_id, subject_id, forecasts[]}` |
| POST | `/nlp-analyze` | Analyze sentiment | `{student_id}` | `{student_id, sentiment_label, sentiment_score, feedback_count, sample_feedbacks[]}` |
| POST | `/train-prediction` | Train prediction models | `{}` | `{status, trained_models[]}` |
| POST | `/train-classification` | Train classification models | `{}` | `{status, trained_models[]}` |
| POST | `/train-clustering` | Train clustering model | `{}` | `{status, clustering_model}` |
| GET | `/docs` | Swagger UI documentation | - | HTML |

### Example API Calls

#### Prediction Request

```bash
curl -X POST "http://localhost:8000/predict" \
  -H "Content-Type: application/json" \
  -d '{
    "student_id": "S001",
    "subject_id": 1
  }'
```

**Response**:
```json
{
  "student_id": "S001",
  "subject_id": 1,
  "predicted_percentage": 85.5,
  "predicted_grade": "A",
  "recommendations": [
    "Continue maintaining current study habits",
    "Focus on advanced topics to excel further"
  ]
}
```

#### Classification Request

```bash
curl -X POST "http://localhost:8000/classify" \
  -H "Content-Type: application/json" \
  -d '{
    "student_id": "S001",
    "subject_id": 1
  }'
```

**Response**:
```json
{
  "student_id": "S001",
  "subject_id": 1,
  "prob_pass": 0.92,
  "prob_fail": 0.08,
  "risk_level": "LOW_RISK"
}
```

---

## 📖 Usage Guide

### Accessing the Application

1. **Start both services** (Python ML service and Spring Boot application)
2. **Open browser** and navigate to `http://localhost:8085`
3. **Verify service status** on the AI Analysis page

### Using AI Analysis Page

The unified **AI Analysis** page (`/ml/analyze`) provides:

1. **Service Status Indicator**: Shows if Python ML service is online/offline
2. **Model Selection**: Choose from 5 ML model types
3. **Analysis Form**: Enter student ID, subject (if needed), and run analysis
4. **Model Training**: Train models directly from the interface

#### Running an Analysis

1. Navigate to **AI Analysis** from the menu
2. Check service status (should show "ONLINE")
3. Select a model type:
   - **Prediction**: Requires student ID and subject
   - **Classification**: Requires student ID and subject
   - **Clustering**: Requires only student ID
   - **Forecasting**: Requires student ID, subject, and number of future semesters
   - **NLP**: Requires only student ID
4. Enter student ID (e.g., "S001")
5. Select subject if required
6. Click **Run Analysis**
7. View results on the results page

#### Training Models

1. Navigate to **AI Analysis** page
2. Scroll to **Model Training & Management** section
3. Click **Train Models** button for the desired model type:
   - **Prediction Models**: Trains models for all subjects
   - **Classification Models**: Trains classifiers for all subjects
   - **Clustering Model**: Trains single clustering model
4. Wait for training to complete (30-60 seconds)
5. Success message will appear when training is complete

### Student Management

#### Adding a Student

1. Navigate to **Students** → **Add Student**
2. Fill in student information:
   - Student ID (unique, e.g., "S001")
   - Name, Age, Gender
   - Contact information
   - Class section (A, B, or C)
3. Click **Save**

#### Viewing Student Performance

1. Go to **Students** list
2. Click on a student's **View** button
3. View student profile with:
   - Basic information
   - Student cluster assignment (if clustering model is trained)
   - NLP sentiment analysis (if available)
4. Click **View Performance** to see:
   - Overall average
   - Subject-wise performance
   - Classification risk levels for each subject
   - Assessment history
   - Performance charts

#### Generating Predictions

1. Navigate to a student's performance page
2. Click **Predict** button for a specific subject
3. View prediction page with:
   - Predicted percentage and grade
   - Classification risk analysis
   - Future semester forecasts
   - Personalized recommendations

### Analytics Dashboard

1. Navigate to **Analytics** from the main menu
2. View:
   - Overall statistics (total students, average scores)
   - Subject performance trends
   - Class comparisons
   - Performance distribution charts

### Filtering by Class

1. Use the **Filter by Class** dropdown in the Students page
2. Or click **Quick Classes** in the sidebar (Class A, B, C)
3. View students filtered by class section

---

## 🔄 Recent Changes

### Version 2.0 - Python ML Service Integration

#### Major Updates

1. **Python FastAPI ML Service Integration**
   - Replaced Java-based ML implementation with Python microservice
   - All 5 ML models now run on Python FastAPI service
   - Improved model accuracy and performance
   - Better scalability and maintainability

2. **Unified AI Analysis Interface**
   - Consolidated "AI Analysis" and "ML Service" pages into one unified interface
   - Added real-time service status monitoring
   - Integrated model training management
   - Improved UI with better organization and visual design

3. **Enhanced ML Models**
   - **Prediction Model**: XGBoost-based performance prediction
   - **Classification Model**: Risk level classification (LOW/MEDIUM/HIGH_RISK)
   - **Clustering Model**: Student behavioral clustering
   - **Forecasting Model**: Time-series future performance forecasting
   - **NLP Model**: Sentiment analysis of student feedback

4. **Improved Error Handling**
   - Graceful degradation when ML service is unavailable
   - Model training status indicators
   - User-friendly error messages
   - Timeout configuration for service calls

5. **Service Health Monitoring**
   - Built-in health check for Python ML service
   - Visual status indicators (online/offline)
   - Service URL display
   - Automatic status updates

#### Technical Changes

- **Removed**: Java-based ML model implementation (`MLModel.java`, `MLModelService.java`)
- **Added**: `PythonDssClient.java` - HTTP client for Python service
- **Added**: Python FastAPI service with 5 ML model endpoints
- **Updated**: All controllers to use Python service instead of Java ML
- **Updated**: DTOs for Python service responses
- **Enhanced**: Student pages with clustering and NLP analysis
- **Improved**: Error handling and timeout management

#### UI/UX Improvements

- Unified AI Analysis page with service status
- Better visual organization of ML model information
- Improved model training interface
- Enhanced student profile with cluster and sentiment information
- Better error messages and user feedback
- Responsive design improvements

#### Configuration Updates

- Added Python ML service URL configuration
- Added timeout settings for service calls
- Updated application properties with new settings

---
## 🤝 Contributing

We welcome contributions! Please follow these steps:

1. **Fork the repository**
2. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **Make your changes**
   - Follow code style guidelines
   - Add comments for complex logic
   - Write unit tests for new features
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

- **Java**: Follow Java naming conventions, use meaningful variable names
- **Python**: Follow PEP 8 style guide
- **Comments**: Add comments for complex logic and algorithms
- **Tests**: Write unit tests for new features
- **Documentation**: Update documentation as needed

### Areas for Contribution

- Additional ML models or algorithms
- Performance optimizations
- UI/UX improvements
- Documentation enhancements
- Bug fixes
- Test coverage improvements

---

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 👥 Authors

- **Asif Kazim** - *Initial work and development* - [@asifkazim](https://github.com/asifkazim)

---

## 🙏 Acknowledgments

- **Spring Boot** team for the excellent framework
- **FastAPI** team for the modern Python web framework
- **PostgreSQL** community
- **scikit-learn** and **XGBoost** teams for ML libraries
- All open-source contributors whose libraries made this project possible

---

## 📞 Contact & Support

- **Repository**: [https://github.com/asifkazim/student-performance-dss](https://github.com/asifkazim/student-performance-dss)
- **Issues**: [GitHub Issues](https://github.com/asifkazim/student-performance-dss/issues)
- **Documentation**: See `HELP.md` for additional help
- **FastAPI Docs**: `http://localhost:8000/docs` (when service is running)

---

## 📚 Additional Resources

### Learning Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [FastAPI Documentation](https://fastapi.tiangolo.com/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [scikit-learn Documentation](https://scikit-learn.org/stable/)
- [XGBoost Documentation](https://xgboost.readthedocs.io/)

### Related Projects

- [Student Performance Prediction](https://github.com/example/student-prediction)
- [Educational Analytics Platform](https://github.com/example/edu-analytics)

---

<div align="center">

**Made with ❤️ for better education**

⭐ Star this repo if you find it helpful!

**Version 2.0** - Python ML Service Integration

</div>
