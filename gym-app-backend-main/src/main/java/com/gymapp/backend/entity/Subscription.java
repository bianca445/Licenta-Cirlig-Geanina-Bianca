package com.gymapp.backend.entity;

import com.gymapp.backend.entity.enums.PaymentMethod;
import com.gymapp.backend.entity.enums.SubscriptionStatus;
import com.gymapp.backend.entity.enums.SubscriptionType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private SubscriptionType type;

    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    private String paymentIntentId;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;
}
