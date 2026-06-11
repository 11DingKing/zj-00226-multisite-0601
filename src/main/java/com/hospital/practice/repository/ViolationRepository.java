package com.hospital.practice.repository;

import com.hospital.practice.entity.Violation;
import com.hospital.practice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ViolationRepository extends JpaRepository<Violation, Long> {
    List<Violation> findByDoctor(Doctor doctor);
    List<Violation> findByDoctorDepartment(String department);

    @Query("SELECT COUNT(v) FROM Violation v WHERE v.doctor = :doctor " +
           "AND v.violationTime >= :start AND v.violationTime < :end")
    long countByDoctorAndPeriod(@Param("doctor") Doctor doctor,
                                @Param("start") LocalDateTime start,
                                @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(v) FROM Violation v WHERE v.doctor.department = :department " +
           "AND v.violationTime >= :start AND v.violationTime < :end")
    long countByDepartmentAndPeriod(@Param("department") String department,
                                    @Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end);
}
