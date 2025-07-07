package com.sip.xsupply.parametrageArticle.magasin;


import com.sip.xsupply.parametrageArticle.magasin.enums.TypeMagasin;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MagasinService {


    private final MagasinRepository magasinRepository;

    public List<Magasin> getAllMagasins() {
        return magasinRepository.findAll();
    }

    public Magasin getMagasinByID(long id) {
        return magasinRepository.findById(id).orElse(null);
    }

    public Magasin saveMagasin(Magasin magasin) {
        return magasinRepository.save(magasin);
    }

    public Magasin updateMagasin(Long id, Magasin magasin) {
        Magasin existingMagasin = magasinRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Magasin non trouvé avec l'ID : " + id));

        if (magasin.getNom() != null) {
            existingMagasin.setNom(magasin.getNom());
        }

        if (magasin.getTypeMagasin() != null) {
            existingMagasin.setTypeMagasin(magasin.getTypeMagasin());
        }

        return magasinRepository.save(existingMagasin);
    }


    public void deleteMagasin(Long id) {
        if (magasinRepository.existsById(id)) {
            magasinRepository.deleteById(id);
        } else {
            throw new EntityNotFoundException("Magasin not found with id: " + id);
        }
    }

    public Magasin getMagasinByNom(String nom) {
        return magasinRepository.findByNom(nom);
    }

   public Magasin getMagasinPrincipal(){
        return magasinRepository.findByTypeMagasin(TypeMagasin.PRINCIPAL);
    }
}
