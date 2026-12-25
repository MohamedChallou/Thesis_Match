package org.hhu.chatgpt.web.form;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.hhu.chatgpt.domain.model.Thema;

/** Eingaben aus dem Formular zum Anlegen eines Themas. */
public class ThemaForm {

    @NotBlank(message = "Titel darf nicht leer sein.")
    @Size(max = 50, message = "Titel darf maximal 50 Zeichen haben.")
    private String title;

    @Size(max = 300, message = "Beschreibung darf maximal 300 Zeichen haben.")
    private String description;

    @NotEmpty(message = "Bitte mindestens einen Tag auswählen.")
    @AusKatalog(AusKatalog.Katalog.TAGS)
    private Set<String> tags = new HashSet<>();

    @NotEmpty(message = "Bitte mindestens eine Veranstaltung auswählen.")
    @AusKatalog(AusKatalog.Katalog.VERANSTALTUNGEN)
    private Set<String> requirements = new HashSet<>();

    public Thema toThema() {
        return new Thema(title, description, tags, requirements);
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Set<String> getTags() { return tags; }
    public Set<String> getRequirements() { return requirements; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setTags(Set<String> tags) { this.tags = (tags == null) ? new HashSet<>() : new HashSet<>(tags); }
    public void setRequirements(Set<String> requirements) {
        this.requirements = (requirements == null) ? new HashSet<>() : new HashSet<>(requirements);
    }
}
