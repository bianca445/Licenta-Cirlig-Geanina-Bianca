package com.gymapp.backend.service;

import com.gymapp.backend.dto.stats.PersonalBestDTO;
import com.gymapp.backend.dto.stats.WeeklyActivityDTO;

import java.util.List;
import java.util.UUID;

public interface StatsService {
    List<PersonalBestDTO> getPersonalBests();
    WeeklyActivityDTO getWeeklyActivity();
}
