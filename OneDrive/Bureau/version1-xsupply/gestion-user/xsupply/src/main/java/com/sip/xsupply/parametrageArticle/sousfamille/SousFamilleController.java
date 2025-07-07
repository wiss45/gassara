package com.sip.xsupply.parametrageArticle.sousfamille;

import com.fasterxml.jackson.databind.ObjectMapper;


import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sousFamille")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SousFamilleController {

    private final ObjectMapper objectMapper;

    private final SousFamilleService sousFamilleService;


    @GetMapping("/")
    public List<SousFamille> getAllSousFamilles() {
        return sousFamilleService.getAllSousFamille();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSousFamilleById(@PathVariable Long id) {
        SousFamille sousFamille = sousFamilleService.getSousFamilleByID(id);
        if (sousFamille != null) {
            return new ResponseEntity<>(sousFamille, HttpStatus.OK);
        }
        return new ResponseEntity<>("This SousFamille doesn't exist", HttpStatus.NOT_FOUND);
    }

    @PostMapping(value = "/", consumes = "multipart/form-data")
    public ResponseEntity<Long> createSousFamille(
            @RequestPart("sousfamilleData") String sousfamilleData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        SousFamille sousFamille = objectMapper.readValue(sousfamilleData, SousFamille.class);


        Long idFamille = (sousFamille.getFamille() != null)
                ? sousFamille.getFamille().getId_famille()
                : null;

        if (idFamille == null) {
            throw new EntityNotFoundException("L'idFamille est obligatoire dans la requête");
        }


        SousFamille saved = sousFamilleService.saveSousFamille(sousFamille, file, idFamille);

        return ResponseEntity.ok(saved.getId_sousFamille());
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSousFamille(@PathVariable Long id) {
        SousFamille sousFamille = sousFamilleService.getSousFamilleByID(id);

        if (sousFamille != null) {
            sousFamilleService.deleteSousFamille(id);
            return new ResponseEntity<>(sousFamille, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("SousFamille not found", HttpStatus.NOT_FOUND);
        }
    }

   @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<SousFamille> updateSousFamille(
            @PathVariable Long id,
            @RequestPart("sousfamilleData") String sousfamilleData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        SousFamille dto = objectMapper.readValue(sousfamilleData, SousFamille.class);

        SousFamille updated = sousFamilleService.updateSousFamille(id, dto, file);
        return ResponseEntity.ok(updated);
    }
}
