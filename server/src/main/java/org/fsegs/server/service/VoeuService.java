package org.fsegs.server.service;

import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.VoeuRepository;
import org.fsegs.server.validation.VoeuValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VoeuService {

    @Autowired
    private VoeuRepository voeuRepository;

    @Autowired
    private VoeuValidator voeuValidator;

    public List<Voeu> getAllVoeux() {
        return voeuRepository.findAll();
    }

    public Optional<Voeu> getVoeuById(Long id) {
        return voeuRepository.findById(id);
    }

    public Voeu saveVoeu(Voeu voeu) {
        voeuValidator.validateVoeu(voeu);
        return voeuRepository.save(voeu);
    }

    public void deleteVoeu(Long id) {
        voeuRepository.deleteById(id);
    }
}