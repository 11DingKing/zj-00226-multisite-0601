package com.hospital.practice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConsultationApplicationRequest {
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    @NotBlank(message = "目标机构不能为空")
    private String targetInstitution;
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    @NotBlank(message = "会诊目的不能为空")
    private String purpose;
}
