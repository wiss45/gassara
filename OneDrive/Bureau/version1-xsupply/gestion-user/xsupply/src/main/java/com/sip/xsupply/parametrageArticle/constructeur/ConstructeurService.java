package com.sip.xsupply.parametrageArticle.constructeur;


import com.sip.xsupply.file.FileStorageService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;



@Service
@RequiredArgsConstructor
public class ConstructeurService {


    private final FileStorageService fileStorageService;


    private static final String LOGO_FOLDER = "ConstructeurImages";
    private static final String LOGO_URL_PATH = "/constructeur/file/";

    private final ConstructeurRepository constructeurRepository;


    private String saveConstructeurLogo(MultipartFile file) throws IOException {
        return fileStorageService.saveFile(LOGO_FOLDER, LOGO_URL_PATH, file);
    }

    public Constructeur saveConstructeur(Constructeur constructeur, MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String imageUrl = saveConstructeurLogo(file);
            constructeur.setImage(imageUrl);
        }
        return constructeurRepository.save(constructeur);
    }

    public List<Constructeur> getAllConstructeurs() {
        return constructeurRepository.findAll();
    }

    public Constructeur getConstructeurByID(long id) {
        return constructeurRepository.findById(id).orElse(null);
    }



    public void deleteConstructeur(Long id) {
        if (constructeurRepository.existsById(id)) {
            constructeurRepository.deleteById(id);
        } else {
            throw new EntityNotFoundException("Constructeur not found with id: " + id);
        }
    }



    public Constructeur updateConstructeur(Long id,
                                 Constructeur updatedConstructeur,
                                 MultipartFile file) throws IOException {

        Constructeur existing = constructeurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Constructeur non trouvée avec l'ID: " + id));


        if (updatedConstructeur.getNom()        != null) existing.setNom(updatedConstructeur.getNom());

        if (file != null && !file.isEmpty()) {
            String imageUrl = saveConstructeurLogo(file);
            existing.setImage(imageUrl);
        }

        return constructeurRepository.save(existing);
    }
}
