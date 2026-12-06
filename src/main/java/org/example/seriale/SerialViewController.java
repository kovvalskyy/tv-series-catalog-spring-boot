package org.example.seriale;

import jakarta.validation.Valid;
import org.example.seriale.domain.Serial;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/serials")
public class SerialViewController {
    private final SerialRepository repository;

    public SerialViewController(SerialRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("serials", repository.findAll());
        return "list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new SerialInput());
        return "form";
    }

    @PostMapping({"", "/new"})
    public String add(@Valid @ModelAttribute("form") SerialInput form,
                      BindingResult errors) {
        if (errors.hasErrors()) {
            return "form";
        }

        repository.add(form.getTitle(), form.getGenre(), form.getReleaseDate(),
                form.getSeasons(), form.getSeen());
        return "redirect:/serials";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        Serial serial = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        SerialInput form = new SerialInput();
        form.setTitle(serial.getTitle());
        form.setGenre(serial.getGenre());
        form.setReleaseDate(serial.getReleaseDate());
        form.setSeasons(serial.getSeasons());
        form.setSeen(serial.isSeen());
        model.addAttribute("form", form);
        return "form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable("id") String id,
                       @Valid @ModelAttribute("form") SerialInput form,
                       BindingResult errors) {
        if (errors.hasErrors()) {
            return "form";
        }

        repository.update(id, form.getTitle(), form.getGenre(), form.getReleaseDate(),
                form.getSeasons(), form.getSeen())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return "redirect:/serials";
    }

    @GetMapping("/{id}/delete")
    public String deleteForm(@PathVariable("id") String id, Model model) {
        Serial serial = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("serial", serial);
        return "delete";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        repository.deleteById(id);
        return "redirect:/serials";
    }
}
