package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.VoeuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VoeuService {

    @Autowired
    private VoeuRepository voeuRepository;

    @Transactional(readOnly = true)
    public List<Voeu> getVoeuxByEnseignant(Enseignant enseignant) {
        return voeuRepository.findByEnseignant(enseignant);
    }

    @Transactional(readOnly = true)
    public Optional<Voeu> getVoeuById(Long id) {
        return voeuRepository.findById(id);
    }

    @Transactional
    public Voeu saveVoeu(Voeu voeu) {
        if (voeu.getEnseignant() != null && voeu.getSeanceExamen() != null) {
            boolean teachesSubjectInSession = voeu.getSeanceExamen().getEpreuves().stream()
                    .anyMatch(epreuve -> voeu.getEnseignant().getMatieres().contains(epreuve.getMatiere()));

            if (teachesSubjectInSession) {
                throw new IllegalArgumentException("Vous ne pouvez pas surveiller une séance contenant votre propre matière.");
            }
        }
        return voeuRepository.save(voeu);
    }

    public void deleteVoeu(Long id) {
        voeuRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countByStatuses(Enseignant enseignant, List<Voeu.VoeuStatus> statuses) {
        return voeuRepository.countByEnseignantAndStatuses(enseignant, statuses);
    }

    @Transactional
    public Voeu approveVoeu(Long id) {
        Voeu voeu = voeuRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Voeu not found"));
        voeu.setStatus(Voeu.VoeuStatus.APPROVED);
        return voeuRepository.save(voeu);
    }
}