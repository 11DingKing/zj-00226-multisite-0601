package com.hospital.practice.repository;

import com.hospital.practice.entity.MultiSiteRegistration;
import com.hospital.practice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface MultiSiteRegistrationRepository extends JpaRepository<MultiSiteRegistration, Long> {

    List<MultiSiteRegistration> findByDoctor(Doctor doctor);

    @Query("SELECT m FROM MultiSiteRegistration m WHERE m.doctor = :doctor " +
           "AND m.status IN :statuses " +
           "AND m.startTime < :endTime AND m.endTime > :startTime")
    List<MultiSiteRegistration> findPotentiallyOverlapping(@Param("doctor") Doctor doctor,
                                                           @Param("statuses") List<MultiSiteRegistration.RegistrationStatus> statuses,
                                                           @Param("startTime") LocalDateTime startTime,
                                                           @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(m) FROM MultiSiteRegistration m WHERE m.doctor = :doctor " +
           "AND m.status = :status " +
           "AND m.startTime >= :monthStart AND m.startTime < :monthEnd")
    long countByDoctorAndMonth(@Param("doctor") Doctor doctor,
                               @Param("status") MultiSiteRegistration.RegistrationStatus status,
                               @Param("monthStart") LocalDateTime monthStart,
                               @Param("monthEnd") LocalDateTime monthEnd);

    @Query("SELECT COUNT(m) FROM MultiSiteRegistration m WHERE m.doctor = :doctor " +
           "AND m.status IN :statuses " +
           "AND m.startTime >= :monthStart AND m.startTime < :monthEnd")
    long countByDoctorAndStatusesAndMonth(@Param("doctor") Doctor doctor,
                                          @Param("statuses") List<MultiSiteRegistration.RegistrationStatus> statuses,
                                          @Param("monthStart") LocalDateTime monthStart,
                                          @Param("monthEnd") LocalDateTime monthEnd);

    @Query("SELECT m FROM MultiSiteRegistration m WHERE m.status = :status")
    List<MultiSiteRegistration> findByStatus(@Param("status") MultiSiteRegistration.RegistrationStatus status);

    List<MultiSiteRegistration> findByDoctorDepartment(String department);
}
