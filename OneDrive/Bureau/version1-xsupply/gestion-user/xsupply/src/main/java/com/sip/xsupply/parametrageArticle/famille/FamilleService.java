package com.sip.xsupply.parametrageArticle.famille;

import com.sip.xsupply.file.FileStorageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;

import java.util.List;


@Service
@RequiredArgsConstructor
public class FamilleService {

    private final FileStorageService fileStorageService;


    private static final String LOGO_FOLDER = "FamilleImages";
    private static final String LOGO_URL_PATH = "/famille/file/";

    private final FamilleRepository familleRepository;

    private String saveFamilleLogo(MultipartFile file) throws IOException {
        return fileStorageService.saveFile(LOGO_FOLDER, LOGO_URL_PATH, file);
    }

    public Famille saveFamille(Famille famille, MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String imageUrl = saveFamilleLogo(file);
            famille.setImage(imageUrl);
        }
        return familleRepository.save(famille);
    }

    public List<Famille> getAllFamilles() {
        return familleRepository.findAll();
    }

    public Famille getFamilleByID(long id) {
        return familleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Famille non trouvée avec l'ID: " + id));
    }




    public void deleteFamille(Long id) {
        if (familleRepository.existsById(id)) {
            familleRepository.deleteById(id);
        } else {
            throw new EntityNotFoundException("Famille not found with id: " + id);
        }
    }

    public Famille getFamilleByNom(String nom) {
        return familleRepository.findByNom(nom);
    }


    public Famille updateFamille(Long id,
                                 Famille updatedFamille,
                                 MultipartFile file) throws IOException {

        Famille existing = familleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Famille non trouvée avec l'ID: " + id));


        if (updatedFamille.getNom()        != null) existing.setNom(updatedFamille.getNom());

        if (file != null && !file.isEmpty()) {
            String imageUrl = saveFamilleLogo(file);
            existing.setImage(imageUrl);
        }

        return familleRepository.save(existing);
    }





}
