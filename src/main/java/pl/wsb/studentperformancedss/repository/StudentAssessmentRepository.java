package pl.wsb.studentperformancedss.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.wsb.studentperformancedss.model.StudentAssessment;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentAssessmentRepository extends JpaRepository<StudentAssessment, Long> {

    List<StudentAssessment> findByStudent_StudentId(String studentId);

    List<StudentAssessment> findByAssessment_Subject_SubjectCodeAndStudent_StudentId(String subjectCode, String studentId);

    Optional<StudentAssessment> findByStudent_StudentIdAndAssessment_Id(String studentId, Long assessmentId);

    @Query("SELECT sa FROM StudentAssessment sa WHERE sa.student.studentId = :studentId AND sa.assessment.assessmentType.typeName = :typeName")
    List<StudentAssessment> findByStudentAndAssessmentType(@Param("studentId") String studentId, @Param("typeName") String typeName);

    @Query("SELECT AVG(sa.percentage) FROM StudentAssessment sa WHERE sa.student.studentId = :studentId AND sa.assessment.assessmentType.typeName = :typeName")
    Double findAverageScoreByStudentAndAssessmentType(@Param("studentId") String studentId, @Param("typeName") String typeName);

    @Query("SELECT COUNT(sa) FROM StudentAssessment sa WHERE sa.status = 'LATE' AND sa.student.studentId = :studentId")
    Long countLateSubmissionsByStudent(@Param("studentId") String studentId);

    @Query("SELECT sa.assessment.assessmentType.typeName, AVG(sa.percentage) FROM StudentAssessment sa WHERE sa.student.studentId = :studentId GROUP BY sa.assessment.assessmentType.typeName")
    List<Object[]> findAverageScoresByAssessmentTypeForStudent(@Param("studentId") String studentId);
}