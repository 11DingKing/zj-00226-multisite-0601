package com.hospital.practice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalRequest {
    @NotNull(message = "业务ID不能为空")
    private Long businessId;
    @NotNull(message = "业务类型不能为空")
    private String businessType;
    @NotNull(message = "审批结果不能为空")
    private String result;
    @NotBlank(message = "审批人不能为空")
    private String approver;
    private String comment;
}
