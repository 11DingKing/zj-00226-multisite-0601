package com.hospital.practice.repository;

import com.hospital.practice.entity.ConsultationEvaluation;
import com.hospital.practice.entity.ConsultationApplication;
import com.hospital.practice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ConsultationEvaluationRepository extends JpaRepository<ConsultationEvaluation, Long> {

    Optional<ConsultationEvaluation> findByApplication(ConsultationApplication application);

    Optional<ConsultationEvaluation> findByApplicationId(Long applicationId);

    List<ConsultationEvaluation> findByApplicationDoctor(Doctor doctor);

    List<ConsultationEvaluation> findByApplicationDoctorDepartment(String department);

    @Query("SELECT AVG(e.score) FROM ConsultationEvaluation e WHERE e.application.doctor = :doctor " +
           "AND e.application.startTime >= :start AND e.application.startTime < :end")
    Double findAverageScoreByDoctorAndPeriod(@Param("doctor") Doctor doctor,
                                              @Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(e) FROM ConsultationEvaluation e WHERE e.application.doctor = :doctor " +
           "AND e.score < :threshold " +
           "AND e.application.startTime >= :start AND e.application.startTime < :end")
    long countLowScoreByDoctorAndPeriod(@Param("doctor") Doctor doctor,
                                         @Param("threshold") int threshold,
                                         @Param("start") LocalDateTime start,
                                         @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(e) FROM ConsultationEvaluation e WHERE e.application.doctor = :doctor " +
           "AND e.flagForAttention = true " +
           "AND e.application.startTime >= :start AND e.application.startTime < :end")
    long countFlaggedByDoctorAndPeriod(@Param("doctor") Doctor doctor,
                                        @Param("start") LocalDateTime start,
                                        @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(e) FROM ConsultationEvaluation e WHERE e.application.doctor = :doctor " +
           "AND e.application.startTime >= :start AND e.application.startTime < :end")
    long countByDoctorAndPeriod(@Param("doctor") Doctor doctor,
                                 @Param("start") LocalDateTime start,
                                 @Param("end") LocalDateTime end);
}
