package org.example.seriale;

public class SerialNotFoundException extends RuntimeException {

    public SerialNotFoundException(String id) {
        super("Nie znaleziono serialu o ID: " + id);
    }
}
