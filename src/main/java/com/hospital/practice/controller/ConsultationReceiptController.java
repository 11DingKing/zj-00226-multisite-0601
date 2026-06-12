package com.hospital.practice.controller;

import com.hospital.practice.dto.ConsultationEvaluationRequest;
import com.hospital.practice.dto.ConsultationReceiptRequest;
import com.hospital.practice.dto.QualityStatItem;
import com.hospital.practice.entity.ConsultationEvaluation;
import com.hospital.practice.entity.ConsultationReceipt;
import com.hospital.practice.entity.Doctor;
import com.hospital.practice.repository.ConsultationEvaluationRepository;
import com.hospital.practice.repository.ConsultationReceiptRepository;
import com.hospital.practice.repository.DoctorRepository;
import com.hospital.practice.service.PracticeApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/consultation-receipts")
@RequiredArgsConstructor
public class ConsultationReceiptController {

    private final PracticeApprovalService service;
    private final ConsultationReceiptRepository receiptRepository;
    private final ConsultationEvaluationRepository evaluationRepository;
    private final DoctorRepository doctorRepository;

    @PostMapping("/submit")
    public ConsultationReceipt submitReceipt(@Valid @RequestBody ConsultationReceiptRequest request) {
        return service.submitReceipt(request);
    }

    @PostMapping("/evaluate")
    public ConsultationEvaluation submitEvaluation(@Valid @RequestBody ConsultationEvaluationRequest request) {
        return service.submitEvaluation(request);
    }

    @PostMapping("/process-overdue")
    public int processOverdue() {
        return service.processOverdueReceipts();
    }

    @GetMapping("/application/{applicationId}")
    public ConsultationReceipt getReceiptByApplication(@PathVariable Long applicationId) {
        return receiptRepository.findByApplicationId(applicationId)
                .orElseThrow(() -> new RuntimeException("该会诊暂无回执记录"));
    }

    @GetMapping("/evaluation/application/{applicationId}")
    public ConsultationEvaluation getEvaluationByApplication(@PathVariable Long applicationId) {
        return evaluationRepository.findByApplicationId(applicationId)
                .orElseThrow(() -> new RuntimeException("该会诊暂无评价记录"));
    }

    @GetMapping("/doctor/{doctorId}")
    public List<ConsultationReceipt> listReceiptsByDoctor(@PathVariable Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        return receiptRepository.findByApplicationDoctor(doctor);
    }

    @GetMapping("/department/{department}")
    public List<ConsultationReceipt> listReceiptsByDepartment(@PathVariable String department) {
        return receiptRepository.findByApplicationDoctorDepartment(department);
    }

    @GetMapping("/evaluations/doctor/{doctorId}")
    public List<ConsultationEvaluation> listEvaluationsByDoctor(@PathVariable Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        return evaluationRepository.findByApplicationDoctor(doctor);
    }

    @GetMapping("/evaluations/department/{department}")
    public List<ConsultationEvaluation> listEvaluationsByDepartment(@PathVariable String department) {
        return evaluationRepository.findByApplicationDoctorDepartment(department);
    }

    @GetMapping("/quality-stats/department/{department}")
    public List<QualityStatItem> qualityStatsByDepartment(@PathVariable String department,
                                                           @RequestParam YearMonth month) {
        return service.getQualityStatsByDepartment(department, month);
    }

    @GetMapping("/quality-stats/doctor/{doctorId}")
    public QualityStatItem qualityStatsByDoctor(@PathVariable Long doctorId,
                                                 @RequestParam YearMonth month) {
        return service.getQualityStatsByDoctor(doctorId, month);
    }

    @GetMapping("/quality-stats/department-summary")
    public List<QualityStatItem> qualityDepartmentSummary(@RequestParam YearMonth month) {
        return service.getQualityDepartmentSummary(month);
    }
}
