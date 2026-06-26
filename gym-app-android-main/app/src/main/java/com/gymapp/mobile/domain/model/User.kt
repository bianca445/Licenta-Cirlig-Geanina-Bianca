package com.gymapp.mobile.domain.model

import java.time.LocalDateTime
import java.util.UUID

data class User(
    val id: UUID,
    val firstName: String,
    val lastName: String,
    val email: String,
    val role: String,
    val createdAt: LocalDateTime?
)
