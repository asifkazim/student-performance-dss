package pl.wsb.studentperformancedss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.wsb.studentperformancedss.model.StudentSubjectPerformance;
import pl.wsb.studentperformancedss.model.Subject;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentSubjectPerformanceRepository extends JpaRepository<StudentSubjectPerformance, Long> {

    List<StudentSubjectPerformance> findByStudent_StudentId(String studentId);

    Optional<StudentSubjectPerformance> findByStudent_StudentIdAndSubject_SubjectCodeAndSemester(
            String studentId, String subjectCode, String semester);

    List<StudentSubjectPerformance> findBySubject_SubjectCodeAndSemester(String subjectCode, String semester);

    @Query("SELECT ssp FROM StudentSubjectPerformance ssp WHERE ssp.student.studentId = :studentId AND ssp.semester = :semester")
    List<StudentSubjectPerformance> findByStudentAndSemester(@Param("studentId") String studentId, @Param("semester") String semester);

    @Query("SELECT AVG(ssp.percentage) FROM StudentSubjectPerformance ssp WHERE ssp.subject.subjectCode = :subjectCode")
    Double findAverageScoreBySubject(@Param("subjectCode") String subjectCode);

    @Query("SELECT ssp FROM StudentSubjectPerformance ssp WHERE ssp.percentage >= :minScore AND ssp.percentage <= :maxScore")
    List<StudentSubjectPerformance> findByPercentageBetween(@Param("minScore") Double minScore, @Param("maxScore") Double maxScore);

    @Query("SELECT ssp.subject.subjectName, AVG(ssp.percentage) FROM StudentSubjectPerformance ssp GROUP BY ssp.subject.subjectName")
    List<Object[]> findAverageScoresBySubject();
    
    List<StudentSubjectPerformance> findBySubject(Subject subject);
    
    Optional<StudentSubjectPerformance> findByStudent_StudentIdAndSubject(String studentId, Subject subject);
}