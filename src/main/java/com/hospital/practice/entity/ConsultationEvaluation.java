package com.hospital.practice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_evaluations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private ConsultationApplication application;

    @Column(nullable = false)
    private Integer score;

    @Column(length = 1000)
    private String comment;

    @Column(nullable = false)
    private String evaluator;

    @Column(nullable = false)
    private LocalDateTime evaluatedAt;

    @Builder.Default
    @Column(nullable = false)
    private Boolean flagForAttention = false;
}
