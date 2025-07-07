package com.sip.xsupply.parametrageArticle.sousfamille;


import com.sip.xsupply.file.FileStorageService;
import com.sip.xsupply.parametrageArticle.famille.Famille;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.hibernate.sql.ast.SqlTreeCreationLogger.LOGGER;
import static org.springframework.http.MediaType.*;

@Service
@RequiredArgsConstructor
public class SousFamilleService {

    private final FileStorageService fileStorageService;


    private static final String LOGO_FOLDER = "SousFamilleImages";
    private static final String LOGO_URL_PATH = "/sousfamille/file/";

    private final SousFamilleRepository sousfamilleRepository;

    private String saveSousFamilleLogo(MultipartFile file) throws IOException {
        return fileStorageService.saveFile(LOGO_FOLDER, LOGO_URL_PATH, file);
    }

    public SousFamille saveSousFamille(SousFamille sousfamille, MultipartFile file) throws IOException {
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
    public List<SousFamille> getSousFamillesByFamilleId(Long idFamille) {
        return sousfamilleRepository.findByFamilleId(idFamille);
    }


    public SousFamille getSousFamilleByNom(String nom) {
        return sousfamilleRepository.findByNom(nom);
    }



    public SousFamille updateSousFamille(Long id,
                                 SousFamille updatedSousFamille,
                                 MultipartFile file) throws IOException {

        SousFamille existing = sousfamilleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Sous Famille non trouvée avec l'ID: " + id));


        if (updatedSousFamille.getNom()        != null) existing.setNom(updatedSousFamille.getNom());

        if (file != null && !file.isEmpty()) {
            String imageUrl = saveSousFamilleLogo(file);
            existing.setImage(imageUrl);
        }

        return sousfamilleRepository.save(existing);
    }

}
