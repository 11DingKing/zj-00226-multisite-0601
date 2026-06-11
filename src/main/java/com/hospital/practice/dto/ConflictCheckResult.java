package com.hospital.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class ConflictCheckResult {
    private boolean hasConflict;
    private List<String> conflictDetails;
    private boolean frequencyWarning;
    private String frequencyWarningMessage;
}
