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

/**
 * Сервис для получения статистики системы.
 * Предоставляет аналитические данные о пользователях и телепрограммах.
 *
 * @author stefas
 */
@Service
public class StatsService {

    private final UserRepository userRepository;
    private final TvProgramRepository tvProgramRepository;

    /**
     * Конструктор сервиса статистики.
     *
     * @param userRepository репозиторий для работы с пользователями
     * @param tvProgramRepository репозиторий для работы с телепрограммами
     */
    public StatsService(UserRepository userRepository, TvProgramRepository tvProgramRepository) {
        this.userRepository = userRepository;
        this.tvProgramRepository = tvProgramRepository;
    }

    /**
     * Возвращает общее количество пользователей в системе.
     *
     * @return количество пользователей
     */
    public long totalUsers() {
        return userRepository.count();
    }

    /**
     * Вычисляет среднее время ожидания до следующей программы в минутах.
     *
     * @return среднее время ожидания в минутах, или 0 если нет предстоящих программ
     */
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

    /**
     * Возвращает общее количество телепрограмм в системе.
     *
     * @return количество телепрограмм
     */
    public long totalPrograms() {
        return tvProgramRepository.count();
    }

    /**
     * Подсчитывает количество программ, которые транслируются в прямом эфире в данный момент.
     *
     * @return количество программ в прямом эфире
     */
    public long liveProgramsCount() {
        var now = OffsetDateTime.now();
        return tvProgramRepository.findAll().stream()
                .filter(p -> p.isLiveBroadcast() && 
                        !p.getStartTime().isAfter(now) && 
                        p.getStartTime().plusMinutes(p.getDurationMinutes()).isAfter(now))
                .count();
    }

    /**
     * Вычисляет средний рейтинг всех телепрограмм.
     *
     * @return средний рейтинг, или 0 если нет программ
     */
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

    /**
     * Возвращает карту количества программ по категориям.
     *
     * @return карта, где ключ - категория, значение - количество программ
     */
    public Map<String, Long> programsByCategory() {
        return tvProgramRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        TvProgram::getCategory,
                        Collectors.counting()
                ));
    }

    /**
     * Определяет самую популярную категорию программ.
     *
     * @return название самой популярной категории, или "Нет данных" если нет программ
     */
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

    /**
     * Подсчитывает количество предстоящих программ (программ, которые еще не начались).
     *
     * @return количество предстоящих программ
     */
    public long upcomingProgramsCount() {
        var now = OffsetDateTime.now();
        return tvProgramRepository.findByStartTimeAfterOrderByStartTimeAsc(now).size();
    }
}


