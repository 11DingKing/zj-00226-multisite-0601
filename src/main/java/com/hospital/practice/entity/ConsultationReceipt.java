package com.hospital.practice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_receipts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private ConsultationApplication application;

    @Column(nullable = false)
    private LocalDateTime actualArrivalTime;

    @Column(nullable = false)
    private String consultationTarget;

    @Column(nullable = false, length = 2000)
    private String processSummary;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReceiptStatus status = ReceiptStatus.NORMAL;

    public enum ReceiptStatus {
        NORMAL, OVERDUE
    }
}
