package com.sip.xsupply.parametrageArticle.marque;


import com.sip.xsupply.file.FileStorageService;
import com.sip.xsupply.parametrageArticle.famille.Famille;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;



@Service
@RequiredArgsConstructor
public class MarqueService {


    private final FileStorageService fileStorageService;

    private static final String LOGO_FOLDER = "MarqueImages";
    private static final String LOGO_URL_PATH = "/marque/file/";

    private final MarqueRepository marqueRepository;

    private String saveMarqueLogo(MultipartFile file) throws IOException {
        return fileStorageService.saveFile(LOGO_FOLDER, LOGO_URL_PATH, file);
    }

    public Marque saveMarque(Marque marque, MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String imageUrl = saveMarqueLogo(file);
            marque.setImage(imageUrl);
        }
        return marqueRepository.save(marque);
    }

    public List<Marque> getAllMarqques() {
        return marqueRepository.findAll();
    }

    public Marque getMarqueByID(long id) {
        return marqueRepository.findById(id).orElse(null);
    }


    public void deleteMarque(Long id) {
        if (marqueRepository.existsById(id)) {
            marqueRepository.deleteById(id);
        } else {
            throw new EntityNotFoundException("Marque not found with id: " + id);
        }
    }


    public Marque getMarqueByNom(String nom) {
        return marqueRepository.findByNom(nom);
    }

    public Marque updateMarque(Long id,
                                 Marque updatedMarque,
                                 MultipartFile file) throws IOException {

        Marque existing = marqueRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Marque non trouvée avec l'ID: " + id));


        if (updatedMarque.getNom()        != null) existing.setNom(updatedMarque.getNom());

        if (file != null && !file.isEmpty()) {
            String imageUrl = saveMarqueLogo(file);
            existing.setImage(imageUrl);
        }

        return marqueRepository.save(existing);
    }
}
