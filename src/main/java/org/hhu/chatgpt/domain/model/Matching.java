package org.hhu.chatgpt.domain.model;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Auswahl einer studierenden Person (bestandene Kurse und Interessen) und deren Abgleich mit Themen.
 */
public class Matching {

    private final Set<String> kurse;
    private final Set<String> interessen;

    public Matching(Collection<String> kurse, Collection<String> interessen) {
        this.kurse = normalize(kurse);
        this.interessen = normalize(interessen);
    }

    public boolean istLeer() {
        return kurse.isEmpty() && interessen.isEmpty();
    }

    /** Alle Themen mit mindestens einem Treffer, das beste Ergebnis zuerst. */
    public List<MatchingResult> berechne(Collection<Betreuer> betreuende) {
        return betreuende.stream()
                .flatMap(b -> b.getThemenSet().stream().map(t -> bewerte(t, b)))
                .flatMap(Optional::stream)
                .sorted(Comparator.comparingInt(MatchingResult::getScore).reversed())
                .toList();
    }

    private Optional<MatchingResult> bewerte(Thema thema, Betreuer betreuer) {
        // Für die Interessen zählen die Tags des Themas und die der Betreuungsperson.
        Set<String> tags = new HashSet<>(thema.getTags());
        tags.addAll(betreuer.getTags());
        Set<String> requirements = thema.getRequirements();

        int matchedRequirements = zaehleTreffer(requirements, kurse);
        int matchedTags = zaehleTreffer(tags, interessen);
        int matched = matchedRequirements + matchedTags;
        if (matched == 0) {
            return Optional.empty();
        }

        int score = (int) Math.round(matched * 100.0 / (requirements.size() + tags.size()));
        return Optional.of(new MatchingResult(
                thema, betreuer,
                matchedRequirements, requirements.size(),
                matchedTags, tags.size(),
                score));
    }

    private static int zaehleTreffer(Set<String> werte, Set<String> auswahl) {
        return (int) werte.stream()
                .map(Matching::normalizeOne)
                .filter(auswahl::contains)
                .count();
    }

    private static Set<String> normalize(Collection<String> werte) {
        if (werte == null) {
            return Set.of();
        }
        return werte.stream()
                .filter(Objects::nonNull)
                .map(Matching::normalizeOne)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
    }

    private static String normalizeOne(String s) {
        return s.trim()
                .toLowerCase()
                .replace("-", " ")
                .replaceAll("\\s+", " ");
    }
}
