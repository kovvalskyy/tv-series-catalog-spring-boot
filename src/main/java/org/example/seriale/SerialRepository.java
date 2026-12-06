package org.example.seriale;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.example.seriale.domain.Serial;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class SerialRepository {
    private final EntityManager entityManager;

    public SerialRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public List<Serial> findAll() {
        return entityManager.createQuery("select s from Serial s", Serial.class).getResultList();
    }

    public Optional<Serial> findById(String id) {
        return Optional.ofNullable(entityManager.find(Serial.class, id));
    }

    public boolean isEmpty() {
        return entityManager.createQuery("select count(s) from Serial s", Long.class)
                .getSingleResult() == 0;
    }

    @Transactional
    public Serial add(String title, String genre, LocalDate releaseDate, int seasons, boolean seen) {
        Serial serial = new Serial(title, genre, releaseDate, seasons, seen);
        entityManager.persist(serial);
        return serial;
    }

    @Transactional
    public Optional<Serial> update(
            String id, String title, String genre, LocalDate releaseDate, int seasons, boolean seen
    ) {
        Serial serial = entityManager.find(Serial.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (serial != null) {
            serial.update(title, genre, releaseDate, seasons, seen);
        }
        return Optional.ofNullable(serial);
    }

    @Transactional
    public boolean deleteById(String id) {
        Serial serial = entityManager.find(Serial.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (serial == null) {
            return false;
        }
        entityManager.remove(serial);
        return true;
    }
}
