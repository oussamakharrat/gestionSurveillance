package org.fsegs.server.service;

import org.fsegs.server.entity.CalendrierExamen;
import org.fsegs.server.repository.CalendrierExamenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CalendrierExamenService {

    @Autowired
    private CalendrierExamenRepository calendrierExamenRepository;

    public List<CalendrierExamen> getAllCalendriers() {
        return calendrierExamenRepository.findAll();
    }

    public Optional<CalendrierExamen> getCalendrierById(Long id) {
        return calendrierExamenRepository.findById(id);
    }

    public CalendrierExamen saveCalendrier(CalendrierExamen calendrierExamen) {
        return calendrierExamenRepository.save(calendrierExamen);
    }

    public void deleteCalendrier(Long id) {
        calendrierExamenRepository.deleteById(id);
    }
}