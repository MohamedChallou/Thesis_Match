package org.hhu.chatgpt.domain.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Betreuer {
    private  Integer fachId;
    private String titel;
    private  String firstName;
    private  String lastName;
    private String email;
    private  String phone;

    /** Stand beim Laden, um gleichzeitige Änderungen zu erkennen. Null, solange nicht gespeichert. */
    private Integer version;

    private Set<String> tags = Set.of();

    private Set<Thema> themenSet = new HashSet<>();

    public Betreuer(Integer fachId,
                    String titel,
                    String firstName,
                    String lastName,
                    String email,
                    String phone,
                    Set<String> tags,
                    Set<Thema> themenSet

    ) {
        this.titel = titel;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.fachId = fachId;
        this.tags = tags != null ? Set.copyOf(tags) : Set.of();
        this.themenSet = themenSet != null ? new HashSet<>(themenSet) : new HashSet<>();

    }

    public Betreuer(){}

    public void addThema(Thema thema) {
        themenSet.add(thema);
    }

    /** Gibt true zurück, wenn das Thema vorhanden war und entfernt wurde. */
    public boolean removeThema(UUID themaId) {
        return themenSet.removeIf(t -> themaId.equals(t.getId()));
    }

    public String getTitel() { return titel; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Integer getFachId() { return fachId; }
    public Integer getVersion() { return version; }
    public Set<String> getTags() { return tags; }
    public Set<Thema> getThemenSet() {return themenSet;}

    public void setVersion(Integer version) { this.version = version; }
    public void setTags(Set<String> tags) {this.tags = (tags == null) ? Set.of() : Set.copyOf(tags);}

    public void setThemenSet(Set<Thema> themenSet) {this.themenSet = (themenSet == null) ? new HashSet<>() : new HashSet<>(themenSet);}
    public void setTitel(String titel) { this.titel = titel; }
    public void setFachId(Integer gitHubId) {this.fachId = gitHubId;}
    public void setPhone(String phone){ this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

}