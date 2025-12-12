package com.demo.webtuyendung.repository;

import com.demo.webtuyendung.entity.PostEntity;
import com.demo.webtuyendung.entity.RequestEntity;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@SpringBootApplication
public interface PostRepository extends JpaRepository<PostEntity, Integer> {
        @EntityGraph(attributePaths = "candidates")
        List<PostEntity> findAllByRequest(RequestEntity request);

        @Query("SELECT MONTH(p.createdAt) AS month, COUNT(p) AS count FROM PostEntity p " +
                        "WHERE YEAR(p.createdAt) = :year " +
                        "GROUP BY MONTH(p.createdAt) ORDER BY month ASC")
        List<Object[]> countPostsByMonth(@Param("year") int year);

        @Query("SELECT MONTH(p.createdAt) AS month, COUNT(p) AS count FROM PostEntity p " +
                        "WHERE YEAR(p.createdAt) = :year AND p.request.department = :department " +
                        "GROUP BY MONTH(p.createdAt) ORDER BY month ASC")
        List<Object[]> countPostsDepartmentByMonth(
                        @Param("year") int year,
                        @Param("department") String department);

        @Query("""
                            SELECT COUNT(p)
                            FROM PostEntity p
                            WHERE p.request.department = :department
                        """)
        Long countByDepartment(@Param("department") String department);

}
