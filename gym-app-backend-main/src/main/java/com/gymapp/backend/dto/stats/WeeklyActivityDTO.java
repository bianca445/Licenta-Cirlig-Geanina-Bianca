package com.gymapp.backend.dto.stats;

import lombok.*;

import java.util.Map;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyActivityDTO {
    private Map<String, Long> currentWeek;
    private Map<String, Long> previousWeek;
}
