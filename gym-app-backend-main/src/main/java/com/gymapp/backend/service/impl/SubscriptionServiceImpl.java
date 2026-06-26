package com.gymapp.backend.service.impl;

import com.gymapp.backend.dto.AdminSubscriptionDTO;
import com.gymapp.backend.dto.SubscriptionRequestDTO;
import com.gymapp.backend.dto.SubscriptionResponseDTO;
import com.gymapp.backend.entity.Subscription;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.enums.PaymentMethod;
import com.gymapp.backend.entity.enums.SubscriptionStatus;
import com.gymapp.backend.entity.enums.SubscriptionType;
import com.gymapp.backend.exception.InvalidCredentialsException;
import com.gymapp.backend.mapper.SubscriptionMapper;
import com.gymapp.backend.repository.SubscriptionRepository;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.service.SubscriptionService;
import com.stripe.Stripe;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final SubscriptionMapper subscriptionMapper;

    @Value("${stripe.api-key}")
    private String stripeApiKey;

    @Override
    @Transactional
    public String createSubscription(UUID userId, SubscriptionRequestDTO request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (subscriptionRepository.existsByUserAndStatusIn(user, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.PENDING))) {
            throw new RuntimeException("User already has an active or pending subscription");
        }

        BigDecimal price = calculatePrice(request.getType());

        if (request.getPaymentMethod() == PaymentMethod.CASH) {
            saveSubscription(user, request.getType(), SubscriptionStatus.PENDING, null, price, null, null, PaymentMethod.CASH);
            return "waiting for cash payment";
        }

        Stripe.apiKey = stripeApiKey;

        try{
            long amountInCents = price.movePointRight(2).longValue();

            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountInCents)
                    .setCurrency("ron")
                    .build();

            PaymentIntent intent = PaymentIntent.create(params);

            saveSubscription(user, request.getType(), SubscriptionStatus.PENDING, intent.getId(), price, null, null, PaymentMethod.STRIPE);
            return intent.getClientSecret();
        } catch (Exception e){
            throw new RuntimeException("Stripe error: " + e.getMessage());
        }
    }

    private void saveSubscription(User user, SubscriptionType type, SubscriptionStatus status, String paymentIntentId, BigDecimal price, LocalDateTime start, LocalDateTime end, PaymentMethod method) {
        Subscription subscription = Subscription.builder()
                .user(user)
                .type(type)
                .status(status)
                .paymentIntentId(paymentIntentId)
                .price(price)
                .startDate(start)
                .endDate(end)
                .paymentMethod(method)
                .build();
        subscriptionRepository.save(subscription);
    }

    private BigDecimal calculatePrice(SubscriptionType type) {
        return switch (type) {
            case DAY_PASS -> new BigDecimal("20.00");
            case MONTHLY -> new BigDecimal("150.00");
            case YEARLY -> new BigDecimal("1500.00");
        };
    }

    private LocalDateTime calculateEndDate(LocalDate start, SubscriptionType type) {
        return switch (type) {
            case DAY_PASS -> start.atTime(23, 59, 59);
            case MONTHLY  -> start.plusMonths(1).minusDays(1).atTime(23, 59, 59);
            case YEARLY   -> start.plusYears(1).minusDays(1).atTime(23, 59, 59);
        };
    }

    @Override
    public SubscriptionResponseDTO getActiveSubscription(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        return subscriptionRepository.findByUserAndStatus(user, SubscriptionStatus.PENDING)
                .or(() -> subscriptionRepository.findByUserAndStatus(user, SubscriptionStatus.ACTIVE))
                .or(() -> subscriptionRepository.findByUserAndStatus(user, SubscriptionStatus.EXPIRED))
                .or(() -> subscriptionRepository.findByUserAndStatus(user, SubscriptionStatus.FAILED))
                .map(sub -> subscriptionMapper.toResponseDTO(subscriptionMapper.toModel(sub)))
                .orElse(new SubscriptionResponseDTO("NONE"));
    }

    @Override
    @Transactional
    public void handleStripeEvent(Event event) {
        com.stripe.model.StripeObject stripeObject = event.getData().getObject();

        if (stripeObject instanceof PaymentIntent) {
            PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
            String paymentIntentId = paymentIntent.getId();

            if ("payment_intent.succeeded".equals(event.getType())) {
                handlePaymentSuccess(paymentIntentId);
            } else if ("payment_intent.payment_failed".equals(event.getType())) {
                handlePaymentFailure(paymentIntentId);
            }
        }
    }

    private void handlePaymentSuccess(String paymentIntentId) {
        subscriptionRepository.findByPaymentIntentId(paymentIntentId).ifPresent(sub -> {
            if (sub.getStatus() != SubscriptionStatus.ACTIVE) {
                LocalDateTime now = LocalDateTime.now();
                sub.setStatus(SubscriptionStatus.ACTIVE);
                sub.setPaymentMethod(PaymentMethod.STRIPE);
                sub.setStartDate(now);
                sub.setEndDate(calculateEndDate(now.toLocalDate(), sub.getType()));
                subscriptionRepository.save(sub);
            }
        });
    }

    private void handlePaymentFailure(String paymentIntentId) {
        subscriptionRepository.findByPaymentIntentId(paymentIntentId)
                .ifPresent(sub -> {
                    sub.setStatus(SubscriptionStatus.FAILED);
                    subscriptionRepository.save(sub);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminSubscriptionDTO> getAllAdminSubscriptions(SubscriptionStatus status) {
        List<Subscription> subs = (status == null) ?
                subscriptionRepository.findAllWithUser() :
                subscriptionRepository.findByStatusWithUser(status);

        return subs.stream().map(sub -> AdminSubscriptionDTO.builder()
                        .id(sub.getId())
                        .userId(sub.getUser().getId())
                        .userEmail(sub.getUser().getEmail())
                        .userName(sub.getUser().getFirstName() + " " + sub.getUser().getLastName())
                        .startDate(sub.getStartDate())
                        .endDate(sub.getEndDate())
                        .status(sub.getStatus())
                        .type(sub.getType())
                        .paymentMethod(sub.getPaymentMethod() != null ? sub.getPaymentMethod().name() : "N/A")
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public void approveCashPayment(UUID subscriptionId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        if (sub.getStatus() != SubscriptionStatus.PENDING) {
            throw new RuntimeException("only PENDING subscriptions can be approved");
        }

        LocalDateTime now = LocalDateTime.now();
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setStartDate(now);
        sub.setEndDate(calculateEndDate(now.toLocalDate(), sub.getType()));

        subscriptionRepository.save(sub);
    }

    @Override
    @Transactional
    public void deleteSubscription(UUID subscriptionId) {
        if (!subscriptionRepository.existsById(subscriptionId)) {
            throw new RuntimeException("Subscription not found");
        }
        subscriptionRepository.deleteById(subscriptionId);
    }
}
