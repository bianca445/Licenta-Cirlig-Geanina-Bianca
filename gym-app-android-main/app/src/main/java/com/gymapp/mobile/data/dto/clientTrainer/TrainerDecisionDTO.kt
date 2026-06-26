package com.gymapp.mobile.data.dto.clientTrainer

import java.util.UUID

data class TrainerDecisionDTO(
    val clientId: UUID,
    val accepted: Boolean
)
