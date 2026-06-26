package com.gymapp.backend.mapper;

import com.gymapp.backend.dto.clientTrainer.ClientResponseDTO;
import com.gymapp.backend.dto.clientTrainer.TrainerResponseDTO;
import com.gymapp.backend.entity.ClientTrainer;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.service.model.ClientTrainerModel;

public interface ClientTrainerMapper {
    ClientTrainerModel toModel(ClientTrainer entity);
    ClientTrainer toEntity(ClientTrainerModel model);
}
