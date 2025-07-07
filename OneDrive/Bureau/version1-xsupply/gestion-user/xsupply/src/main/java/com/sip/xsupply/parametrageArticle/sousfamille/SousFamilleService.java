package com.sip.xsupply.parametrageArticle.sousfamille;


import com.sip.xsupply.file.FileStorageService;

import com.sip.xsupply.parametrageArticle.famille.Famille;
import com.sip.xsupply.parametrageArticle.famille.FamilleRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SousFamilleService {

    private final FileStorageService fileStorageService;
    private final FamilleRepository familleRepository;


    private static final String LOGO_FOLDER = "SousFamilleImages";
    private static final String LOGO_URL_PATH = "/sousfamille/file/";

    private final SousFamilleRepository sousfamilleRepository;

    private String saveSousFamilleLogo(MultipartFile file) throws IOException {
        return fileStorageService.saveFile(LOGO_FOLDER, LOGO_URL_PATH, file);
    }

    public SousFamille saveSousFamille(SousFamille sousfamille, MultipartFile file, Long idFamille) throws IOException {

        Famille familleManaged = familleRepository.findById(idFamille)
                .orElseThrow(() ->
                        new EntityNotFoundException("Famille non trouvée, id = " + idFamille));

        sousfamille.setFamille(familleManaged);
        if (file != null && !file.isEmpty()) {
            String imageUrl = saveSousFamilleLogo(file);
            sousfamille.setImage(imageUrl);
        }
        return sousfamilleRepository.save(sousfamille);
    }

    public List<SousFamille> getAllSousFamille() {
        return sousfamilleRepository.findAll();
    }

    public SousFamille getSousFamilleByID(long id) {
        return sousfamilleRepository.findById(id).orElse(null);
    }



    public void deleteSousFamille(Long id) {
        if (sousfamilleRepository.existsById(id)) {
            sousfamilleRepository.deleteById(id);
        } else {
            throw new EntityNotFoundException("SousFamille not found with id: " + id);
        }
    }




    public SousFamille updateSousFamille(Long id,
                                 SousFamille updatedSousFamille,
                                 MultipartFile file) throws IOException {

        SousFamille existing = sousfamilleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Sous Famille non trouvée avec l'ID: " + id));


        if (updatedSousFamille.getNom() != null) existing.setNom(updatedSousFamille.getNom());

        if (file != null && !file.isEmpty()) {
            String imageUrl = saveSousFamilleLogo(file);
            existing.setImage(imageUrl);
        }

        return sousfamilleRepository.save(existing);
    }

}
