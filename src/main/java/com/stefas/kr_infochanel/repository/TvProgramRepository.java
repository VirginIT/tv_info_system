package com.stefas.kr_infochanel.repository;

import com.stefas.kr_infochanel.model.TvProgram;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.List;

public interface TvProgramRepository extends JpaRepository<TvProgram, Long> {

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

    List<TvProgram> findByStartTimeAfterOrderByStartTimeAsc(OffsetDateTime startTime);
}


