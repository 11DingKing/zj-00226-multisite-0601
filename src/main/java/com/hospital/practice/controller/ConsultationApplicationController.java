package com.hospital.practice.controller;

import com.hospital.practice.dto.ConsultationApplicationRequest;
import com.hospital.practice.entity.ConsultationApplication;
import com.hospital.practice.repository.ConsultationApplicationRepository;
import com.hospital.practice.service.PracticeApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultation-applications")
@RequiredArgsConstructor
public class ConsultationApplicationController {

    private final PracticeApprovalService service;
    private final ConsultationApplicationRepository repository;

    @PostMapping
    public ConsultationApplication submit(@Valid @RequestBody ConsultationApplicationRequest request) {
        return service.submitConsultationApplication(request);
    }

    @GetMapping
    public List<ConsultationApplication> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ConsultationApplication get(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("会诊申请不存在"));
    }

    @GetMapping("/doctor/{doctorId}")
    public List<ConsultationApplication> listByDoctor(@PathVariable Long doctorId) {
        return repository.findByDoctor(
                repository.findById(doctorId).map(ConsultationApplication::getDoctor)
                        .orElseThrow(() -> new RuntimeException("医生不存在")));
    }

    @GetMapping("/status/{status}")
    public List<ConsultationApplication> listByStatus(@PathVariable ConsultationApplication.ApplicationStatus status) {
        return repository.findByStatus(status);
    }

    @GetMapping("/department/{department}")
    public List<ConsultationApplication> listByDepartment(@PathVariable String department) {
        return repository.findByDoctorDepartment(department);
    }
}
