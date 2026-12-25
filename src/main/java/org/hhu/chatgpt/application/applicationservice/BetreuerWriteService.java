package org.hhu.chatgpt.application.applicationservice;

import org.hhu.chatgpt.domain.model.Betreuer;
import org.hhu.chatgpt.application.applicationservice.repository.BetreuerRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class BetreuerWriteService {

    private final BetreuerRepository repository;

    public BetreuerWriteService(BetreuerRepository repository) {
        this.repository = repository;
    }

    public boolean create(Betreuer b) {
        Optional<Betreuer> existing = repository.findByFachId(b.getFachId());
        if (existing.isPresent()) {
            return false;
        }
        repository.save(b);
        return true;
    }


    /** Übernimmt die Profildaten, die Themen bleiben unverändert. */
    public boolean updateProfile(Betreuer updated) {
        Optional<Betreuer> existing = repository.findByFachId(updated.getFachId());
        if (existing.isEmpty()) {
            return false;
        }
        updated.setThemenSet(existing.get().getThemenSet());
        repository.save(updated);
        return true;
    }


    public boolean deleteById(Integer fachId) {
        return repository.findByFachId(fachId)
                .map(betreuer -> { repository.delete(betreuer); return true; })
                .orElse(false);
    }


}
