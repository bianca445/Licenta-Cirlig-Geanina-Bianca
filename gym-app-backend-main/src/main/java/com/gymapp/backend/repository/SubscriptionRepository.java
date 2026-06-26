package com.gymapp.backend.repository;

import com.gymapp.backend.entity.Subscription;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    Optional<Subscription> findByUserAndStatus(User user, SubscriptionStatus status);
    boolean existsByUserAndStatusIn(User user, List<SubscriptionStatus> statuses);
    List<Subscription> findByStatusAndEndDateBefore(SubscriptionStatus status, LocalDateTime now);
    Optional<Subscription> findByPaymentIntentId( String paymentIntentId);
    Subscription findFirstByUserOrderByStartDateDesc(User user);
    boolean existsByUser(User user);

    @Query("SELECT s FROM Subscription s JOIN FETCH s.user")
    List<Subscription> findAllWithUser();

    @Query("SELECT s FROM Subscription s JOIN FETCH s.user WHERE s.status = :status")
    List<Subscription> findByStatusWithUser(@Param("status") SubscriptionStatus status);

}
