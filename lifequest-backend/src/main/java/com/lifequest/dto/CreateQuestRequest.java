package com.lifequest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreateQuestRequest {

    @NotBlank
    @Size(max = 200)
    String title;

    @NotNull
    @Positive
    Integer xp;

    @NotBlank
    String difficulty;

    public String getTitle() {
        return title;
    }

    public Integer getXp() {
        return xp;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setXp(Integer xp) {
        this.xp = xp;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}