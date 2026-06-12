package com.hospital.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatItem {
    private String key;
    private long totalCount;
    private long violationCount;
    private long multiSiteCount;
    private long consultationCount;

    public StatItem(String key, long totalCount, long violationCount) {
        this.key = key;
        this.totalCount = totalCount;
        this.violationCount = violationCount;
        this.multiSiteCount = 0;
        this.consultationCount = 0;
    }
}
