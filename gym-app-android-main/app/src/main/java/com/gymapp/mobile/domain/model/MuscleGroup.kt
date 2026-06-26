package com.gymapp.mobile.domain.model

enum class MuscleGroup(val displayName: String) {
    ABDOMINALS("Abdominals"),
    ABDUCTORS("Abductors"),
    ADDUCTORS("Adductors"),
    BICEPS("Biceps"),
    CALVES("Calves"),
    CHEST("Chest"),
    FOREARMS("Forearms"),
    GLUTES("Glutes"),
    HAMSTRINGS("Hamstrings"),
    LATS("Lats"),
    LOWER_BACK("Lower Back"),
    MIDDLE_BACK("Middle Back"),
    NECK("Neck"),
    QUADRICEPS("Quadriceps"),
    SHOULDERS("Shoulders"),
    TRAPS("Traps"),
    TRICEPS("Triceps");

    companion object {
        fun fromString(value: String): MuscleGroup? =
            entries.find { it.displayName.equals(value, ignoreCase = true) }
    }
}