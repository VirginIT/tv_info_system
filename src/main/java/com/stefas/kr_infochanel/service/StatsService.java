package com.stefas.kr_infochanel.service;

import com.stefas.kr_infochanel.model.TvProgram;
import com.stefas.kr_infochanel.repository.TvProgramRepository;
import com.stefas.kr_infochanel.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatsService {

    private final UserRepository userRepository;
    private final TvProgramRepository tvProgramRepository;

    public StatsService(UserRepository userRepository, TvProgramRepository tvProgramRepository) {
        this.userRepository = userRepository;
        this.tvProgramRepository = tvProgramRepository;
    }

    public long totalUsers() {
        return userRepository.count();
    }

    public double averageWaitMinutes() {
        var now = OffsetDateTime.now();
        var upcoming = tvProgramRepository.findByStartTimeAfterOrderByStartTimeAsc(now);
        if (upcoming.isEmpty()) {
            return 0;
        }
        return upcoming.stream()
                .mapToDouble(program -> Duration.between(now, program.getStartTime()).toMinutes())
                .average()
                .orElse(0);
    }

    public long totalPrograms() {
        return tvProgramRepository.count();
    }

    public long liveProgramsCount() {
        var now = OffsetDateTime.now();
        return tvProgramRepository.findAll().stream()
                .filter(p -> p.isLiveBroadcast() && 
                        !p.getStartTime().isAfter(now) && 
                        p.getStartTime().plusMinutes(p.getDurationMinutes()).isAfter(now))
                .count();
    }

    public double averageRating() {
        List<TvProgram> allPrograms = tvProgramRepository.findAll();
        if (allPrograms.isEmpty()) {
            return 0;
        }
        return allPrograms.stream()
                .mapToDouble(TvProgram::getRating)
                .average()
                .orElse(0);
    }

    public Map<String, Long> programsByCategory() {
        return tvProgramRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        TvProgram::getCategory,
                        Collectors.counting()
                ));
    }

    public String mostPopularCategory() {
        Map<String, Long> byCategory = programsByCategory();
        if (byCategory.isEmpty()) {
            return "Нет данных";
        }
        return byCategory.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Нет данных");
    }

    public long upcomingProgramsCount() {
        var now = OffsetDateTime.now();
        return tvProgramRepository.findByStartTimeAfterOrderByStartTimeAsc(now).size();
    }
}


