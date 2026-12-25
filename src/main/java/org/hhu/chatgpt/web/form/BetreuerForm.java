package org.hhu.chatgpt.web.form;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hhu.chatgpt.domain.model.Betreuer;

/** Eingaben aus den Formularen zum Anlegen und Bearbeiten von Betreuenden. */
public class BetreuerForm {

    @NotNull(message = "Darf nicht leer sein!")
    private Integer fachId;

    @NotBlank(message = "Titel muss ausgewählt werden!")
    @Size(max = 50, message = "Darf maximal 50 Zeichen haben.")
    private String titel;

    @NotBlank(message = "Darf nicht leer sein!")
    @Size(max = 50, message = "Darf maximal 50 Zeichen haben.")
    private String firstName;

    @NotBlank(message = "Darf nicht leer sein!")
    @Size(max = 50, message = "Darf maximal 50 Zeichen haben.")
    private String lastName;

    @NotBlank(message = "E-Mail darf nicht leer sein")
    @Size(max = 254, message = "E-Mail ist zu lang")
    @Email(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Bitte eine gültige E-Mail-Adresse eingeben"
    )
    private String email;

    @Pattern(regexp = "^([0-9+\\-\\s]{6,12})?$",
            message = "Ungültiges Telefonnummernformat")
    private String phone;

    /** Stand, den das Formular beim Öffnen gezeigt hat. */
    private Integer version;

    @AusKatalog(AusKatalog.Katalog.TAGS)
    private Set<String> tags = new HashSet<>();

    public static BetreuerForm from(Betreuer betreuer) {
        BetreuerForm form = new BetreuerForm();
        form.fachId = betreuer.getFachId();
        form.titel = betreuer.getTitel();
        form.firstName = betreuer.getFirstName();
        form.lastName = betreuer.getLastName();
        form.email = betreuer.getEmail();
        form.phone = betreuer.getPhone();
        form.version = betreuer.getVersion();
        form.setTags(betreuer.getTags());
        return form;
    }

    /** Die ID kommt vom Aufrufer, damit sie beim Bearbeiten nicht über das Formular geändert werden kann. */
    public Betreuer toBetreuer(Integer fachId) {
        Betreuer betreuer = new Betreuer(fachId, titel, firstName, lastName, email, phone, tags, Set.of());
        betreuer.setVersion(version);
        return betreuer;
    }

    public Integer getFachId() { return fachId; }
    public String getTitel() { return titel; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Integer getVersion() { return version; }
    public Set<String> getTags() { return tags; }

    public void setFachId(Integer fachId) { this.fachId = fachId; }
    public void setTitel(String titel) { this.titel = titel; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = (phone == null || phone.isBlank()) ? null : phone; }
    public void setVersion(Integer version) { this.version = version; }
    public void setTags(Set<String> tags) { this.tags = (tags == null) ? new HashSet<>() : new HashSet<>(tags); }
}
