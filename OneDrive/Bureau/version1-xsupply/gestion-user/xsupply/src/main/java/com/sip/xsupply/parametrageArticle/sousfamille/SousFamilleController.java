package com.sip.xsupply.parametrageArticle.sousfamille;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.sip.xsupply.parametrageArticle.famille.Famille;
import com.sip.xsupply.parametrageArticle.famille.FamilleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.springframework.http.MediaType.IMAGE_JPEG_VALUE;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sousFamille")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SousFamilleController {

    private final ObjectMapper objectMapper;

    private final SousFamilleService sousFamilleService;
    private final FamilleService familleService;

    @GetMapping("")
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

    @GetMapping("/byFamille/{id}")
    public ResponseEntity<?> getSousFamilleByFamilleId(@PathVariable Long id) {
        Famille famille = familleService.getFamilleByID(id);
        if (famille!=null) {
            List<SousFamille> sousFamilleList = sousFamilleService.getSousFamillesByFamilleId(id);
            if (sousFamilleList != null) {
                return new ResponseEntity<>(sousFamilleList, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>("This sous famille doesn't exist", HttpStatus.NOT_FOUND);
    }

    @GetMapping("/byNom/{nom}")
    public ResponseEntity<?> getSousFamilleByNom(@PathVariable String nom ) {
        SousFamille sousFamille = sousFamilleService.getSousFamilleByNom(nom);
        if (sousFamille!=null) {
            return new ResponseEntity<>(sousFamille, HttpStatus.OK);
        }
        return new ResponseEntity<>("This sous famille doesn't exist", HttpStatus.NOT_FOUND);
    }

    @GetMapping(path = "/image/{fileName}", produces = IMAGE_JPEG_VALUE)
    public byte[] getProfileImage( @PathVariable("fileName") String fileName) throws IOException {
        return Files.readAllBytes(Paths.get("uploads/sousFamilles/" + fileName));
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<SousFamille> updateSousFamille(
            @PathVariable Long id,
            @RequestPart("sousfamilleData") String sousfamilleData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        SousFamille dto = objectMapper.readValue(sousfamilleData, SousFamille.class);

        SousFamille updated = familleService.updateSousFamille(id, dto, file);
        return ResponseEntity.ok(updated);
    }
}
