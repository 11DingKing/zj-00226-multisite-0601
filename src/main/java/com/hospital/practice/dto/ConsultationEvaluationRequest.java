package com.hospital.practice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConsultationEvaluationRequest {
    @NotNull(message = "会诊申请ID不能为空")
    private Long applicationId;
    @NotNull(message = "评价分数不能为空")
    @Min(value = 1, message = "评价分数最低为1分")
    @Max(value = 5, message = "评价分数最高为5分")
    private Integer score;
    private String comment;
    @NotBlank(message = "评价人不能为空")
    private String evaluator;
}
