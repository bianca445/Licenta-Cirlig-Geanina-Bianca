package com.gymapp.backend.controller;

import com.gymapp.backend.dto.stats.PersonalBestDTO;
import com.gymapp.backend.dto.stats.WeeklyActivityDTO;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;
    private final UserRepository userRepository;

    @GetMapping("/personal-bests")
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<List<PersonalBestDTO>> getPersonalBests(){
        return ResponseEntity.ok(statsService.getPersonalBests());
    }

    @GetMapping("/weekly-activity")
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<WeeklyActivityDTO> getWeeklyActivity() {
        return ResponseEntity.ok(statsService.getWeeklyActivity());
    }
}
