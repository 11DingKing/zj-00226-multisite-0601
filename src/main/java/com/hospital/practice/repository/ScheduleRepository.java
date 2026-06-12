package com.hospital.practice.repository;

import com.hospital.practice.entity.Schedule;
import com.hospital.practice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByDoctor(Doctor doctor);

    @Query("SELECT s FROM Schedule s WHERE s.doctor = :doctor " +
           "AND s.startTime < :endTime AND s.endTime > :startTime")
    List<Schedule> findPotentiallyOverlapping(@Param("doctor") Doctor doctor,
                                              @Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);
}
