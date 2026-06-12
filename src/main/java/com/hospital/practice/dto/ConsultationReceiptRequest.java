package com.hospital.practice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConsultationReceiptRequest {
    @NotNull(message = "会诊申请ID不能为空")
    private Long applicationId;
    @NotNull(message = "实际到岗时间不能为空")
    private LocalDateTime actualArrivalTime;
    @NotBlank(message = "会诊对象不能为空")
    private String consultationTarget;
    @NotBlank(message = "过程小结不能为空")
    private String processSummary;
}
