package org.example.seriale;

import jakarta.validation.Valid;
import org.example.seriale.domain.Serial;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/serials")
public class SerialController {

    private final SerialRepository repository;

    public SerialController(SerialRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Serial> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Serial getById(@PathVariable("id") String id) {
        return repository.findById(id)
                .orElseThrow(() -> new SerialNotFoundException(id));
    }

    @PostMapping
    public ResponseEntity<Serial> create(@Valid @RequestBody SerialInput request) {
        Serial created = repository.add(
                request.getTitle(),
                request.getGenre(),
                request.getReleaseDate(),
                request.getSeasons(),
                request.getSeen()
        );

        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public Serial update(
            @PathVariable("id") String id,
            @Valid @RequestBody SerialInput request
    ) {
        return repository.update(
                id,
                request.getTitle(),
                request.getGenre(),
                request.getReleaseDate(),
                request.getSeasons(),
                request.getSeen()
        ).orElseThrow(() -> new SerialNotFoundException(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        if (!repository.deleteById(id)) {
            throw new SerialNotFoundException(id);
        }

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(SerialNotFoundException.class)
    public ProblemDetail handleSerialNotFound(SerialNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleInvalidInput(MethodArgumentNotValidException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Sprawdź dane serialu."
        );
        problem.setProperty("errors", exception.getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(), "message", error.getDefaultMessage()))
                .toList());
        return problem;
    }
}
