package com.gymapp.backend.scheduler;

import com.gymapp.backend.entity.enums.SubscriptionStatus;
import com.gymapp.backend.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class SubscriptionScheduler {
    private final SubscriptionRepository subscriptionRepository;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void expireOldSubscriptions(){
        LocalDateTime now = LocalDateTime.now();

        var expiredSubscriptions = subscriptionRepository.findByStatusAndEndDateBefore(
                SubscriptionStatus.ACTIVE, now);

        expiredSubscriptions.forEach(sub -> {
            sub.setStatus(SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(sub);
        });
    }
}
