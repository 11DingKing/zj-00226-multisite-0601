package com.hospital.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatItem {
    private String key;
    private long totalCount;
    private long violationCount;
}
