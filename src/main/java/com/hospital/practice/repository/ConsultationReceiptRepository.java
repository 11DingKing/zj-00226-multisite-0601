package com.hospital.practice.repository;

import com.hospital.practice.entity.ConsultationReceipt;
import com.hospital.practice.entity.ConsultationApplication;
import com.hospital.practice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ConsultationReceiptRepository extends JpaRepository<ConsultationReceipt, Long> {

    Optional<ConsultationReceipt> findByApplication(ConsultationApplication application);

    Optional<ConsultationReceipt> findByApplicationId(Long applicationId);

    List<ConsultationReceipt> findByApplicationDoctor(Doctor doctor);

    List<ConsultationReceipt> findByApplicationDoctorDepartment(String department);

    @Query("SELECT COUNT(r) FROM ConsultationReceipt r WHERE r.application.doctor = :doctor " +
           "AND r.application.startTime >= :start AND r.application.startTime < :end")
    long countByDoctorAndPeriod(@Param("doctor") Doctor doctor,
                                 @Param("start") LocalDateTime start,
                                 @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(r) FROM ConsultationReceipt r WHERE r.application.doctor = :doctor " +
           "AND r.status = :status " +
           "AND r.application.startTime >= :start AND r.application.startTime < :end")
    long countByDoctorAndStatusAndPeriod(@Param("doctor") Doctor doctor,
                                          @Param("status") ConsultationReceipt.ReceiptStatus status,
                                          @Param("start") LocalDateTime start,
                                          @Param("end") LocalDateTime end);
}
