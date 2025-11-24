package pl.wsb.studentperformancedss.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.wsb.studentperformancedss.model.StudentFeatures;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentFeaturesRepository extends JpaRepository<StudentFeatures, Long> {
    Optional<StudentFeatures> findByStudent_StudentId(String studentId);

    @Query("SELECT sf FROM StudentFeatures sf WHERE sf.overallAttendanceRate >= :minAttendance")
    List<StudentFeatures> findByAttendanceRateGreaterThanEqual(@Param("minAttendance") Double minAttendance);

    @Query("SELECT AVG(sf.overallAverage) FROM StudentFeatures sf WHERE sf.overallAverage IS NOT NULL")
    Double findAverageOverallScore();

    @Query("SELECT AVG(sf.studyTimeWeekly) FROM StudentFeatures sf")
    Double findAverageStudyTime();

    @Query("SELECT sf FROM StudentFeatures sf WHERE sf.overallAverage >= :minScore")
    List<StudentFeatures> findByOverallAverageGreaterThanEqual(@Param("minScore") Double minScore);

    @Query("SELECT COUNT(sf) FROM StudentFeatures sf WHERE sf.parentSupport = true")
    Long countStudentsWithParentSupport();
}