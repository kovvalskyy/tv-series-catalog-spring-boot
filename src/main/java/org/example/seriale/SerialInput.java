package org.example.seriale;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class SerialInput {
    @NotBlank(message = "Podaj tytuł.")
    @Pattern(regexp = "[\\p{L}\\p{N} .,:!?&'’()/-]*",
            message = "Tytuł może zawierać litery, cyfry i podstawowe znaki interpunkcyjne.")
    private String title;

    @NotBlank(message = "Podaj gatunek.")
    private String genre;

    @NotNull(message = "Podaj datę premiery.")
    @PastOrPresent(message = "Data premiery nie może być w przyszłości.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate releaseDate;

    @NotNull(message = "Podaj liczbę sezonów.")
    @Min(value = 1, message = "Podaj co najmniej 1 sezon.")
    private Integer seasons;

    @NotNull(message = "Wybierz Tak albo Nie.")
    private Boolean seen;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public Integer getSeasons() {
        return seasons;
    }

    public void setSeasons(Integer seasons) {
        this.seasons = seasons;
    }

    public Boolean getSeen() {
        return seen;
    }

    public void setSeen(Boolean seen) {
        this.seen = seen;
    }
}
