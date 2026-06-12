package com.hospital.practice.repository;

import com.hospital.practice.entity.ConsultationApplication;
import com.hospital.practice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ConsultationApplicationRepository extends JpaRepository<ConsultationApplication, Long> {

    List<ConsultationApplication> findByDoctor(Doctor doctor);

    @Query("SELECT c FROM ConsultationApplication c WHERE c.doctor = :doctor " +
           "AND c.status IN :statuses " +
           "AND c.startTime < :endTime AND c.endTime > :startTime")
    List<ConsultationApplication> findPotentiallyOverlapping(@Param("doctor") Doctor doctor,
                                                              @Param("statuses") List<ConsultationApplication.ApplicationStatus> statuses,
                                                              @Param("startTime") LocalDateTime startTime,
                                                              @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(c) FROM ConsultationApplication c WHERE c.doctor = :doctor " +
           "AND c.status = :status " +
           "AND c.startTime >= :monthStart AND c.startTime < :monthEnd")
    long countByDoctorAndMonth(@Param("doctor") Doctor doctor,
                               @Param("status") ConsultationApplication.ApplicationStatus status,
                               @Param("monthStart") LocalDateTime monthStart,
                               @Param("monthEnd") LocalDateTime monthEnd);

    @Query("SELECT COUNT(c) FROM ConsultationApplication c WHERE c.doctor = :doctor " +
           "AND c.status IN :statuses " +
           "AND c.startTime >= :monthStart AND c.startTime < :monthEnd")
    long countByDoctorAndStatusesAndMonth(@Param("doctor") Doctor doctor,
                                          @Param("statuses") List<ConsultationApplication.ApplicationStatus> statuses,
                                          @Param("monthStart") LocalDateTime monthStart,
                                          @Param("monthEnd") LocalDateTime monthEnd);

    @Query("SELECT c FROM ConsultationApplication c WHERE c.status = :status")
    List<ConsultationApplication> findByStatus(@Param("status") ConsultationApplication.ApplicationStatus status);

    List<ConsultationApplication> findByDoctorDepartment(String department);

    @Query("SELECT c FROM ConsultationApplication c WHERE c.status = :status " +
           "AND c.receiptStatus = :receiptStatus " +
           "AND c.endTime < :deadline")
    List<ConsultationApplication> findByStatusAndReceiptStatusAndEndTimeBefore(
            @Param("status") ConsultationApplication.ApplicationStatus status,
            @Param("receiptStatus") ConsultationApplication.ReceiptStatus receiptStatus,
            @Param("deadline") LocalDateTime deadline);
}
