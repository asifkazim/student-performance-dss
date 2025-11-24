package pl.wsb.studentperformancedss.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_subject_performance", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"student_id", "subject_id", "semester"})
})
public class StudentSubjectPerformance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", referencedColumnName = "student_id") // Reference student_id column directly
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    private String semester;

    @Column(name = "total_marks")
    private Double totalMarks;

    private Double percentage;
    private String grade;

    private Double gpa;

    @Column(name = "rank_in_subject")
    private Integer rankInSubject;

    @Column(name = "attendance_rate")
    private Double attendanceRate;

    @Column(name = "class_participation")
    private Integer classParticipation;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Constructors
    public StudentSubjectPerformance() {}

    public StudentSubjectPerformance(Student student, Subject subject, String semester,
                                     Double totalMarks, Double attendanceRate, Integer classParticipation) {
        this.student = student;
        this.subject = subject;
        this.semester = semester;
        this.totalMarks = totalMarks;
        this.percentage = totalMarks;
        this.grade = calculateGrade(totalMarks);
        this.gpa = calculateGPA(this.grade);
        this.attendanceRate = attendanceRate;
        this.classParticipation = classParticipation;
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

    private Double calculateGPA(String grade) {
        switch (grade) {
            case "A+": return 4.0;
            case "A": return 4.0;
            case "A-": return 3.7;
            case "B+": return 3.3;
            case "B": return 3.0;
            case "B-": return 2.7;
            case "C+": return 2.3;
            case "C": return 2.0;
            case "C-": return 1.7;
            default: return 0.0;
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public Double getTotalMarks() { return totalMarks; }
    public void setTotalMarks(Double totalMarks) {
        this.totalMarks = totalMarks;
        this.percentage = totalMarks;
        this.grade = calculateGrade(totalMarks);
        this.gpa = calculateGPA(this.grade);
    }

    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public Double getGpa() { return gpa; }
    public void setGpa(Double gpa) { this.gpa = gpa; }

    public Integer getRankInSubject() { return rankInSubject; }
    public void setRankInSubject(Integer rankInSubject) { this.rankInSubject = rankInSubject; }

    public Double getAttendanceRate() { return attendanceRate; }
    public void setAttendanceRate(Double attendanceRate) { this.attendanceRate = attendanceRate; }

    public Integer getClassParticipation() { return classParticipation; }
    public void setClassParticipation(Integer classParticipation) { this.classParticipation = classParticipation; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}