package pl.wsb.studentperformancedss.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsb.studentperformancedss.dto.PredictionRequest;
import pl.wsb.studentperformancedss.dto.PredictionResponse;
import pl.wsb.studentperformancedss.model.*;
import pl.wsb.studentperformancedss.repository.*;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentFeaturesRepository featuresRepository;

    @Autowired
    private StudentSubjectPerformanceRepository subjectPerformanceRepository;

    @Autowired
    private StudentAssessmentRepository studentAssessmentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private AssessmentRepository assessmentRepository;

    @Autowired
    private MLServiceClient mlServiceClient;

    // Student Management
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Optional<Student> getStudentByStudentId(String studentId) {
        return studentRepository.findByStudentId(studentId);
    }

    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    // Student Features
    public StudentFeatures saveStudentFeatures(StudentFeatures features) {
        return featuresRepository.save(features);
    }

    public Optional<StudentFeatures> getStudentFeatures(String studentId) {
        return featuresRepository.findByStudent_StudentId(studentId);
    }

    // Subject Performance
    public List<StudentSubjectPerformance> getStudentSubjectPerformance(String studentId) {
        return subjectPerformanceRepository.findByStudent_StudentId(studentId);
    }

    public StudentSubjectPerformance saveStudentSubjectPerformance(StudentSubjectPerformance performance) {
        return subjectPerformanceRepository.save(performance);
    }

    // Student Assessments
    public List<StudentAssessment> getStudentAssessments(String studentId) {
        return studentAssessmentRepository.findByStudent_StudentId(studentId);
    }

    public List<StudentAssessment> getStudentAssessmentsBySubject(String studentId, String subjectCode) {
        return studentAssessmentRepository.findByAssessment_Subject_SubjectCodeAndStudent_StudentId(subjectCode, studentId);
    }

    public StudentAssessment saveStudentAssessment(StudentAssessment studentAssessment) {
        return studentAssessmentRepository.save(studentAssessment);
    }

    // Performance Prediction
    public PerformancePrediction predictPerformance(String studentId, String subjectCode, String semester) {
        Optional<Student> studentOpt = studentRepository.findByStudentId(studentId);
        if (studentOpt.isEmpty()) {
            throw new RuntimeException("Student not found: " + studentId);
        }

        Optional<Subject> subjectOpt = subjectRepository.findBySubjectCode(subjectCode);
        if (subjectOpt.isEmpty()) {
            throw new RuntimeException("Subject not found: " + subjectCode);
        }

        Optional<StudentFeatures> featuresOpt = featuresRepository.findByStudent_StudentId(studentId);
        if (featuresOpt.isEmpty()) {
            throw new RuntimeException("Student features not found for: " + studentId);
        }

        Student student = studentOpt.get();
        Subject subject = subjectOpt.get();
        StudentFeatures features = featuresOpt.get();

        // Create prediction request with comprehensive data
        PredictionRequest request = createPredictionRequest(student, subject, semester, features);

        // Call ML service
        PredictionResponse mlResponse = mlServiceClient.predictPerformance(request);

        // Convert to PerformancePrediction
        return createPerformancePrediction(student, subject, semester, mlResponse, features);
    }

    private PredictionRequest createPredictionRequest(Student student, Subject subject, String semester, StudentFeatures features) {
        PredictionRequest request = new PredictionRequest();
        request.setStudentId(student.getStudentId());
        request.setSubjectCode(subject.getSubjectCode());
        request.setSemester(semester);

        // Set academic performance metrics
        request.setOverallAverage(features.getOverallAverage());
        request.setAverageExamScore(features.getAverageExamScore());
        request.setAverageHomeworkScore(features.getAverageHomeworkScore());
        request.setAssignmentCompletionRate(features.getAssignmentCompletionRate());
        request.setQuizAverageScore(features.getQuizAverageScore());
        request.setProjectAverageScore(features.getProjectAverageScore());

        // Set behavioral metrics
        request.setStudyTimeWeekly(features.getStudyTimeWeekly());
        request.setOverallAttendanceRate(features.getOverallAttendanceRate());
        request.setAverageClassParticipation(features.getAverageClassParticipation());
        request.setLibraryVisitsWeekly(features.getLibraryVisitsWeekly());
        request.setLateSubmissionsCount(features.getLateSubmissionsCount());

        // Set personal factors
        request.setParentEducationLevel(features.getParentEducationLevel());
        request.setParentSupport(features.getParentSupport());
        request.setExtracurricularActivities(features.getExtracurricularActivities());
        request.setInternetAccess(features.getInternetAccess());
        request.setPreviousAcademicPerformance(features.getPreviousAcademicPerformance());
        request.setFamilyIncomeLevel(features.getFamilyIncomeLevel());
        request.setMentalHealthScore(features.getMentalHealthScore());
        request.setPhysicalActivityHours(features.getPhysicalActivityHours());
        request.setSleepHours(features.getSleepHours());

        // Set study habits
        request.setHomeworkOnTimeRate(features.getHomeworkOnTimeRate());
        request.setExamPreparationTime(features.getExamPreparationTime());
        request.setGroupStudyHours(features.getGroupStudyHours());
        request.setSelfStudyHours(features.getSelfStudyHours());
        request.setOnlineLearningHours(features.getOnlineLearningHours());

        return request;
    }

    private PerformancePrediction createPerformancePrediction(Student student, Subject subject, String semester,
                                                              PredictionResponse mlResponse, StudentFeatures features) {
        PerformancePrediction prediction = new PerformancePrediction(
                student.getStudentId(), student.getName(), subject.getSubjectName(), semester);

        if (mlResponse.isSuccess()) {
            prediction.setPredictedScore(mlResponse.getPredictedScore());
            prediction.setPredictedGrade(mlResponse.getPredictedGrade());
            prediction.setConfidenceLevel(mlResponse.getConfidence());
            prediction.setRiskLevel(mlResponse.getRiskLevel());
            prediction.setAssessmentTypePredictions(mlResponse.getAssessmentTypePredictions());
            prediction.setFeatureImportance(mlResponse.getFeatureImportance());

            // Generate comprehensive recommendations
            String recommendations = generateComprehensiveRecommendations(prediction, features, mlResponse);
            prediction.setRecommendations(recommendations);

            // Identify improvement areas
            prediction.setImprovementAreas(identifyImprovementAreas(mlResponse.getFeatureImportance(), features));
        } else {
            prediction.setRecommendations("Unable to generate prediction. ML service error: " + mlResponse.getMessage());
        }

        return prediction;
    }

    private String generateComprehensiveRecommendations(PerformancePrediction prediction,
                                                        StudentFeatures features,
                                                        PredictionResponse mlResponse) {
        StringBuilder recommendations = new StringBuilder();

        if (prediction.getPredictedScore() != null) {
            double score = prediction.getPredictedScore();

            // Academic performance recommendations
            if (score < 70) {
                recommendations.append("🚨 CRITICAL: Student is at high risk of failing. ");
                recommendations.append("Immediate intervention required. ");

                if (features.getStudyTimeWeekly() < 15) {
                    recommendations.append("Increase study time to at least 15 hours weekly. ");
                }
                if (features.getOverallAttendanceRate() < 85) {
                    recommendations.append("Improve attendance rate - target 90% or higher. ");
                }
                if (features.getAverageClassParticipation() < 6) {
                    recommendations.append("Encourage active class participation. ");
                }
                if (!features.getParentSupport()) {
                    recommendations.append("Schedule parent-teacher meeting for additional support. ");
                }
            } else if (score < 80) {
                recommendations.append("⚠️ NEEDS IMPROVEMENT: Focus on study strategies. ");
                if (features.getMentalHealthScore() < 6) {
                    recommendations.append("Consider counseling or mental health support. ");
                }
                if (features.getHomeworkOnTimeRate() < 90) {
                    recommendations.append("Improve homework submission timeliness. ");
                }
            } else if (score < 90) {
                recommendations.append("✅ GOOD: Maintain current performance. ");
                if (features.getSleepHours() < 7) {
                    recommendations.append("Ensure adequate sleep (7+ hours) for optimal performance. ");
                }
            } else {
                recommendations.append("🎉 EXCELLENT: Continue current strategies. ");
                if (features.getExtracurricularActivities()) {
                    recommendations.append("Maintain balance between academics and extracurricular activities. ");
                }
            }

            // Study habit recommendations
            if (features.getSelfStudyHours() < 10) {
                recommendations.append("Increase self-study hours for better concept mastery. ");
            }
            if (features.getExamPreparationTime() < 15) {
                recommendations.append("Allocate more time for exam preparation. ");
            }

            // Behavioral recommendations
            if (features.getLibraryVisitsWeekly() < 2) {
                recommendations.append("Utilize library resources more frequently. ");
            }
            if (features.getLateSubmissionsCount() > 3) {
                recommendations.append("Work on time management to reduce late submissions. ");
            }

            // Feature-based recommendations from ML
            if (mlResponse.getFeatureImportance() != null) {
                Map<String, Double> importance = mlResponse.getFeatureImportance();
                List<Map.Entry<String, Double>> topFeatures = importance.entrySet()
                        .stream()
                        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                        .limit(3)
                        .collect(Collectors.toList());

                recommendations.append(" Key factors: ");
                for (Map.Entry<String, Double> feature : topFeatures) {
                    recommendations.append(feature.getKey()).append(" (").append(String.format("%.1f", feature.getValue() * 100)).append("%), ");
                }
            }
        }

        return recommendations.toString();
    }

    private Map<String, String> identifyImprovementAreas(Map<String, Double> featureImportance, StudentFeatures features) {
        Map<String, String> improvementAreas = new HashMap<>();

        if (featureImportance == null) return improvementAreas;

        // Identify areas with high importance but low current performance
        if (featureImportance.getOrDefault("study_time_weekly", 0.0) > 0.1 && features.getStudyTimeWeekly() < 15) {
            improvementAreas.put("Study Time", "Low study time is significantly impacting performance");
        }

        if (featureImportance.getOrDefault("overall_attendance_rate", 0.0) > 0.1 && features.getOverallAttendanceRate() < 85) {
            improvementAreas.put("Attendance", "Poor attendance is affecting learning continuity");
        }

        if (featureImportance.getOrDefault("homework_on_time_rate", 0.0) > 0.05 && features.getHomeworkOnTimeRate() < 90) {
            improvementAreas.put("Homework Timeliness", "Late submissions are impacting grades");
        }

        if (featureImportance.getOrDefault("mental_health_score", 0.0) > 0.05 && features.getMentalHealthScore() < 6) {
            improvementAreas.put("Mental Health", "Well-being needs attention for better performance");
        }

        return improvementAreas;
    }

    // Analytics and Reporting
    public Map<String, Object> getStudentAcademicSummary(String studentId) {
        Map<String, Object> summary = new HashMap<>();

        Optional<Student> studentOpt = studentRepository.findByStudentId(studentId);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            summary.put("student", student);

            // Get subject performances
            List<StudentSubjectPerformance> performances = getStudentSubjectPerformance(studentId);
            summary.put("subjectPerformances", performances);

            // Calculate overall statistics
            double overallAverage = performances.stream()
                    .filter(p -> p != null && p.getPercentage() != null)
                    .mapToDouble(StudentSubjectPerformance::getPercentage)
                    .average()
                    .orElse(0.0);
            summary.put("overallAverage", overallAverage);

            // Get assessment statistics
            List<StudentAssessment> assessments = getStudentAssessments(studentId);
            Map<String, Double> averageByType = calculateAverageByAssessmentType(assessments);
            summary.put("averageByAssessmentType", averageByType);

            // Get features
            Optional<StudentFeatures> features = getStudentFeatures(studentId);
            features.ifPresent(f -> summary.put("features", f));
        }

        return summary;
    }

    private Map<String, Double> calculateAverageByAssessmentType(List<StudentAssessment> assessments) {
        return assessments.stream()
                .filter(sa -> sa != null 
                        && sa.getAssessment() != null 
                        && sa.getAssessment().getAssessmentType() != null
                        && sa.getAssessment().getAssessmentType().getTypeName() != null
                        && sa.getPercentage() != null)
                .collect(Collectors.groupingBy(
                        sa -> sa.getAssessment().getAssessmentType().getTypeName(),
                        Collectors.averagingDouble(StudentAssessment::getPercentage)
                ));
    }

    public Map<String, Object> getClassAnalytics(String classSection) {
        Map<String, Object> analytics = new HashMap<>();

        List<Student> students = studentRepository.findByClassSection(classSection);
        analytics.put("totalStudents", students.size());

        // Calculate class averages
        List<Double> averages = students.stream()
                .map(student -> getStudentSubjectPerformance(student.getStudentId()))
                .flatMap(List::stream)
                .map(StudentSubjectPerformance::getPercentage)
                .collect(Collectors.toList());

        double classAverage = averages.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        analytics.put("classAverage", classAverage);

        // Count students by performance category
        long excellent = averages.stream().filter(avg -> avg >= 90).count();
        long good = averages.stream().filter(avg -> avg >= 80 && avg < 90).count();
        long average = averages.stream().filter(avg -> avg >= 70 && avg < 80).count();
        long needsImprovement = averages.stream().filter(avg -> avg < 70).count();

        analytics.put("excellentCount", excellent);
        analytics.put("goodCount", good);
        analytics.put("averageCount", average);
        analytics.put("needsImprovementCount", needsImprovement);

        return analytics;
    }

    // Search functionality
    public List<Student> searchStudents(String query) {
        return studentRepository.findByNameContainingIgnoreCase(query);
    }

    public List<Student> getStudentsByClass(String classSection) {
        return studentRepository.findByClassSection(classSection);
    }

    // Statistics
    public Map<String, Object> getSystemStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalStudents", studentRepository.countTotalStudents());
        stats.put("averageStudyTime", featuresRepository.findAverageStudyTime());
        stats.put("averageOverallScore", featuresRepository.findAverageOverallScore());
        stats.put("studentsWithParentSupport", featuresRepository.countStudentsWithParentSupport());
        stats.put("overdueAssessments", assessmentRepository.countOverdueAssessments());

        // Subject-wise averages
        List<Object[]> subjectAverages = subjectPerformanceRepository.findAverageScoresBySubject();
        Map<String, Double> subjectStats = new HashMap<>();
        for (Object[] result : subjectAverages) {
            subjectStats.put((String) result[0], (Double) result[1]);
        }
        stats.put("subjectAverages", subjectStats);

        return stats;
    }
}
