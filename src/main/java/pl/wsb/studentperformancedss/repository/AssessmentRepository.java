package pl.wsb.studentperformancedss.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.wsb.studentperformancedss.model.Assessment;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    List<Assessment> findBySubject_SubjectCode(String subjectCode);

    List<Assessment> findByAssessmentType_TypeName(String typeName);

    @Query("SELECT a FROM Assessment a WHERE a.dueDate BETWEEN :startDate AND :endDate")
    List<Assessment> findAssessmentsDueBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT a FROM Assessment a WHERE a.subject.subjectCode = :subjectCode AND a.assessmentType.typeName = :typeName")
    List<Assessment> findBySubjectAndType(@Param("subjectCode") String subjectCode, @Param("typeName") String typeName);

    @Query("SELECT COUNT(a) FROM Assessment a WHERE a.dueDate < CURRENT_DATE")
    Long countOverdueAssessments();
}