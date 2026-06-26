package com.gymapp.backend.mapper.impl;

import com.gymapp.backend.dto.SubscriptionRequestDTO;
import com.gymapp.backend.dto.SubscriptionResponseDTO;
import com.gymapp.backend.entity.Subscription;
import com.gymapp.backend.mapper.SubscriptionMapper;
import com.gymapp.backend.service.model.SubscriptionModel;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SubscriptionMapperImpl implements SubscriptionMapper {

    @Override
    public SubscriptionModel toModel(Subscription entity) {
        if (entity == null) return null;
        return SubscriptionModel.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .type(entity.getType())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .price(entity.getPrice())
                .status(entity.getStatus())
                .build();    }

    @Override
    public Subscription toEntity(SubscriptionModel model) {
        if (model == null) return null;
        return Subscription.builder()
                .id(model.getId())
                .type(model.getType())
                .startDate(model.getStartDate())
                .endDate(model.getEndDate())
                .price(model.getPrice())
                .status(model.getStatus())
                .build();
    }

    @Override
    public SubscriptionModel toModel(SubscriptionRequestDTO requestDTO, UUID userId) {
        if (requestDTO == null) return null;
        return SubscriptionModel.builder()
                .userId(userId)
                .type(requestDTO.getType())
                .paymentMethod(requestDTO.getPaymentMethod())
                .status(com.gymapp.backend.entity.enums.SubscriptionStatus.PENDING)
                .build();
    }

    @Override
    public SubscriptionResponseDTO toResponseDTO(SubscriptionModel model) {
        if (model == null) return null;
        return SubscriptionResponseDTO.builder()
                .type(model.getType())
                .startDate(model.getStartDate())
                .endDate(model.getEndDate())
                .status(model.getStatus())
                .build();
    }
}

