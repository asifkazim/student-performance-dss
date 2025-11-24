



-- Drop all views first (if they exist)
DROP VIEW IF EXISTS student_academic_overview;
DROP VIEW IF EXISTS student_academic_summary;
DROP VIEW IF EXISTS subject_performance_stats;

-- Create tables with proper data types
CREATE TABLE students (
                          id SERIAL PRIMARY KEY,
                          student_id VARCHAR(20) UNIQUE NOT NULL,
                          name VARCHAR(100) NOT NULL,
                          age INTEGER,
                          gender VARCHAR(10),
                          email VARCHAR(100),
                          phone VARCHAR(20),
                          address VARCHAR(200),
                          enrollment_date DATE,
                          class_section VARCHAR(50),
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE subjects (
                          id SERIAL PRIMARY KEY,
                          subject_code VARCHAR(20) UNIQUE NOT NULL,
                          subject_name VARCHAR(100) NOT NULL,
                          credits INTEGER,
                          department VARCHAR(100),
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE assessment_types (
                                  id SERIAL PRIMARY KEY,
                                  type_name VARCHAR(50) NOT NULL,
                                  weightage DECIMAL(5,2),
                                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE assessments (
                             id SERIAL PRIMARY KEY,
                             assessment_type_id INTEGER REFERENCES assessment_types(id),
                             subject_id INTEGER REFERENCES subjects(id),
                             title VARCHAR(200) NOT NULL,
                             max_marks DECIMAL(5,2),
                             weightage DECIMAL(5,2),
                             due_date DATE,
                             assigned_date DATE,
                             description TEXT,
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE student_assessments (
                                     id SERIAL PRIMARY KEY,
                                     student_id VARCHAR(20) REFERENCES students(student_id),
                                     assessment_id INTEGER REFERENCES assessments(id),
                                     marks_obtained DECIMAL(5,2),
                                     percentage DECIMAL(5,2),
                                     grade VARCHAR(5),
                                     submission_date TIMESTAMP,
                                     status VARCHAR(20) DEFAULT 'PENDING',
                                     feedback TEXT,
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     UNIQUE(student_id, assessment_id)
);

CREATE TABLE student_subject_performance (
                                             id SERIAL PRIMARY KEY,
                                             student_id VARCHAR(20) REFERENCES students(student_id),
                                             subject_id INTEGER REFERENCES subjects(id),
                                             semester VARCHAR(20),
                                             total_marks DECIMAL(5,2),
                                             percentage DECIMAL(5,2),
                                             grade VARCHAR(5),
                                             gpa DECIMAL(3,2),
                                             rank_in_subject INTEGER,
                                             attendance_rate DECIMAL(5,2),
                                             class_participation INTEGER,
                                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                             UNIQUE(student_id, subject_id, semester)
);

CREATE TABLE student_features (
                                  id SERIAL PRIMARY KEY,
                                  student_id VARCHAR(20) REFERENCES students(student_id),
                                  overall_average DECIMAL(5,2),
                                  average_exam_score DECIMAL(5,2),
                                  average_homework_score DECIMAL(5,2),
                                  assignment_completion_rate DECIMAL(5,2),
                                  quiz_average_score DECIMAL(5,2),
                                  project_average_score DECIMAL(5,2),
                                  study_time_weekly DECIMAL(4,2),
                                  overall_attendance_rate DECIMAL(5,2),
                                  average_class_participation INTEGER,
                                  library_visits_weekly INTEGER,
                                  late_submissions_count INTEGER,
                                  parent_education_level INTEGER,
                                  parent_support BOOLEAN,
                                  extracurricular_activities BOOLEAN,
                                  internet_access BOOLEAN,
                                  previous_academic_performance DECIMAL(5,2),
                                  family_income_level INTEGER,
                                  mental_health_score INTEGER,
                                  physical_activity_hours DECIMAL(4,2),
                                  sleep_hours DECIMAL(4,2),
                                  homework_on_time_rate DECIMAL(5,2),
                                  exam_preparation_time DECIMAL(4,2),
                                  group_study_hours DECIMAL(4,2),
                                  self_study_hours DECIMAL(4,2),
                                  online_learning_hours DECIMAL(4,2),
                                  feature_extracted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE performance_predictions (
                                         id SERIAL PRIMARY KEY,
                                         student_id VARCHAR(20) REFERENCES students(student_id),
                                         subject_id INTEGER REFERENCES subjects(id),
                                         semester VARCHAR(20),
                                         predicted_score DECIMAL(5,2),
                                         predicted_grade VARCHAR(5),
                                         confidence_level DECIMAL(5,4),
                                         risk_level VARCHAR(20),
                                         recommendations TEXT,
                                         prediction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ml_models (
                           id SERIAL PRIMARY KEY,
                           model_name VARCHAR(100) NOT NULL,
                           model_type VARCHAR(50) NOT NULL,
                           subject_id INTEGER REFERENCES subjects(id),
                           accuracy DECIMAL(5,4),
                           precision DECIMAL(5,4),
                           recall DECIMAL(5,4),
                           f1_score DECIMAL(5,4),
                           training_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           model_path VARCHAR(255),
                           is_active BOOLEAN DEFAULT FALSE
);

-- Create indexes for better performance
CREATE INDEX idx_student_features_student_id ON student_features(student_id);
CREATE INDEX idx_student_subject_performance_student_id ON student_subject_performance(student_id);
CREATE INDEX idx_student_subject_performance_subject_id ON student_subject_performance(subject_id);
CREATE INDEX idx_student_assessments_student_id ON student_assessments(student_id);
CREATE INDEX idx_student_assessments_assessment_id ON student_assessments(assessment_id);
CREATE INDEX idx_assessments_subject_id ON assessments(subject_id);
CREATE INDEX idx_assessments_type_id ON assessments(assessment_type_id);
CREATE INDEX idx_performance_predictions_student_id ON performance_predictions(student_id);
CREATE INDEX idx_ml_models_active ON ml_models(is_active);

-- Create views AFTER all tables are created
CREATE VIEW student_academic_overview AS
SELECT
    s.student_id,
    s.name,
    s.class_section,
    COUNT(DISTINCT ss.subject_id) as subjects_count,
    AVG(ss.percentage) as overall_average,
    MAX(ss.percentage) as best_subject_score,
    MIN(ss.percentage) as worst_subject_score,
    AVG(ss.attendance_rate) as overall_attendance,
    AVG(ss.class_participation) as avg_participation
FROM students s
         LEFT JOIN student_subject_performance ss ON s.student_id = ss.student_id
GROUP BY s.student_id, s.name, s.class_section;

CREATE VIEW subject_performance_stats AS
SELECT
    sub.subject_name,
    AVG(ss.percentage) as average_score,
    MAX(ss.percentage) as highest_score,
    MIN(ss.percentage) as lowest_score,
    COUNT(*) as student_count
FROM student_subject_performance ss
         JOIN subjects sub ON ss.subject_id = sub.id
GROUP BY sub.subject_name, sub.id;


