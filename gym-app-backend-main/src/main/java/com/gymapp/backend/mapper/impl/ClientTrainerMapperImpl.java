package com.gymapp.backend.mapper.impl;

import com.gymapp.backend.dto.clientTrainer.ClientResponseDTO;
import com.gymapp.backend.dto.clientTrainer.TrainerResponseDTO;
import com.gymapp.backend.entity.ClientTrainer;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.mapper.ClientTrainerMapper;
import com.gymapp.backend.service.model.ClientTrainerModel;
import org.springframework.stereotype.Component;

@Component
public class ClientTrainerMapperImpl implements ClientTrainerMapper {
    @Override
    public ClientTrainerModel toModel(ClientTrainer entity) {
        return ClientTrainerModel.builder()
                .id(entity.getId())
                .trainerId(entity.getTrainer().getId())
                .clientId(entity.getClient().getId())
                .status(entity.getStatus())
                .build();
    }

    @Override
    public ClientTrainer toEntity(ClientTrainerModel model) {
        return ClientTrainer.builder()
                .id(model.getId())
                .build();
    }
}
