package com.hospital.practice.controller;

import com.hospital.practice.dto.MultiSiteRegistrationRequest;
import com.hospital.practice.entity.MultiSiteRegistration;
import com.hospital.practice.repository.MultiSiteRegistrationRepository;
import com.hospital.practice.service.PracticeApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/multi-site-registrations")
@RequiredArgsConstructor
public class MultiSiteRegistrationController {

    private final PracticeApprovalService service;
    private final MultiSiteRegistrationRepository repository;

    @PostMapping
    public MultiSiteRegistration submit(@Valid @RequestBody MultiSiteRegistrationRequest request) {
        return service.submitMultiSiteRegistration(request);
    }

    @GetMapping
    public List<MultiSiteRegistration> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public MultiSiteRegistration get(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("备案记录不存在"));
    }

    @GetMapping("/doctor/{doctorId}")
    public List<MultiSiteRegistration> listByDoctor(@PathVariable Long doctorId) {
        return repository.findByDoctor(
                repository.findById(doctorId).map(MultiSiteRegistration::getDoctor)
                        .orElseThrow(() -> new RuntimeException("医生不存在")));
    }

    @GetMapping("/status/{status}")
    public List<MultiSiteRegistration> listByStatus(@PathVariable MultiSiteRegistration.RegistrationStatus status) {
        return repository.findByStatus(status);
    }

    @GetMapping("/department/{department}")
    public List<MultiSiteRegistration> listByDepartment(@PathVariable String department) {
        return repository.findByDoctorDepartment(department);
    }
}
