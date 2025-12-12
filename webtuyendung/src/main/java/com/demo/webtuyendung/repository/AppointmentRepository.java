package com.demo.webtuyendung.repository;

import com.demo.webtuyendung.entity.AppointmentEntity;
import com.demo.webtuyendung.entity.CommentEntity;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@SpringBootApplication
public interface AppointmentRepository extends JpaRepository<AppointmentEntity, Integer> {
        List<AppointmentEntity> findTop5ByOrderByAppointmentDateDesc();

        long countByAppointmentDateAfter(LocalDateTime currentDateTime);

        @Query("""
                            SELECT COUNT(a)
                            FROM AppointmentEntity a
                            WHERE a.candidate.post.request.department = :department
                        """)
        Long countByDepartment(@Param("department") String department);

        @Query("""
                            SELECT COUNT(a)
                            FROM AppointmentEntity a
                            WHERE a.candidate.post.request.department = :department
                              AND a.appointmentDate > :dateTime
                        """)
        Long countByDepartmentAndAppointmentDateAfter(
                        @Param("department") String department,
                        @Param("dateTime") LocalDateTime dateTime);

        @Query("""
                            SELECT a
                            FROM AppointmentEntity a
                            WHERE a.candidate.post.request.department = :department
                            ORDER BY a.appointmentDate DESC
                        """)
        List<AppointmentEntity> findTop5ByDepartmentOrderByAppointmentDateDesc(@Param("department") String department);

        void deleteByCandidateId(Integer candidateId);

        List<AppointmentEntity> findByCandidateId(Integer candidateId);

}
