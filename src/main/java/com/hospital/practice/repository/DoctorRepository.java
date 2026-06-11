package com.hospital.practice.repository;

import com.hospital.practice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByEmployeeNo(String employeeNo);
    List<Doctor> findByDepartment(String department);
    List<Doctor> findByActiveTrue();
}
