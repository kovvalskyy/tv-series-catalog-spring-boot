package org.example.seriale;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
class SerialeApplicationTests {
    private static final String API = "/api/serials";
    private static final String VALID_SERIAL = """
            {"title":"Test Series","genre":"Drama","releaseDate":"2020-05-01","seasons":2,"seen":false}
            """;

    @Autowired private MockMvc mvc;
    @Autowired private EntityManager entityManager;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void createsReadsUpdatesAndDeletesSeriesAndPremiere() throws Exception {
        String path = createSeries();
        String id = path.substring(path.lastIndexOf('/') + 1);
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.releaseDate").value("2020-05-01"))
                .andExpect(jsonPath("$.seen").value(false));

        String updated = """
                {"title":"Test Series","genre":"Drama","releaseDate":"2021-06-02","seasons":3,"seen":true}
                """;
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seasons").value(3))
                .andExpect(jsonPath("$.seen").value(true));
        entityManager.flush();
        entityManager.clear();

        assertThat(jdbc.queryForObject("select release_date from serial_premieres where serial_id = ?",
                LocalDate.class, id)).isEqualTo(LocalDate.of(2021, 6, 2));
        mvc.perform(get(path)).andExpect(jsonPath("$.releaseDate").value("2021-06-02"));

        mvc.perform(delete(path)).andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get(path)).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select count(*) from serial_premieres where serial_id = ?",
                Long.class, id)).isZero();
    }

    @Test
    void rejectsInvalidCreateWithoutWritingARecord() throws Exception {
        long countBefore = countSerials();
        String invalid = """
                {"title":"","genre":"Drama","releaseDate":"9999-01-01","seasons":0,"seen":false}
                """;

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field").value(containsInAnyOrder("title", "releaseDate", "seasons")));

        assertThat(countSerials()).isEqualTo(countBefore);
    }

    @Test
    void requiresAnExplicitWatchedStatus() throws Exception {
        long countBefore = countSerials();
        String missingStatus = """
                {"title":"Test Series","genre":"Drama","releaseDate":"2020-05-01","seasons":2}
                """;

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(missingStatus))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("seen"));

        assertThat(countSerials()).isEqualTo(countBefore);
    }

    @Test
    void rejectsInvalidUpdateWithoutChangingTheSeries() throws Exception {
        String path = createSeries();
        String invalid = """
                {"title":"Edited Series","genre":"Drama","releaseDate":"2021-06-02","seasons":0,"seen":true}
                """;

        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("seasons"));

        entityManager.flush();
        entityManager.clear();
        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Series"))
                .andExpect(jsonPath("$.releaseDate").value("2020-05-01"))
                .andExpect(jsonPath("$.seasons").value(2))
                .andExpect(jsonPath("$.seen").value(false));
    }

    @Test
    void returnsNotFoundForAnUnknownSeries() throws Exception {
        String path = API + "/missing-series";
        mvc.perform(get(path)).andExpect(status().isNotFound());
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(VALID_SERIAL))
                .andExpect(status().isNotFound());
        mvc.perform(delete(path)).andExpect(status().isNotFound());
    }

    @Test
    void validatesTheWebFormAndAcceptsAValidSubmission() throws Exception {
        long countBefore = countSerials();
        mvc.perform(get("/serials/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("form"));

        mvc.perform(post("/serials/new")
                        .param("title", "Form Series").param("genre", "Drama")
                        .param("releaseDate", "9999-01-01").param("seasons", "0").param("seen", "false"))
                .andExpect(status().isOk())
                .andExpect(view().name("form"))
                .andExpect(model().attributeHasFieldErrors("form", "releaseDate", "seasons"));
        assertThat(countSerials()).isEqualTo(countBefore);

        mvc.perform(post("/serials/new")
                        .param("title", "Form Series").param("genre", "Drama")
                        .param("releaseDate", "2020-05-01").param("seasons", "2").param("seen", "false"))
                .andExpect(redirectedUrl("/serials"));

        assertThat(countSerials()).isEqualTo(countBefore + 1);
    }

    private String createSeries() throws Exception {
        String location = mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(VALID_SERIAL))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andReturn().getResponse().getHeader(HttpHeaders.LOCATION);
        return URI.create(location).getPath();
    }

    private long countSerials() {
        entityManager.flush();
        return jdbc.queryForObject("select count(*) from serials", Long.class);
    }
}
