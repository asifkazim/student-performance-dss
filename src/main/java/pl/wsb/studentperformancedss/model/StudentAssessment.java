package pl.wsb.studentperformancedss.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_assessments", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"student_id", "assessment_id"})
})
public class StudentAssessment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", referencedColumnName = "student_id") // Reference student_id column directly
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id")
    private Assessment assessment;

    @Column(name = "marks_obtained")
    private Double marksObtained;

    private Double percentage;
    private String grade;

    @Column(name = "submission_date")
    private LocalDateTime submissionDate;

    private String status; // PENDING, SUBMITTED, GRADED, LATE, MISSED
    private String feedback;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // Constructors
    public StudentAssessment() {}

    public StudentAssessment(Student student, Assessment assessment, Double marksObtained) {
        this.student = student;
        this.assessment = assessment;
        this.marksObtained = marksObtained;
        this.percentage = (marksObtained / assessment.getMaxMarks()) * 100;
        this.grade = calculateGrade(this.percentage);
        this.status = "GRADED";
    }

    private String calculateGrade(Double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 85) return "A";
        if (percentage >= 80) return "A-";
        if (percentage >= 75) return "B+";
        if (percentage >= 70) return "B";
        if (percentage >= 65) return "B-";
        if (percentage >= 60) return "C+";
        if (percentage >= 55) return "C";
        if (percentage >= 50) return "C-";
        return "F";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Assessment getAssessment() { return assessment; }
    public void setAssessment(Assessment assessment) { this.assessment = assessment; }

    public Double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(Double marksObtained) {
        this.marksObtained = marksObtained;
        if (marksObtained != null && assessment != null && assessment.getMaxMarks() != null) {
            this.percentage = (marksObtained / assessment.getMaxMarks()) * 100;
            this.grade = calculateGrade(this.percentage);
        }
    }

    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate = submissionDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
