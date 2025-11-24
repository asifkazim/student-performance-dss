-- ============================================================================
-- STUDENT PERFORMANCE DSS - SAMPLE DATA
-- ============================================================================
-- This script populates the database with comprehensive sample data
-- for ML model training and testing
-- ============================================================================

-- Clean existing data (if any)
TRUNCATE TABLE student_assessments CASCADE;
TRUNCATE TABLE assessments CASCADE;
TRUNCATE TABLE assessment_types CASCADE;
TRUNCATE TABLE student_features CASCADE;
TRUNCATE TABLE student_subject_performance CASCADE;
TRUNCATE TABLE subjects CASCADE;
TRUNCATE TABLE students CASCADE;

-- Reset sequences
ALTER SEQUENCE students_id_seq RESTART WITH 1;
ALTER SEQUENCE subjects_id_seq RESTART WITH 1;
ALTER SEQUENCE assessment_types_id_seq RESTART WITH 1;
ALTER SEQUENCE assessments_id_seq RESTART WITH 1;
ALTER SEQUENCE student_assessments_id_seq RESTART WITH 1;
ALTER SEQUENCE student_features_id_seq RESTART WITH 1;
ALTER SEQUENCE student_subject_performance_id_seq RESTART WITH 1;

-- ============================================================================
-- 1. INSERT SUBJECTS
-- ============================================================================
INSERT INTO subjects (subject_code, subject_name, credits, department, created_at) VALUES
('MATH', 'Mathematics', 4, 'Science', CURRENT_TIMESTAMP),
('ENG', 'English', 3, 'Language Arts', CURRENT_TIMESTAMP),
('SCI', 'Science', 4, 'Science', CURRENT_TIMESTAMP),
('HIST', 'History', 3, 'Social Studies', CURRENT_TIMESTAMP),
('CS', 'Computer Science', 4, 'Technology', CURRENT_TIMESTAMP),
('PHY', 'Physics', 4, 'Science', CURRENT_TIMESTAMP),
('CHEM', 'Chemistry', 4, 'Science', CURRENT_TIMESTAMP),
('BIO', 'Biology', 4, 'Science', CURRENT_TIMESTAMP);

-- ============================================================================
-- 2. INSERT ASSESSMENT TYPES
-- ============================================================================
INSERT INTO assessment_types (type_name, weightage, created_at) VALUES
('EXAM', 40.0, CURRENT_TIMESTAMP),
('HOMEWORK', 15.0, CURRENT_TIMESTAMP),
('QUIZ', 20.0, CURRENT_TIMESTAMP),
('PROJECT', 20.0, CURRENT_TIMESTAMP),
('LAB', 5.0, CURRENT_TIMESTAMP);

-- ============================================================================
-- 3. INSERT STUDENTS (100 students)
-- ============================================================================
INSERT INTO students (student_id, name, age, gender, email, phone, address, enrollment_date, class_section, created_at) VALUES
('S001', 'Alice Johnson', 16, 'Female', 'alice.j@school.edu', '555-0101', '123 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S002', 'Bob Smith', 17, 'Male', 'bob.s@school.edu', '555-0102', '124 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S003', 'Charlie Brown', 16, 'Male', 'charlie.b@school.edu', '555-0103', '125 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S004', 'Diana Prince', 17, 'Female', 'diana.p@school.edu', '555-0104', '126 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S005', 'Eve Davis', 16, 'Female', 'eve.d@school.edu', '555-0105', '127 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S006', 'Frank Miller', 17, 'Male', 'frank.m@school.edu', '555-0106', '128 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S007', 'Grace Lee', 16, 'Female', 'grace.l@school.edu', '555-0107', '129 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S008', 'Henry Wilson', 17, 'Male', 'henry.w@school.edu', '555-0108', '130 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S009', 'Iris Chen', 16, 'Female', 'iris.c@school.edu', '555-0109', '131 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S010', 'Jack Taylor', 17, 'Male', 'jack.t@school.edu', '555-0110', '132 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S011', 'Kate Anderson', 16, 'Female', 'kate.a@school.edu', '555-0111', '133 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S012', 'Leo Martinez', 17, 'Male', 'leo.m@school.edu', '555-0112', '134 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S013', 'Mia Robinson', 16, 'Female', 'mia.r@school.edu', '555-0113', '135 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S014', 'Noah White', 17, 'Male', 'noah.w@school.edu', '555-0114', '136 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S015', 'Olivia Harris', 16, 'Female', 'olivia.h@school.edu', '555-0115', '137 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S016', 'Peter Clark', 17, 'Male', 'peter.c@school.edu', '555-0116', '138 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S017', 'Quinn Lewis', 16, 'Female', 'quinn.l@school.edu', '555-0117', '139 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S018', 'Ryan Walker', 17, 'Male', 'ryan.w@school.edu', '555-0118', '140 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S019', 'Sophia Hall', 16, 'Female', 'sophia.h@school.edu', '555-0119', '141 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S020', 'Thomas Young', 17, 'Male', 'thomas.y@school.edu', '555-0120', '142 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S021', 'Uma Patel', 16, 'Female', 'uma.p@school.edu', '555-0121', '143 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S022', 'Victor Kim', 17, 'Male', 'victor.k@school.edu', '555-0122', '144 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S023', 'Wendy Scott', 16, 'Female', 'wendy.s@school.edu', '555-0123', '145 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S024', 'Xavier Green', 17, 'Male', 'xavier.g@school.edu', '555-0124', '146 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S025', 'Yara Adams', 16, 'Female', 'yara.a@school.edu', '555-0125', '147 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S026', 'Zack Baker', 17, 'Male', 'zack.b@school.edu', '555-0126', '148 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S027', 'Amy Collins', 16, 'Female', 'amy.c@school.edu', '555-0127', '149 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S028', 'Ben Edwards', 17, 'Male', 'ben.e@school.edu', '555-0128', '150 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S029', 'Chloe Foster', 16, 'Female', 'chloe.f@school.edu', '555-0129', '151 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S030', 'David Garcia', 17, 'Male', 'david.g@school.edu', '555-0130', '152 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S031', 'Emma Hayes', 16, 'Female', 'emma.h@school.edu', '555-0131', '153 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S032', 'Felix Irwin', 17, 'Male', 'felix.i@school.edu', '555-0132', '154 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S033', 'Gina Jensen', 16, 'Female', 'gina.j@school.edu', '555-0133', '155 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S034', 'Hugo Kelly', 17, 'Male', 'hugo.k@school.edu', '555-0134', '156 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S035', 'Ivy Lopez', 16, 'Female', 'ivy.l@school.edu', '555-0135', '157 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S036', 'Jake Morgan', 17, 'Male', 'jake.m@school.edu', '555-0136', '158 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S037', 'Kylie Nelson', 16, 'Female', 'kylie.n@school.edu', '555-0137', '159 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S038', 'Luke Owens', 17, 'Male', 'luke.o@school.edu', '555-0138', '160 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S039', 'Maya Parker', 16, 'Female', 'maya.p@school.edu', '555-0139', '161 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S040', 'Nick Quinn', 17, 'Male', 'nick.q@school.edu', '555-0140', '162 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S041', 'Olivia Reed', 16, 'Female', 'olivia.r@school.edu', '555-0141', '163 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S042', 'Paul Stevens', 17, 'Male', 'paul.s@school.edu', '555-0142', '164 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S043', 'Rachel Turner', 16, 'Female', 'rachel.t@school.edu', '555-0143', '165 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S044', 'Sam Underwood', 17, 'Male', 'sam.u@school.edu', '555-0144', '166 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S045', 'Tina Vincent', 16, 'Female', 'tina.v@school.edu', '555-0145', '167 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S046', 'Umar Ward', 17, 'Male', 'umar.w@school.edu', '555-0146', '168 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S047', 'Violet Xavier', 16, 'Female', 'violet.x@school.edu', '555-0147', '169 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S048', 'Will Young', 17, 'Male', 'will.y@school.edu', '555-0148', '170 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S049', 'Xena Zhang', 16, 'Female', 'xena.z@school.edu', '555-0149', '171 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S050', 'Yusuf Allen', 17, 'Male', 'yusuf.a@school.edu', '555-0150', '172 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP);

-- Continue with more students (50 more for 100 total)
INSERT INTO students (student_id, name, age, gender, email, phone, address, enrollment_date, class_section, created_at) VALUES
('S051', 'Zara Bell', 16, 'Female', 'zara.b@school.edu', '555-0151', '173 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S052', 'Aaron Cooper', 17, 'Male', 'aaron.c@school.edu', '555-0152', '174 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S053', 'Bella Dixon', 16, 'Female', 'bella.d@school.edu', '555-0153', '175 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S054', 'Carl Evans', 17, 'Male', 'carl.e@school.edu', '555-0154', '176 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S055', 'Daisy Ford', 16, 'Female', 'daisy.f@school.edu', '555-0155', '177 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S056', 'Eric Gray', 17, 'Male', 'eric.g@school.edu', '555-0156', '178 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S057', 'Fiona Hill', 16, 'Female', 'fiona.h@school.edu', '555-0157', '179 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S058', 'George Ives', 17, 'Male', 'george.i@school.edu', '555-0158', '180 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S059', 'Hannah James', 16, 'Female', 'hannah.j@school.edu', '555-0159', '181 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S060', 'Ian King', 17, 'Male', 'ian.k@school.edu', '555-0160', '182 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S061', 'Julia Long', 16, 'Female', 'julia.l@school.edu', '555-0161', '183 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S062', 'Kevin Moore', 17, 'Male', 'kevin.m@school.edu', '555-0162', '184 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S063', 'Laura Nash', 16, 'Female', 'laura.n@school.edu', '555-0163', '185 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S064', 'Mike O''Brien', 17, 'Male', 'mike.o@school.edu', '555-0164', '186 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S065', 'Nina Price', 16, 'Female', 'nina.p@school.edu', '555-0165', '187 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S066', 'Oscar Ross', 17, 'Male', 'oscar.r@school.edu', '555-0166', '188 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S067', 'Penny Shaw', 16, 'Female', 'penny.s@school.edu', '555-0167', '189 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S068', 'Quincy Todd', 17, 'Male', 'quincy.t@school.edu', '555-0168', '190 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S069', 'Rose Upton', 16, 'Female', 'rose.u@school.edu', '555-0169', '191 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S070', 'Steve Vale', 17, 'Male', 'steve.v@school.edu', '555-0170', '192 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S071', 'Tara Webb', 16, 'Female', 'tara.w@school.edu', '555-0171', '193 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S072', 'Ulysses York', 17, 'Male', 'ulysses.y@school.edu', '555-0172', '194 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S073', 'Vera Zimmerman', 16, 'Female', 'vera.z@school.edu', '555-0173', '195 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S074', 'Wade Andrews', 17, 'Male', 'wade.a@school.edu', '555-0174', '196 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S075', 'Xandra Brooks', 16, 'Female', 'xandra.b@school.edu', '555-0175', '197 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S076', 'Yale Carter', 17, 'Male', 'yale.c@school.edu', '555-0176', '198 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S077', 'Yvonne Dean', 16, 'Female', 'yvonne.d@school.edu', '555-0177', '199 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S078', 'Zane Ellis', 17, 'Male', 'zane.e@school.edu', '555-0178', '200 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S079', 'Abby Fisher', 16, 'Female', 'abby.f@school.edu', '555-0179', '201 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S080', 'Blake Grant', 17, 'Male', 'blake.g@school.edu', '555-0180', '202 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S081', 'Cara Hunter', 16, 'Female', 'cara.h@school.edu', '555-0181', '203 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S082', 'Dean Ingram', 17, 'Male', 'dean.i@school.edu', '555-0182', '204 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S083', 'Ella Jordan', 16, 'Female', 'ella.j@school.edu', '555-0183', '205 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S084', 'Ford Knight', 17, 'Male', 'ford.k@school.edu', '555-0184', '206 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S085', 'Gwen Lane', 16, 'Female', 'gwen.l@school.edu', '555-0185', '207 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S086', 'Hank Miles', 17, 'Male', 'hank.m@school.edu', '555-0186', '208 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S087', 'Iris Norton', 16, 'Female', 'iris.n@school.edu', '555-0187', '209 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S088', 'Joel Ortiz', 17, 'Male', 'joel.o@school.edu', '555-0188', '210 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S089', 'Kara Peters', 16, 'Female', 'kara.p@school.edu', '555-0189', '211 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S090', 'Liam Quinn', 17, 'Male', 'liam.q@school.edu', '555-0190', '212 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S091', 'Mona Riley', 16, 'Female', 'mona.r@school.edu', '555-0191', '213 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S092', 'Nate Stone', 17, 'Male', 'nate.s@school.edu', '555-0192', '214 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S093', 'Opal Tate', 16, 'Female', 'opal.t@school.edu', '555-0193', '215 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP),
('S094', 'Pete Urich', 17, 'Male', 'pete.u@school.edu', '555-0194', '216 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S095', 'Queen Vance', 16, 'Female', 'queen.v@school.edu', '555-0195', '217 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S096', 'Ross Wade', 17, 'Male', 'ross.w@school.edu', '555-0196', '218 Main St', '2023-09-01', '10-B', CURRENT_TIMESTAMP),
('S097', 'Sara Xavier', 16, 'Female', 'sara.x@school.edu', '555-0197', '219 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S098', 'Troy Young', 17, 'Male', 'troy.y@school.edu', '555-0198', '220 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S099', 'Una Zane', 16, 'Female', 'una.z@school.edu', '555-0199', '221 Main St', '2023-09-01', '10-C', CURRENT_TIMESTAMP),
('S100', 'Vince Allen', 17, 'Male', 'vince.a@school.edu', '555-0200', '222 Main St', '2023-09-01', '10-A', CURRENT_TIMESTAMP);

-- ============================================================================
-- 4. INSERT STUDENT FEATURES (Personal & Study Habits)
-- ============================================================================
-- This will insert features for all 100 students with varied but realistic data
DO $$
DECLARE
    student_rec RECORD;
    base_avg DOUBLE PRECISION;
BEGIN
    FOR student_rec IN SELECT student_id FROM students LOOP
        -- Calculate varied base average (60-95)
        base_avg := 60 + random() * 35;
        
        INSERT INTO student_features (
            student_id, overall_average, average_exam_score, average_homework_score,
            assignment_completion_rate, quiz_average_score, project_average_score,
            study_time_weekly, overall_attendance_rate, average_class_participation,
            library_visits_weekly, late_submissions_count,
            parent_education_level, parent_support, extracurricular_activities,
            internet_access, previous_academic_performance, family_income_level,
            mental_health_score, physical_activity_hours, sleep_hours,
            homework_on_time_rate, exam_preparation_time, group_study_hours,
            self_study_hours, online_learning_hours, feature_extracted_at
        ) VALUES (
            student_rec.student_id,
            base_avg,  -- overall_average
            base_avg + (random() * 10 - 5),  -- average_exam_score (±5)
            base_avg + (random() * 8 - 4),  -- average_homework_score (±4)
            75 + random() * 25,  -- assignment_completion_rate (75-100%)
            base_avg + (random() * 8 - 4),  -- quiz_average_score
            base_avg + (random() * 10 - 5),  -- project_average_score
            5 + random() * 20,  -- study_time_weekly (5-25 hours)
            75 + random() * 25,  -- overall_attendance_rate (75-100%)
            (50 + random() * 50)::INTEGER,  -- average_class_participation (50-100)
            (random() * 8)::INTEGER,  -- library_visits_weekly (0-8)
            (random() * 5)::INTEGER,  -- late_submissions_count (0-5)
            (1 + random() * 4)::INTEGER,  -- parent_education_level (1-5)
            random() > 0.3,  -- parent_support (70% true)
            random() > 0.4,  -- extracurricular_activities (60% true)
            random() > 0.15,  -- internet_access (85% true)
            base_avg - 5 + random() * 10,  -- previous_academic_performance
            (1 + random() * 4)::INTEGER,  -- family_income_level (1-5)
            (50 + random() * 50)::INTEGER,  -- mental_health_score (50-100)
            1 + random() * 10,  -- physical_activity_hours (1-11)
            5 + random() * 4,  -- sleep_hours (5-9)
            70 + random() * 30,  -- homework_on_time_rate (70-100%)
            2 + random() * 10,  -- exam_preparation_time (2-12 hours)
            random() * 8,  -- group_study_hours (0-8)
            3 + random() * 12,  -- self_study_hours (3-15)
            2 + random() * 8,  -- online_learning_hours (2-10)
            CURRENT_TIMESTAMP
        );
    END LOOP;
END $$;

-- ============================================================================
-- 5. INSERT STUDENT SUBJECT PERFORMANCE
-- ============================================================================
-- Each student takes 5 subjects with varying performance
DO $$
DECLARE
    student_rec RECORD;
    subject_rec RECORD;
    perf DOUBLE PRECISION;
    attend DOUBLE PRECISION;
    particip INTEGER;
    base_perf DOUBLE PRECISION;
BEGIN
    FOR student_rec IN SELECT id, student_id FROM students LOOP
        -- Get base performance for this student
        SELECT overall_average INTO base_perf 
        FROM student_features 
        WHERE student_id = student_rec.student_id;
        
        -- Assign 5 random subjects to each student
        FOR subject_rec IN 
            SELECT id, subject_code 
            FROM subjects 
            ORDER BY random() 
            LIMIT 5 
        LOOP
            -- Vary performance around base (±10)
            perf := GREATEST(40, LEAST(100, base_perf + (random() * 20 - 10)));
            attend := 70 + random() * 30;  -- 70-100%
            particip := (60 + random() * 40)::INTEGER;  -- 60-100
            
            INSERT INTO student_subject_performance (
                student_id, subject_id, semester, total_marks, percentage,
                grade, gpa, attendance_rate, class_participation, created_at
            ) VALUES (
                student_rec.student_id,
                subject_rec.id,
                '2024-1',
                perf,
                perf,
                CASE 
                    WHEN perf >= 90 THEN 'A+'
                    WHEN perf >= 85 THEN 'A'
                    WHEN perf >= 80 THEN 'A-'
                    WHEN perf >= 75 THEN 'B+'
                    WHEN perf >= 70 THEN 'B'
                    WHEN perf >= 65 THEN 'B-'
                    WHEN perf >= 60 THEN 'C+'
                    WHEN perf >= 55 THEN 'C'
                    WHEN perf >= 50 THEN 'C-'
                    ELSE 'F'
                END,
                CASE 
                    WHEN perf >= 85 THEN 4.0
                    WHEN perf >= 80 THEN 3.7
                    WHEN perf >= 75 THEN 3.3
                    WHEN perf >= 70 THEN 3.0
                    WHEN perf >= 65 THEN 2.7
                    WHEN perf >= 60 THEN 2.3
                    WHEN perf >= 55 THEN 2.0
                    WHEN perf >= 50 THEN 1.7
                    ELSE 0.0
                END,
                attend,
                particip,
                CURRENT_TIMESTAMP
            );
        END LOOP;
    END LOOP;
END $$;

-- ============================================================================
-- 6. INSERT ASSESSMENTS (for each subject)
-- ============================================================================
-- Create 5 assessments per subject (25 assessments per assessment type)
DO $$
DECLARE
    subject_rec RECORD;
    type_rec RECORD;
    assessment_num INTEGER;
BEGIN
    FOR subject_rec IN SELECT id, subject_code FROM subjects LOOP
        FOR type_rec IN SELECT id, type_name FROM assessment_types LOOP
            -- Create 5 assessments of each type for each subject
            FOR assessment_num IN 1..5 LOOP
                INSERT INTO assessments (
                    assessment_type_id, subject_id, title, max_marks, 
                    weightage, due_date, assigned_date, description, created_at
                ) VALUES (
                    type_rec.id,
                    subject_rec.id,
                    subject_rec.subject_code || ' ' || type_rec.type_name || ' #' || assessment_num,
                    100.0,
                    CASE type_rec.type_name
                        WHEN 'EXAM' THEN 40.0
                        WHEN 'HOMEWORK' THEN 15.0
                        WHEN 'QUIZ' THEN 20.0
                        WHEN 'PROJECT' THEN 20.0
                        WHEN 'LAB' THEN 5.0
                    END / 5.0,  -- Divide by number of assessments
                    CURRENT_DATE + (assessment_num * 14 || ' days')::INTERVAL,
                    CURRENT_DATE - '30 days'::INTERVAL + (assessment_num * 14 || ' days')::INTERVAL,
                    'Assessment ' || assessment_num || ' for ' || subject_rec.subject_code || ' - ' || type_rec.type_name,
                    CURRENT_TIMESTAMP
                );
            END LOOP;
        END LOOP;
    END LOOP;
END $$;

-- ============================================================================
-- 7. INSERT STUDENT ASSESSMENTS (Graded work for each student)
-- ============================================================================
-- Each student gets graded on assessments for their enrolled subjects
DO $$
DECLARE
    student_rec RECORD;
    assessment_rec RECORD;
    marks DOUBLE PRECISION;
    base_perf DOUBLE PRECISION;
    submission_status VARCHAR;
BEGIN
    FOR student_rec IN SELECT s.id, s.student_id FROM students s LOOP
        -- Get base performance
        SELECT overall_average INTO base_perf 
        FROM student_features 
        WHERE student_id = student_rec.student_id;
        
        -- For each assessment in the student's enrolled subjects
        FOR assessment_rec IN 
            SELECT a.id as assessment_id, a.max_marks, at.type_name
            FROM assessments a
            JOIN assessment_types at ON a.assessment_type_id = at.id
            WHERE a.subject_id IN (
                SELECT subject_id 
                FROM student_subject_performance 
                WHERE student_id = student_rec.student_id
            )
        LOOP
            -- Vary marks based on base performance and assessment type
            marks := GREATEST(30, LEAST(100, 
                base_perf + 
                (random() * 20 - 10) +  -- Random variation
                CASE assessment_rec.type_name
                    WHEN 'HOMEWORK' THEN 5  -- Homework typically easier
                    WHEN 'QUIZ' THEN 0
                    WHEN 'EXAM' THEN -3  -- Exams typically harder
                    WHEN 'PROJECT' THEN 3
                    WHEN 'LAB' THEN 2
                    ELSE 0
                END
            ));
            
            -- 80% graded, 15% late, 5% pending
            IF random() < 0.8 THEN
                submission_status := 'GRADED';
            ELSIF random() < 0.95 THEN
                submission_status := 'LATE';
                marks := marks * 0.9;  -- Penalty for late submission
            ELSE
                submission_status := 'PENDING';
                marks := NULL;
            END IF;
            
            INSERT INTO student_assessments (
                student_id, assessment_id, marks_obtained, percentage,
                grade, submission_date, status, feedback, created_at
            ) VALUES (
                student_rec.student_id,
                assessment_rec.assessment_id,
                marks,
                marks,
                CASE 
                    WHEN marks >= 90 THEN 'A+'
                    WHEN marks >= 85 THEN 'A'
                    WHEN marks >= 80 THEN 'A-'
                    WHEN marks >= 75 THEN 'B+'
                    WHEN marks >= 70 THEN 'B'
                    WHEN marks >= 65 THEN 'B-'
                    WHEN marks >= 60 THEN 'C+'
                    WHEN marks >= 55 THEN 'C'
                    WHEN marks >= 50 THEN 'C-'
                    WHEN marks IS NULL THEN NULL
                    ELSE 'F'
                END,
                CASE 
                    WHEN submission_status = 'PENDING' THEN NULL
                    ELSE CURRENT_TIMESTAMP - (random() * 30 || ' days')::INTERVAL
                END,
                submission_status,
                CASE 
                    WHEN marks >= 85 THEN 'Excellent work!'
                    WHEN marks >= 70 THEN 'Good job!'
                    WHEN marks >= 60 THEN 'Satisfactory'
                    WHEN marks IS NULL THEN NULL
                    ELSE 'Needs improvement'
                END,
                CURRENT_TIMESTAMP
            );
        END LOOP;
    END LOOP;
END $$;

-- ============================================================================
-- VERIFICATION QUERIES
-- ============================================================================
-- Check data counts
SELECT 'Students' as table_name, COUNT(*) as count FROM students
UNION ALL
SELECT 'Subjects', COUNT(*) FROM subjects
UNION ALL
SELECT 'Assessment Types', COUNT(*) FROM assessment_types
UNION ALL
SELECT 'Student Features', COUNT(*) FROM student_features
UNION ALL
SELECT 'Student Subject Performance', COUNT(*) FROM student_subject_performance
UNION ALL
SELECT 'Assessments', COUNT(*) FROM assessments
UNION ALL
SELECT 'Student Assessments', COUNT(*) FROM student_assessments;

-- Sample performance distribution
SELECT 
    grade,
    COUNT(*) as student_count,
    ROUND(AVG(percentage), 2) as avg_percentage
FROM student_subject_performance
GROUP BY grade
ORDER BY 
    CASE grade
        WHEN 'A+' THEN 1 WHEN 'A' THEN 2 WHEN 'A-' THEN 3
        WHEN 'B+' THEN 4 WHEN 'B' THEN 5 WHEN 'B-' THEN 6
        WHEN 'C+' THEN 7 WHEN 'C' THEN 8 WHEN 'C-' THEN 9
        ELSE 10
    END;

-- Subject enrollment distribution
SELECT 
    s.subject_code,
    s.subject_name,
    COUNT(ssp.id) as enrolled_students,
    ROUND(AVG(ssp.percentage), 2) as avg_performance
FROM subjects s
LEFT JOIN student_subject_performance ssp ON s.id = ssp.subject_id
GROUP BY s.id, s.subject_code, s.subject_name
ORDER BY s.subject_code;

COMMIT;

-- ============================================================================
-- DATA GENERATION COMPLETE!
-- ============================================================================
-- Summary:
--   - 100 Students
--   - 8 Subjects  
--   - 5 Assessment Types
--   - 500 Student-Subject enrollments (5 subjects per student)
--   - 200 Assessments (5 per subject per type)
--   - ~10,000 Student Assessment records
--   - 100 Student Feature records
-- ============================================================================

