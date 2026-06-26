package com.gymapp.backend.entity;

import com.gymapp.backend.entity.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "client_trainer", indexes = {
        @Index(name = "idx_trainer_id", columnList = "trainer_id"),
        @Index(name = "idx_client_id", columnList = "client_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientTrainer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trainer_id")
    private User trainer;

    @OneToOne
    @JoinColumn(name = "client_id", unique = true)
    private User client;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RequestStatus status;
}