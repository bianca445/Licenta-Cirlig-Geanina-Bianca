package com.gymapp.backend.mapper;

import com.gymapp.backend.dto.SubscriptionRequestDTO;
import com.gymapp.backend.dto.SubscriptionResponseDTO;
import com.gymapp.backend.entity.Subscription;
import com.gymapp.backend.service.model.SubscriptionModel;

import java.util.UUID;

public interface SubscriptionMapper {
    SubscriptionModel toModel(Subscription entity);
    Subscription toEntity(SubscriptionModel model);
    SubscriptionModel toModel(SubscriptionRequestDTO requestDTO, UUID userId);
    SubscriptionResponseDTO toResponseDTO(SubscriptionModel model);
}
