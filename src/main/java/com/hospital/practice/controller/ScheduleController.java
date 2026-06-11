package com.hospital.practice.controller;

import com.hospital.practice.entity.Schedule;
import com.hospital.practice.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleRepository repository;

    @GetMapping
    public List<Schedule> list() {
        return repository.findAll();
    }

    @GetMapping("/doctor/{doctorId}")
    public List<Schedule> listByDoctor(@PathVariable Long doctorId) {
        return repository.findByDoctor(
                repository.findById(doctorId).map(Schedule::getDoctor)
                        .orElseThrow(() -> new RuntimeException("医生不存在")));
    }
}
