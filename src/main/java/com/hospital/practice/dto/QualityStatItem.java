package com.hospital.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QualityStatItem {
    private String key;
    private long totalConsultations;
    private long receiptSubmittedCount;
    private long overdueCount;
    private double averageScore;
    private long lowScoreCount;
    private long flaggedCount;
}
