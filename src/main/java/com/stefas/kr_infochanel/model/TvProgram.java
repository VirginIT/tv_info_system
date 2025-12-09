package com.stefas.kr_infochanel.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "tv_programs")
public class TvProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 128)
    private String title;

    @NotBlank
    @Column(nullable = false, length = 64)
    private String category;

    @NotBlank
    @Column(nullable = false, length = 64)
    private String host;

    @NotNull
    @Column(nullable = false)
    private OffsetDateTime startTime;

    @Min(5)
    @Max(600)
    @Column(nullable = false)
    private int durationMinutes;

    @Column(length = 512)
    private String description;

    @DecimalMin("0.0")
    @DecimalMax("5.0")
    @Column(nullable = false)
    private double rating = 0.0;

    @Column(nullable = false)
    private boolean liveBroadcast;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public OffsetDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(OffsetDateTime startTime) {
        this.startTime = startTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public boolean isLiveBroadcast() {
        return liveBroadcast;
    }

    public void setLiveBroadcast(boolean liveBroadcast) {
        this.liveBroadcast = liveBroadcast;
    }
}

