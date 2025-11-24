package pl.wsb.studentperformancedss.dto;

public class PredictionRequest {
    private String studentId;
    private String subjectCode;
    private String semester;

    // Academic Performance Metrics
    private Double overallAverage;
    private Double averageExamScore;
    private Double averageHomeworkScore;
    private Double assignmentCompletionRate;
    private Double quizAverageScore;
    private Double projectAverageScore;

    // Behavioral Metrics
    private Double studyTimeWeekly;
    private Double overallAttendanceRate;
    private Integer averageClassParticipation;
    private Integer libraryVisitsWeekly;
    private Integer lateSubmissionsCount;

    // Personal Factors
    private Integer parentEducationLevel;
    private Boolean parentSupport;
    private Boolean extracurricularActivities;
    private Boolean internetAccess;
    private Double previousAcademicPerformance;
    private Integer familyIncomeLevel;
    private Integer mentalHealthScore;
    private Double physicalActivityHours;
    private Double sleepHours;

    // Study Habits
    private Double homeworkOnTimeRate;
    private Double examPreparationTime;
    private Double groupStudyHours;
    private Double selfStudyHours;
    private Double onlineLearningHours;

    // Constructors
    public PredictionRequest() {}

    // Getters and Setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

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

    @Override
    public String toString() {
        return "PredictionRequest{" +
                "studentId='" + studentId + '\'' +
                ", subjectCode='" + subjectCode + '\'' +
                ", semester='" + semester + '\'' +
                ", overallAverage=" + overallAverage +
                ", averageExamScore=" + averageExamScore +
                ", averageHomeworkScore=" + averageHomeworkScore +
                ", assignmentCompletionRate=" + assignmentCompletionRate +
                ", quizAverageScore=" + quizAverageScore +
                ", projectAverageScore=" + projectAverageScore +
                ", studyTimeWeekly=" + studyTimeWeekly +
                ", overallAttendanceRate=" + overallAttendanceRate +
                ", averageClassParticipation=" + averageClassParticipation +
                ", libraryVisitsWeekly=" + libraryVisitsWeekly +
                ", lateSubmissionsCount=" + lateSubmissionsCount +
                ", parentEducationLevel=" + parentEducationLevel +
                ", parentSupport=" + parentSupport +
                ", extracurricularActivities=" + extracurricularActivities +
                ", internetAccess=" + internetAccess +
                ", previousAcademicPerformance=" + previousAcademicPerformance +
                ", familyIncomeLevel=" + familyIncomeLevel +
                ", mentalHealthScore=" + mentalHealthScore +
                ", physicalActivityHours=" + physicalActivityHours +
                ", sleepHours=" + sleepHours +
                ", homeworkOnTimeRate=" + homeworkOnTimeRate +
                ", examPreparationTime=" + examPreparationTime +
                ", groupStudyHours=" + groupStudyHours +
                ", selfStudyHours=" + selfStudyHours +
                ", onlineLearningHours=" + onlineLearningHours +
                '}';
    }
}