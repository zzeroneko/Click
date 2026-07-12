package com.example.final_project.repository;

import com.example.final_project.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
  Optional<Member> findByIdAndProviderIsNull(Long id);

  boolean existsByUsername(String username);

  @Query("SELECT FUNCTION('DATE_FORMAT', m.created, '%Y-%m') as month, COUNT(m.id) as count FROM Member m GROUP BY month ORDER BY month DESC")
  List<Object[]> findMonthlyJoinTrend();

  @Query(value = "SELECT CASE " +
      "WHEN TIMESTAMPDIFF(YEAR, m.birth, CURDATE()) < 20 THEN '10대' " +
      "WHEN TIMESTAMPDIFF(YEAR, m.birth, CURDATE()) < 30 THEN '20대' " +
      "WHEN TIMESTAMPDIFF(YEAR, m.birth, CURDATE()) < 40 THEN '30대' " +
      "WHEN TIMESTAMPDIFF(YEAR, m.birth, CURDATE()) < 50 THEN '40대' " +
      "WHEN TIMESTAMPDIFF(YEAR, m.birth, CURDATE()) < 60 THEN '50대' " +
      "ELSE '60대 이상' END AS ageGroup, COUNT(m.id) AS count " +
      "FROM members m WHERE m.birth IS NOT NULL GROUP BY ageGroup", nativeQuery = true)
  List<Object[]> findAgeDistribution();

  Optional<Member> findByEmailAndProvider(String email, String provider);

  boolean existsByEmailAndProvider(String email, String provider);

  Optional<Member> findByUsername(String username);

  Optional<Member> findByUsernameAndProviderIsNull(String username);

  boolean existsByEmail(String email);

}
