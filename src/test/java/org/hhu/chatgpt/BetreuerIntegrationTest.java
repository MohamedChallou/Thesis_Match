package org.hhu.chatgpt;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hhu.chatgpt.application.applicationservice.BetreuerReadService;
import org.hhu.chatgpt.application.applicationservice.BetreuerWriteService;
import org.hhu.chatgpt.application.applicationservice.KonfliktException;
import org.hhu.chatgpt.application.applicationservice.ThemaListItem;
import org.hhu.chatgpt.application.applicationservice.ThemaService;
import org.hhu.chatgpt.application.applicationservice.repository.BetreuerRepository;
import org.hhu.chatgpt.domain.model.Betreuer;
import org.hhu.chatgpt.domain.model.Thema;
import org.hhu.chatgpt.domain.model.VeranstaltungCatalog;
import org.hhu.chatgpt.helper.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@IntegrationTest
class BetreuerIntegrationTest {

    private static final int FACH_ID = 4711;

    @Autowired MockMvc mockMvc;
    @Autowired BetreuerReadService readService;
    @Autowired BetreuerWriteService writeService;
    @Autowired ThemaService themaService;
    @Autowired BetreuerRepository repository;

    @BeforeEach
    void setUp() {
        writeService.create(new Betreuer(FACH_ID, "Dr.", "Anna", "Muster", "anna@example.com", null, Set.of(), Set.of()));
    }

    private Betreuer betreuer() {
        return readService.findProfile(FACH_ID).orElseThrow();
    }

    private static RequestPostProcessor login(String rolle) {
        return oauth2Login()
                .authorities(new SimpleGrantedAuthority(rolle))
                .attributes(a -> a.putAll(Map.of("id", FACH_ID, "login", "anna")));
    }

    @Test
    @DisplayName("Die Startseite /home ist ohne Login erreichbar.")
    void home_ohneLogin() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("student/home"));
    }

    @Test
    @DisplayName("Eine lange, gültige E-Mail-Adresse wird gespeichert.")
    void langeEmail() throws Exception {
        String email = "a".repeat(60) + "@example.com";

        mockMvc.perform(post("/admin").with(login("ROLE_ADMIN")).with(csrf())
                        .param("fachId", "815")
                        .param("titel", "Dr.")
                        .param("firstName", "Max")
                        .param("lastName", "Mustermann")
                        .param("email", email))
                .andExpect(redirectedUrl("/admin"));

        assertThat(readService.findProfile(815).orElseThrow().getEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("Ein Name über 50 Zeichen wird im Formular abgelehnt statt in der Datenbank.")
    void langerName() throws Exception {
        mockMvc.perform(post("/admin").with(login("ROLE_ADMIN")).with(csrf())
                        .param("fachId", "815")
                        .param("titel", "Dr.")
                        .param("firstName", "M".repeat(51))
                        .param("lastName", "Mustermann")
                        .param("email", "max@example.com"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("betreuer", "firstName"));
    }

    @Test
    @DisplayName("Das Profil lässt sich ohne Telefonnummer speichern.")
    void profilOhneTelefon() throws Exception {
        mockMvc.perform(post("/profil").with(login("ROLE_BETREUER")).with(csrf())
                        .param("fachId", "" + FACH_ID)
                        .param("version", "" + betreuer().getVersion())
                        .param("titel", "Prof. Dr.")
                        .param("firstName", "Anna")
                        .param("lastName", "Muster")
                        .param("email", "anna@example.com")
                        .param("phone", "")
                        .param("tags", "KI"))
                .andExpect(redirectedUrl("/profil"));

        assertThat(betreuer().getTitel()).isEqualTo("Prof. Dr.");
        assertThat(betreuer().getPhone()).isNull();
    }

    @Test
    @DisplayName("Jede Veranstaltung ist auffindbar, auch wenn sie die einzige Voraussetzung eines Themas ist.")
    void filterFindetJedeVeranstaltung() throws Exception {
        for (String veranstaltung : VeranstaltungCatalog.ALL) {
            mockMvc.perform(post("/newThema").with(login("ROLE_BETREUER")).with(csrf())
                            .param("title", "Thema")
                            .param("tags", "KI")
                            .param("requirements", veranstaltung))
                    .andExpect(redirectedUrl("/profil"));

            List<ThemaListItem> treffer = themaService.getGefilterteThemen(null, null, veranstaltung);
            assertThat(treffer).as(veranstaltung).hasSize(1);
        }
    }

    @Test
    @DisplayName("Themen bleiben beim Speichern erhalten und lassen sich einzeln löschen.")
    void themenVerwalten() {
        Thema ki = new Thema("KI", "Text", Set.of("KI"), Set.of("Datenbanken"));
        Thema web = new Thema("Web", null, Set.of("Web"), Set.of("Programmierung"));
        themaService.addThema(FACH_ID, ki);
        themaService.addThema(FACH_ID, web);

        themaService.deleteThema(FACH_ID, ki.getId());

        assertThat(betreuer().getThemenSet()).singleElement()
                .usingRecursiveComparison().isEqualTo(web);
    }

    @Test
    @DisplayName("Ein veraltetes Profilformular überschreibt neuere Änderungen nicht.")
    void veraltetesFormular() throws Exception {
        Integer alteVersion = betreuer().getVersion();
        Betreuer neuer = betreuer();
        neuer.setLastName("Neu");
        writeService.updateProfile(neuer);

        mockMvc.perform(post("/profil").with(login("ROLE_BETREUER")).with(csrf())
                        .param("fachId", "" + FACH_ID)
                        .param("version", "" + alteVersion)
                        .param("titel", "Dr.")
                        .param("firstName", "Anna")
                        .param("lastName", "Alt")
                        .param("email", "anna@example.com"))
                .andExpect(redirectedUrl("/profil"))
                .andExpect(flash().attributeExists("message"));

        assertThat(betreuer().getLastName()).isEqualTo("Neu");
    }

    @Test
    @DisplayName("Speichern auf Basis eines veralteten Stands löst einen Konflikt aus.")
    void gleichzeitigeAenderung() {
        Betreuer erster = betreuer();
        Betreuer zweiter = betreuer();
        repository.save(erster);

        assertThatThrownBy(() -> repository.save(zweiter)).isInstanceOf(KonfliktException.class);
    }

    @Test
    @DisplayName("Löschen entfernt die Betreuungsperson mit ihren Themen.")
    void loeschen() {
        themaService.addThema(FACH_ID, new Thema("KI", "Text", Set.of("KI"), Set.of("Datenbanken")));

        assertThat(writeService.deleteById(FACH_ID)).isTrue();

        assertThat(readService.findProfile(FACH_ID)).isEmpty();
        assertThat(themaService.getGefilterteThemen(null, null, null)).isEmpty();
    }

    @Test
    @DisplayName("Tags und Veranstaltungen außerhalb der Kataloge werden abgelehnt.")
    void unbekannteKatalogwerte() throws Exception {
        mockMvc.perform(post("/newThema").with(login("ROLE_BETREUER")).with(csrf())
                        .param("title", "Thema")
                        .param("tags", "Unsinn")
                        .param("requirements", "Unsinn"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("thema", "tags", "requirements"));

        assertThat(betreuer().getThemenSet()).isEmpty();
    }
}
