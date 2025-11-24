package pl.wsb.studentperformancedss.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_features")
public class StudentFeatures {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "student_id", referencedColumnName = "student_id") // Reference student_id column directly
    private Student student;

    // Academic Performance Metrics
    @Column(name = "overall_average")
    private Double overallAverage;

    @Column(name = "average_exam_score")
    private Double averageExamScore;

    @Column(name = "average_homework_score")
    private Double averageHomeworkScore;

    @Column(name = "assignment_completion_rate")
    private Double assignmentCompletionRate;

    @Column(name = "quiz_average_score")
    private Double quizAverageScore;

    @Column(name = "project_average_score")
    private Double projectAverageScore;

    // Behavioral Metrics
    @NotNull(message = "Study time is required")
    @Column(name = "study_time_weekly")
    private Double studyTimeWeekly;

    @NotNull(message = "Attendance rate is required")
    @DecimalMin(value = "0.0", message = "Attendance rate must be between 0 and 100")
    @DecimalMax(value = "100.0", message = "Attendance rate must be between 0 and 100")
    @Column(name = "overall_attendance_rate")
    private Double overallAttendanceRate;

    @Column(name = "average_class_participation")
    private Integer averageClassParticipation;

    @Column(name = "library_visits_weekly")
    private Integer libraryVisitsWeekly;

    @Column(name = "late_submissions_count")
    private Integer lateSubmissionsCount;

    // Personal Factors
    @NotNull(message = "Parent education level is required")
    @Column(name = "parent_education_level")
    private Integer parentEducationLevel;

    @Column(name = "parent_support")
    private Boolean parentSupport;

    @Column(name = "extracurricular_activities")
    private Boolean extracurricularActivities;

    @Column(name = "internet_access")
    private Boolean internetAccess;

    @NotNull(message = "Previous academic performance is required")
    @Column(name = "previous_academic_performance")
    private Double previousAcademicPerformance;

    @NotNull(message = "Family income level is required")
    @Column(name = "family_income_level")
    private Integer familyIncomeLevel;

    @NotNull(message = "Mental health score is required")
    @Column(name = "mental_health_score")
    private Integer mentalHealthScore;

    @NotNull(message = "Physical activity hours are required")
    @Column(name = "physical_activity_hours")
    private Double physicalActivityHours;

    @NotNull(message = "Sleep hours are required")
    @Column(name = "sleep_hours")
    private Double sleepHours;

    // Study Habits
    @Column(name = "homework_on_time_rate")
    private Double homeworkOnTimeRate;

    @Column(name = "exam_preparation_time")
    private Double examPreparationTime;

    @Column(name = "group_study_hours")
    private Double groupStudyHours;

    @Column(name = "self_study_hours")
    private Double selfStudyHours;

    @Column(name = "online_learning_hours")
    private Double onlineLearningHours;

    @Column(name = "feature_extracted_at")
    private LocalDateTime featureExtractedAt;

    @PrePersist
    protected void onCreate() {
        featureExtractedAt = LocalDateTime.now();
    }

    // Constructors
    public StudentFeatures() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Double getOverallAverage() { return overallAverage; }
    public void setOverallAverage(Double overallAverage) { this.overallAverage = overallAverage; }

    public Double getAverageExamScore() { return averageExamScore; }
    public void setAverageExamScore(Double averageExamScore) { this.averageExamScore = averageExamScore; }

    public Double getAverageHomeworkScore() { return averageHomeworkScore; }
    public void setAverageHomeworkScore(Double averageHomeworkScore) { this.averageHomeworkScore = averageHomeworkScore; }

    public Double getAssignmentCompletionRate() { return assignmentCompletionRate; }
    public void setAssignmentCompletionRate(Double assignmentCompletionRate) { this.assignmentCompletionRate = assignmentCompletionRate; }

    public Double getQuizAverageScore() { return quizAverageScore; }
    public void setQuizAverageScore(Double quizAverageScore) { this.quizAverageScore = quizAverageScore; }

    public Double getProjectAverageScore() { return projectAverageScore; }
    public void setProjectAverageScore(Double projectAverageScore) { this.projectAverageScore = projectAverageScore; }

    public Double getStudyTimeWeekly() { return studyTimeWeekly; }
    public void setStudyTimeWeekly(Double studyTimeWeekly) { this.studyTimeWeekly = studyTimeWeekly; }

    public Double getOverallAttendanceRate() { return overallAttendanceRate; }
    public void setOverallAttendanceRate(Double overallAttendanceRate) { this.overallAttendanceRate = overallAttendanceRate; }

    public Integer getAverageClassParticipation() { return averageClassParticipation; }
    public void setAverageClassParticipation(Integer averageClassParticipation) { this.averageClassParticipation = averageClassParticipation; }

    public Integer getLibraryVisitsWeekly() { return libraryVisitsWeekly; }
    public void setLibraryVisitsWeekly(Integer libraryVisitsWeekly) { this.libraryVisitsWeekly = libraryVisitsWeekly; }

    public Integer getLateSubmissionsCount() { return lateSubmissionsCount; }
    public void setLateSubmissionsCount(Integer lateSubmissionsCount) { this.lateSubmissionsCount = lateSubmissionsCount; }

    public Integer getParentEducationLevel() { return parentEducationLevel; }
    public void setParentEducationLevel(Integer parentEducationLevel) { this.parentEducationLevel = parentEducationLevel; }

    public Boolean getParentSupport() { return parentSupport; }
    public void setParentSupport(Boolean parentSupport) { this.parentSupport = parentSupport; }

    public Boolean getExtracurricularActivities() { return extracurricularActivities; }
    public void setExtracurricularActivities(Boolean extracurricularActivities) { this.extracurricularActivities = extracurricularActivities; }

    public Boolean getInternetAccess() { return internetAccess; }
    public void setInternetAccess(Boolean internetAccess) { this.internetAccess = internetAccess; }

    public Double getPreviousAcademicPerformance() { return previousAcademicPerformance; }
    public void setPreviousAcademicPerformance(Double previousAcademicPerformance) { this.previousAcademicPerformance = previousAcademicPerformance; }

    public Integer getFamilyIncomeLevel() { return familyIncomeLevel; }
    public void setFamilyIncomeLevel(Integer familyIncomeLevel) { this.familyIncomeLevel = familyIncomeLevel; }

    public Integer getMentalHealthScore() { return mentalHealthScore; }
    public void setMentalHealthScore(Integer mentalHealthScore) { this.mentalHealthScore = mentalHealthScore; }

    public Double getPhysicalActivityHours() { return physicalActivityHours; }
    public void setPhysicalActivityHours(Double physicalActivityHours) { this.physicalActivityHours = physicalActivityHours; }

    public Double getSleepHours() { return sleepHours; }
    public void setSleepHours(Double sleepHours) { this.sleepHours = sleepHours; }

    public Double getHomeworkOnTimeRate() { return homeworkOnTimeRate; }
    public void setHomeworkOnTimeRate(Double homeworkOnTimeRate) { this.homeworkOnTimeRate = homeworkOnTimeRate; }

    public Double getExamPreparationTime() { return examPreparationTime; }
    public void setExamPreparationTime(Double examPreparationTime) { this.examPreparationTime = examPreparationTime; }

    public Double getGroupStudyHours() { return groupStudyHours; }
    public void setGroupStudyHours(Double groupStudyHours) { this.groupStudyHours = groupStudyHours; }

    public Double getSelfStudyHours() { return selfStudyHours; }
    public void setSelfStudyHours(Double selfStudyHours) { this.selfStudyHours = selfStudyHours; }

    public Double getOnlineLearningHours() { return onlineLearningHours; }
    public void setOnlineLearningHours(Double onlineLearningHours) { this.onlineLearningHours = onlineLearningHours; }

    public LocalDateTime getFeatureExtractedAt() { return featureExtractedAt; }
    public void setFeatureExtractedAt(LocalDateTime featureExtractedAt) { this.featureExtractedAt = featureExtractedAt; }
}