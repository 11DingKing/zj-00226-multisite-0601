package com.hospital.practice.controller;

import com.hospital.practice.dto.ConflictCheckResult;
import com.hospital.practice.dto.StatItem;
import com.hospital.practice.service.PracticeApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StatsAndCheckController {

    private final PracticeApprovalService service;

    @GetMapping("/conflict-check")
    public ConflictCheckResult checkConflict(@RequestParam Long doctorId,
                                              @RequestParam LocalDateTime startTime,
                                              @RequestParam LocalDateTime endTime) {
        return service.checkConflictForDoctor(doctorId, startTime, endTime);
    }

    @GetMapping("/stats/department/{department}")
    public List<StatItem> statsByDepartment(@PathVariable String department,
                                             @RequestParam YearMonth month) {
        return service.getStatsByDepartment(department, month);
    }

    @GetMapping("/stats/doctor/{doctorId}")
    public List<StatItem> statsByDoctor(@PathVariable Long doctorId,
                                         @RequestParam YearMonth month) {
        return service.getStatsByDoctor(doctorId, month);
    }

    @GetMapping("/stats/department-summary")
    public List<StatItem> departmentSummary(@RequestParam YearMonth month) {
        return service.getDepartmentSummary(month);
    }
}
