package org.hhu.chatgpt.application.applicationservice;

import java.util.List;

import org.hhu.chatgpt.application.applicationservice.repository.BetreuerRepository;
import org.hhu.chatgpt.domain.model.Matching;
import org.hhu.chatgpt.domain.model.MatchingResult;
import org.springframework.stereotype.Service;

@Service
public class MatchingService {

    private final BetreuerRepository betreuerRepository;

    public MatchingService(BetreuerRepository betreuerRepository) {
        this.betreuerRepository = betreuerRepository;
    }

    public List<MatchingResult> getMatchingResults(
            List<String> selectedKurse,
            List<String> selectedInteressen) {

        Matching matching = new Matching(selectedKurse, selectedInteressen);
        if (matching.istLeer()) {
            return List.of();
        }
        return matching.berechne(betreuerRepository.findAll());
    }
}
