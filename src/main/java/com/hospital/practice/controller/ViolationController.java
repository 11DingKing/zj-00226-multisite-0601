package com.hospital.practice.controller;

import com.hospital.practice.dto.ViolationRequest;
import com.hospital.practice.entity.Violation;
import com.hospital.practice.repository.ViolationRepository;
import com.hospital.practice.service.PracticeApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/violations")
@RequiredArgsConstructor
public class ViolationController {

    private final PracticeApprovalService service;
    private final ViolationRepository repository;

    @PostMapping
    public Violation register(@Valid @RequestBody ViolationRequest request) {
        return service.registerViolation(request);
    }

    @GetMapping
    public List<Violation> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Violation get(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("违规记录不存在"));
    }

    @GetMapping("/doctor/{doctorId}")
    public List<Violation> listByDoctor(@PathVariable Long doctorId) {
        return repository.findByDoctor(
                repository.findById(doctorId).map(Violation::getDoctor)
                        .orElseThrow(() -> new RuntimeException("医生不存在")));
    }

    @PutMapping("/{id}/handle")
    public Violation handle(@PathVariable Long id, @RequestParam String handlingResult) {
        return service.handleViolation(id, handlingResult);
    }

    @GetMapping("/department/{department}")
    public List<Violation> listByDepartment(@PathVariable String department) {
        return repository.findByDoctorDepartment(department);
    }
}
