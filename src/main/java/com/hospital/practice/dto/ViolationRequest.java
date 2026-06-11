package com.hospital.practice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ViolationRequest {
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    @NotBlank(message = "违规描述不能为空")
    private String description;
    @NotNull(message = "违规时间不能为空")
    private LocalDateTime violationTime;
    @NotNull(message = "违规类型不能为空")
    private String violationType;
}
