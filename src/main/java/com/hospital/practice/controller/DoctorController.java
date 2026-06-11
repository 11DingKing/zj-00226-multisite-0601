package com.hospital.practice.controller;

import com.hospital.practice.entity.Doctor;
import com.hospital.practice.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorRepository doctorRepository;

    @GetMapping
    public List<Doctor> list() {
        return doctorRepository.findByActiveTrue();
    }

    @GetMapping("/{id}")
    public Doctor get(@PathVariable Long id) {
        return doctorRepository.findById(id).orElseThrow(() -> new RuntimeException("医生不存在"));
    }

    @GetMapping("/department/{department}")
    public List<Doctor> listByDepartment(@PathVariable String department) {
        return doctorRepository.findByDepartment(department);
    }
}
