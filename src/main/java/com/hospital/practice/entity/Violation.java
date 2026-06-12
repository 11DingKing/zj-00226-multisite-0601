package com.hospital.practice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "violations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Violation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private LocalDateTime violationTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ViolationType violationType;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private HandlingStatus handlingStatus = HandlingStatus.PENDING;

    private String handlingResult;

    public enum ViolationType {
        UNAUTHORIZED_PRACTICE, ILLEGAL_CONSULTATION_FEE, LATE_RECEIPT, OTHER
    }

    public enum HandlingStatus {
        PENDING, PROCESSING, RESOLVED
    }
}
