package com.hospital.practice.controller;

import com.hospital.practice.dto.ApprovalRequest;
import com.hospital.practice.entity.ApprovalRecord;
import com.hospital.practice.repository.ApprovalRecordRepository;
import com.hospital.practice.service.PracticeApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final PracticeApprovalService service;
    private final ApprovalRecordRepository repository;

    @PostMapping
    public ApprovalRecord approve(@Valid @RequestBody ApprovalRequest request) {
        return service.approve(request);
    }

    @GetMapping("/business/{businessId}/{businessType}")
    public List<ApprovalRecord> listByBusiness(@PathVariable Long businessId,
                                                @PathVariable ApprovalRecord.BusinessType businessType) {
        return repository.findByBusinessIdAndBusinessTypeOrderByApprovalTimeAsc(businessId, businessType);
    }
}
