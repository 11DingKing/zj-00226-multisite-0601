package com.hospital.practice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long businessId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BusinessType businessType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalLevel approvalLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalResult result;

    private String approver;

    private String comment;

    @Column(nullable = false)
    private LocalDateTime approvalTime;

    public enum BusinessType {
        MULTI_SITE, CONSULTATION
    }

    public enum ApprovalLevel {
        DEPARTMENT, MEDICAL_AFFAIRS, VICE_PRESIDENT
    }

    public enum ApprovalResult {
        APPROVED, REJECTED
    }
}
