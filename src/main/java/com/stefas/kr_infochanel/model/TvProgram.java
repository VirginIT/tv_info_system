package com.stefas.kr_infochanel.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;

/**
 * Сущность телепрограммы.
 * Представляет программу телеканала с информацией о времени вещания,
 * ведущем, категории и других характеристиках.
 *
 * @author stefas
 */
@Entity
@Table(name = "tv_programs")
public class TvProgram {

    /**
     * Уникальный идентификатор программы.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Название программы.
     */
    @NotBlank
    @Column(nullable = false, length = 128)
    private String title;

    /**
     * Категория программы (например, "Новости", "Развлечения").
     */
    @NotBlank
    @Column(nullable = false, length = 64)
    private String category;

    /**
     * Имя ведущего программы.
     */
    @NotBlank
    @Column(nullable = false, length = 64)
    private String host;

    /**
     * Время начала программы.
     */
    @NotNull
    @Column(nullable = false)
    private OffsetDateTime startTime;

    /**
     * Длительность программы в минутах.
     * Должна быть от 5 до 600 минут.
     */
    @Min(5)
    @Max(600)
    @Column(nullable = false)
    private int durationMinutes;

    /**
     * Описание программы.
     * Опциональное поле.
     */
    @Column(length = 512)
    private String description;

    /**
     * Рейтинг программы от 0.0 до 5.0.
     * По умолчанию 0.0.
     */
    @DecimalMin("0.0")
    @DecimalMax("5.0")
    @Column(nullable = false)
    private double rating = 0.0;

    /**
     * Флаг прямой трансляции.
     * true, если программа транслируется в прямом эфире.
     */
    @Column(nullable = false)
    private boolean liveBroadcast;

    /**
     * Возвращает уникальный идентификатор программы.
     *
     * @return идентификатор программы
     */
    public Long getId() {
        return id;
    }

    /**
     * Устанавливает уникальный идентификатор программы.
     *
     * @param id идентификатор программы
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Возвращает название программы.
     *
     * @return название программы
     */
    public String getTitle() {
        return title;
    }

    /**
     * Устанавливает название программы.
     *
     * @param title название программы
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Возвращает категорию программы.
     *
     * @return категория программы
     */
    public String getCategory() {
        return category;
    }

    /**
     * Устанавливает категорию программы.
     *
     * @param category категория программы
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Возвращает имя ведущего программы.
     *
     * @return имя ведущего
     */
    public String getHost() {
        return host;
    }

    /**
     * Устанавливает имя ведущего программы.
     *
     * @param host имя ведущего
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * Возвращает время начала программы.
     *
     * @return время начала программы
     */
    public OffsetDateTime getStartTime() {
        return startTime;
    }

    /**
     * Устанавливает время начала программы.
     *
     * @param startTime время начала программы
     */
    public void setStartTime(OffsetDateTime startTime) {
        this.startTime = startTime;
    }

    /**
     * Возвращает длительность программы в минутах.
     *
     * @return длительность в минутах
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Устанавливает длительность программы в минутах.
     *
     * @param durationMinutes длительность в минутах (от 5 до 600)
     */
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    /**
     * Возвращает описание программы.
     *
     * @return описание программы
     */
    public String getDescription() {
        return description;
    }

    /**
     * Устанавливает описание программы.
     *
     * @param description описание программы
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Возвращает рейтинг программы.
     *
     * @return рейтинг от 0.0 до 5.0
     */
    public double getRating() {
        return rating;
    }

    /**
     * Устанавливает рейтинг программы.
     *
     * @param rating рейтинг от 0.0 до 5.0
     */
    public void setRating(double rating) {
        this.rating = rating;
    }

    /**
     * Проверяет, является ли программа прямой трансляцией.
     *
     * @return true, если программа транслируется в прямом эфире
     */
    public boolean isLiveBroadcast() {
        return liveBroadcast;
    }

    /**
     * Устанавливает флаг прямой трансляции.
     *
     * @param liveBroadcast true, если программа транслируется в прямом эфире
     */
    public void setLiveBroadcast(boolean liveBroadcast) {
        this.liveBroadcast = liveBroadcast;
    }
}

