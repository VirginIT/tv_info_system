package com.stefas.kr_infochanel.repository;

import com.stefas.kr_infochanel.model.TvProgram;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Репозиторий для работы с телепрограммами.
 * Предоставляет методы для поиска и фильтрации телепрограмм.
 *
 * @author stefas
 */
public interface TvProgramRepository extends JpaRepository<TvProgram, Long> {

    /**
     * Выполняет поиск телепрограмм по запросу и категории с сортировкой.
     * Поиск выполняется по названию, категории, ведущему и описанию.
     *
     * @param query поисковый запрос (может быть null)
     * @param category фильтр по категории (может быть null)
     * @param sort параметры сортировки
     * @return список найденных телепрограмм
     */
    @Query("""
            SELECT p FROM TvProgram p
            WHERE (:query IS NULL OR
                   LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR
                   LOWER(p.category) LIKE LOWER(CONCAT('%', :query, '%')) OR
                   LOWER(p.host) LIKE LOWER(CONCAT('%', :query, '%')) OR
                   LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:category IS NULL OR LOWER(p.category) = LOWER(:category))
            """)
    List<TvProgram> search(String query, String category, Sort sort);

    /**
     * Находит все телепрограммы, которые начинаются после указанного времени.
     * Результаты отсортированы по времени начала по возрастанию.
     *
     * @param startTime время начала для фильтрации
     * @return список предстоящих телепрограмм
     */
    List<TvProgram> findByStartTimeAfterOrderByStartTimeAsc(OffsetDateTime startTime);
}


