package org.example.seriale.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "serial_premieres")
public class SerialPremiere {
    @Id
    @Column(name = "serial_id", length = 36)
    private String id;

    @MapsId
    @OneToOne(optional = false)
    @JoinColumn(name = "serial_id", foreignKey = @ForeignKey(name = "fk_premiere_serial"))
    private Serial serial;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    protected SerialPremiere() {
    }

    SerialPremiere(Serial serial) {
        this.serial = serial;
    }

    LocalDate getReleaseDate() {
        return releaseDate;
    }

    void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }
}
