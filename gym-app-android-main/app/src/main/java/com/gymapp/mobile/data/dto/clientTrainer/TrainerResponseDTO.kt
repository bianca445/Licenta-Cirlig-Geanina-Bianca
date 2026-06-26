package com.gymapp.mobile.data.dto.clientTrainer

import java.util.UUID

data class TrainerResponseDTO(
    val id: UUID,
    val firstName: String,
    val lastName: String,
    val email: String
)
