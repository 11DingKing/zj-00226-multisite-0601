package com.hospital.practice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false)
    private String targetInstitution;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private String purpose;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    private String rejectReason;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReceiptStatus receiptStatus = ReceiptStatus.PENDING;

    public enum ReceiptStatus {
        PENDING, SUBMITTED, OVERDUE
    }

    public enum ApplicationStatus {
        PENDING, DEPT_APPROVED, MED_APPROVED, LEADER_APPROVED, REJECTED, CANCELLED
    }
}
