package org.example.placement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByBranch(String branch);
    List<Student> findByHasBacklogs(Boolean hasBacklogs);
    List<Student> findByVerdictOrderByProbabilityDesc(String verdict);
    List<Student> findByProbabilityGreaterThan(BigDecimal threshold);

    @Query("SELECT ROUND(AVG(s.probability), 2) FROM Student s")
    BigDecimal findAverageProbability();

    @Query("SELECT COUNT(s) FROM Student s WHERE s.verdict = :verdict")
    Long countByVerdict(@Param("verdict") String verdict);

    @Query("SELECT s FROM Student s ORDER BY s.probability DESC")
    List<Student> findTopByProbability(org.springframework.data.domain.Pageable pageable);

    @Query("SELECT s FROM Student s WHERE DATE(s.createdAt) = CURRENT_DATE ORDER BY s.createdAt DESC")
    List<Student> findTodaySubmissions();

    @Query("SELECT s.branch, ROUND(AVG(s.probability),2), COUNT(s) " +
            "FROM Student s GROUP BY s.branch ORDER BY AVG(s.probability) DESC")
    List<Object[]> findBranchWiseStats();
}
