package com.sip.xsupply.parametrageArticle.constructeur;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.sip.xsupply.parametrageArticle.famille.Famille;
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
@RequestMapping("/api/constructeur")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ConstructeurController {

    private final ObjectMapper objectMapper;

    private final ConstructeurService constructeurService;

    @GetMapping("/")
    public List<Constructeur> getAllConstructeurs() {
        return constructeurService.getAllConstructeurs();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getConstructeurById(@PathVariable Long id) {
        Constructeur constructeur = constructeurService.getConstructeurByID(id);
        if (constructeur != null) {
            return new ResponseEntity<>(constructeur, HttpStatus.OK);
        }
        return new ResponseEntity<>("This Constructeur doesn't exist", HttpStatus.NOT_FOUND);
    }

    @PostMapping(value="/",consumes = "multipart/form-data")
    public ResponseEntity<Long> creatConstructeur(
            @RequestPart("constructeurData") String constructeurData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        Constructeur constructeur = objectMapper.readValue(constructeurData, Constructeur.class);


        Constructeur saved = constructeurService.saveConstructeur(constructeur, file);

        return ResponseEntity.ok(saved.getId_constructeur());
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<Constructeur> updateConstructeur(
            @PathVariable Long id,
            @RequestPart("constructeurData") String constructeurData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        Constructeur dto = objectMapper.readValue(constructeurData, Constructeur.class);

        Constructeur updated = constructeurService.updateConstructeur(id, dto, file);
        return ResponseEntity.ok(updated);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteConstructeur(@PathVariable Long id) {
        Constructeur constructeur = constructeurService.getConstructeurByID(id);
        if (constructeur != null) {
            constructeurService.deleteConstructeur(id);
            return new ResponseEntity<>(constructeur, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Constructeur not found", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping(path = "/image/{fileName}", produces = IMAGE_JPEG_VALUE)
    public byte[] getProfileImage(@PathVariable("fileName") String fileName) throws IOException {
        return Files.readAllBytes(Paths.get("uploads/constructeurs/" + fileName));
    }

    @GetMapping("/byNom/{nom}")
    public Constructeur getConstructeurByNom(@PathVariable String nom) {
        Constructeur constructeur = constructeurService.getConstructeurByNom(nom);
        return constructeur;
    }

//    @GetMapping("/byReference/{reference}")
//    public ResponseEntity<List<Constructeur>> getConstructeursByReference(@PathVariable String reference) {
//        List<Constructeur> constructeurs = constructeurService.getConstructeursByReference(reference);
//        if (constructeurs != null && !constructeurs.isEmpty()) {
//            return new ResponseEntity<>(constructeurs, HttpStatus.OK);
//        }
//        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//    }



}
