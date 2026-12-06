package org.example.seriale.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "serials")
public class Serial {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "title", columnDefinition = "varchar(2147483647)")
    private String title;

    @Column(name = "genre", columnDefinition = "varchar(2147483647)")
    private String genre;

    @OneToOne(mappedBy = "serial", cascade = CascadeType.ALL, orphanRemoval = true)
    private SerialPremiere premiere;

    @Column(name = "seasons", nullable = false)
    private int seasons;

    @Column(name = "seen", nullable = false)
    private boolean seen;

    protected Serial() {
    }

    public Serial(String title, String genre, LocalDate releaseDate, int seasons, boolean seen) {
        this.premiere = new SerialPremiere(this);
        update(title, genre, releaseDate, seasons, seen);
    }

    public void update(String title, String genre, LocalDate releaseDate, int seasons, boolean seen) {
        this.title = title;
        this.genre = genre;
        premiere.setReleaseDate(releaseDate);
        this.seasons = seasons;
        this.seen = seen;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public LocalDate getReleaseDate() {
        return premiere.getReleaseDate();
    }

    public int getSeasons() {
        return seasons;
    }

    public boolean isSeen() {
        return seen;
    }
}
