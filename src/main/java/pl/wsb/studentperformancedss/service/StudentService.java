package pl.wsb.studentperformancedss.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsb.studentperformancedss.dto.PredictionRequest;
import pl.wsb.studentperformancedss.dto.PredictionResponse;
import pl.wsb.studentperformancedss.dto.PythonPredictResponse;
import pl.wsb.studentperformancedss.dto.*;
import pl.wsb.studentperformancedss.model.*;
import pl.wsb.studentperformancedss.repository.*;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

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
    private PythonDssClient pythonDssClient;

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

        try {
            // Call Python ML service
            Integer subjectId = subject.getId().intValue();
            PythonPredictResponse pythonResponse = pythonDssClient.predict(studentId, subjectId);

            // Convert Python response to PredictionResponse for compatibility
            PredictionResponse mlResponse = new PredictionResponse();
            mlResponse.setSuccess(true);
            mlResponse.setMessage("Prediction generated successfully");
            mlResponse.setStudentId(pythonResponse.getStudent_id());
            mlResponse.setSubjectCode(subjectCode);
            mlResponse.setSemester(semester);
            mlResponse.setPredictedScore(pythonResponse.getPredicted_percentage());
            mlResponse.setPredictedGrade(pythonResponse.getPredicted_grade());
            mlResponse.setConfidence(0.85); // Default confidence
            mlResponse.setRiskLevel(determineRiskLevel(pythonResponse.getPredicted_percentage()));
            
            // Add recommendations from Python service
            if (pythonResponse.getRecommendations() != null && !pythonResponse.getRecommendations().isEmpty()) {
                mlResponse.setRecommendations(String.join(" ", pythonResponse.getRecommendations()));
            }

            // Convert to PerformancePrediction
            return createPerformancePrediction(student, subject, semester, mlResponse, features);
        } catch (PythonDssClient.ModelNotTrainedException e) {
            throw new RuntimeException("Prediction model not trained for this subject. Please train the prediction model first.", e);
        } catch (PythonDssClient.PythonServiceException e) {
            throw new RuntimeException("Prediction failed: " + e.getMessage(), e);
        }
    }
    
    private String determineRiskLevel(double score) {
        if (score >= 75) return "LOW";
        if (score >= 60) return "MEDIUM";
        return "HIGH";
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

    // ML Model Integration Methods
    
    /**
     * Get classification (pass/fail risk) for a student in a subject
     * Returns null if model is not trained
     */
    public PythonClassificationResponse getClassification(String studentId, String subjectCode) {
        try {
            Optional<Subject> subjectOpt = subjectRepository.findBySubjectCode(subjectCode);
            if (subjectOpt.isEmpty()) {
                throw new RuntimeException("Subject not found: " + subjectCode);
            }
            Integer subjectId = subjectOpt.get().getId().intValue();
            return pythonDssClient.classify(studentId, subjectId);
        } catch (PythonDssClient.ModelNotTrainedException e) {
            logger.info("Classification model not trained for student {} subject {}", studentId, subjectCode);
            return null; // Return null to indicate model not trained
        } catch (PythonDssClient.PythonServiceException e) {
            logger.warn("Classification failed for student {} subject {}: {}", studentId, subjectCode, e.getMessage());
            throw new RuntimeException("Classification failed: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.warn("Unexpected error during classification for student {} subject {}: {}", studentId, subjectCode, e.getMessage());
            throw new RuntimeException("Classification failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get clustering information for a student with meaningful description
     * Returns null if model is not trained
     */
    public Map<String, Object> getClusteringWithDescription(String studentId) {
        try {
            PythonClusterResponse clustering = pythonDssClient.cluster(studentId);
            Map<String, Object> result = new HashMap<>();
            result.put("cluster_id", clustering.getCluster_id());
            result.put("cluster_name", getClusterName(clustering.getCluster_id()));
            result.put("cluster_description", getClusterDescription(clustering.getCluster_id()));
            result.put("cluster_characteristics", getClusterCharacteristics(clustering.getCluster_id()));
            return result;
        } catch (PythonDssClient.ModelNotTrainedException e) {
            logger.info("Clustering model not trained for student {}", studentId);
            return null; // Return null to indicate model not trained
        } catch (PythonDssClient.PythonServiceException e) {
            logger.warn("Clustering failed for student {}: {}", studentId, e.getMessage());
            throw new RuntimeException("Clustering failed: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.warn("Unexpected error during clustering for student {}: {}", studentId, e.getMessage());
            throw new RuntimeException("Clustering failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get clustering information for a student (backward compatibility)
     */
    public PythonClusterResponse getClustering(String studentId) {
        try {
            return pythonDssClient.cluster(studentId);
        } catch (PythonDssClient.PythonServiceException e) {
            throw new RuntimeException("Clustering failed: " + e.getMessage(), e);
        }
    }

    private String getClusterName(Integer clusterId) {
        if (clusterId == null) return "Unknown";
        switch (clusterId) {
            case 0: return "High Performers";
            case 1: return "Average Performers";
            case 2: return "At-Risk Students";
            default: return "Cluster " + clusterId;
        }
    }

    private String getClusterDescription(Integer clusterId) {
        if (clusterId == null) return "No cluster information available.";
        switch (clusterId) {
            case 0:
                return "Students in this cluster typically show excellent academic performance, high engagement, and strong study habits.";
            case 1:
                return "Students in this cluster show average performance with moderate engagement and study patterns.";
            case 2:
                return "Students in this cluster may need additional support and intervention to improve their academic performance.";
            default:
                return "This student belongs to a unique behavioral cluster with distinct characteristics.";
        }
    }

    private List<String> getClusterCharacteristics(Integer clusterId) {
        List<String> characteristics = new ArrayList<>();
        if (clusterId == null) return characteristics;
        
        switch (clusterId) {
            case 0:
                characteristics.add("High overall academic average");
                characteristics.add("Excellent attendance and participation");
                characteristics.add("Strong study habits and time management");
                characteristics.add("Consistent assignment completion");
                break;
            case 1:
                characteristics.add("Moderate academic performance");
                characteristics.add("Average attendance and engagement");
                characteristics.add("Variable study patterns");
                characteristics.add("Some areas may need improvement");
                break;
            case 2:
                characteristics.add("Lower academic performance");
                characteristics.add("May have attendance or engagement issues");
                characteristics.add("Needs support in study habits");
                characteristics.add("Intervention recommended");
                break;
        }
        return characteristics;
    }

    /**
     * Get forecasting (future semester predictions) for a student in a subject
     * Returns null if model is not trained or data insufficient
     */
    public PythonForecastResponse getForecasting(String studentId, String subjectCode, Integer nFuture) {
        try {
            Optional<Subject> subjectOpt = subjectRepository.findBySubjectCode(subjectCode);
            if (subjectOpt.isEmpty()) {
                throw new RuntimeException("Subject not found: " + subjectCode);
            }
            Integer subjectId = subjectOpt.get().getId().intValue();
            return pythonDssClient.forecast(studentId, subjectId, nFuture);
        } catch (PythonDssClient.ModelNotTrainedException e) {
            logger.info("Forecasting not available for student {} subject {}: {}", studentId, subjectCode, e.getMessage());
            return null; // Return null to indicate model not trained or insufficient data
        } catch (PythonDssClient.PythonServiceException e) {
            logger.warn("Forecasting failed for student {} subject {}: {}", studentId, subjectCode, e.getMessage());
            throw new RuntimeException("Forecasting failed: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.warn("Unexpected error during forecasting for student {} subject {}: {}", studentId, subjectCode, e.getMessage());
            throw new RuntimeException("Forecasting failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get NLP sentiment analysis for a student
     */
    public PythonNlpResponse getNlpAnalysis(String studentId) {
        try {
            return pythonDssClient.analyzeNlp(studentId);
        } catch (PythonDssClient.PythonServiceException e) {
            logger.warn("NLP analysis failed for student {}: {}", studentId, e.getMessage());
            throw new RuntimeException("NLP analysis failed: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.warn("Unexpected error during NLP analysis for student {}: {}", studentId, e.getMessage());
            throw new RuntimeException("NLP analysis failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get classification risk levels for all subjects a student is enrolled in
     * Only includes subjects where models are trained
     */
    public Map<String, PythonClassificationResponse> getClassificationForAllSubjects(String studentId) {
        Map<String, PythonClassificationResponse> classifications = new HashMap<>();
        List<StudentSubjectPerformance> performances = getStudentSubjectPerformance(studentId);
        
        for (StudentSubjectPerformance perf : performances) {
            try {
                String subjectCode = perf.getSubject().getSubjectCode();
                PythonClassificationResponse classification = getClassification(studentId, subjectCode);
                if (classification != null) {
                    classifications.put(subjectCode, classification);
                }
                // If null, model not trained - skip silently
            } catch (Exception e) {
                // Skip subjects that fail classification - don't block page load
                logger.debug("Skipping classification for subject {} due to error: {}", 
                    perf.getSubject().getSubjectCode(), e.getMessage());
                continue;
            }
        }
        
        return classifications;
    }
}
