package com.sip.xsupply.parametrageArticle.famille;

import com.fasterxml.jackson.databind.ObjectMapper;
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
@RequestMapping("/api/famille")
@CrossOrigin(origins = "*", maxAge = 3600)
public class FamilleController {


    private final ObjectMapper objectMapper;

    private final FamilleService familleService;

    @GetMapping("/")
    public List<Famille> getAllFamilles() {
        return familleService.getAllFamilles();
    }

    @PostMapping(value="/",consumes = "multipart/form-data")
    public ResponseEntity<Long> createFamille(
            @RequestPart("familleData") String familleData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        Famille famille = objectMapper.readValue(familleData, Famille.class);


        Famille saved = familleService.saveFamille(famille, file);

        return ResponseEntity.ok(saved.getId_famille());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFamilleById(@PathVariable Long id) {
        Famille famille = familleService.getFamilleByID(id);
        if (famille != null) {
            return new ResponseEntity<>(famille, HttpStatus.OK);
        }
        return new ResponseEntity<>("This Famille doesn't exist", HttpStatus.NOT_FOUND);
    }





    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFamille(@PathVariable Long id) {
        Famille famille = familleService.getFamilleByID(id);

        if (famille != null) {
            familleService.deleteFamille(id);
            return new ResponseEntity<>(famille, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Famille not found", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/byNom/{nom}")
    public Famille getFamilleByNom(@PathVariable String nom ) {
        Famille famille = familleService.getFamilleByNom(nom);
        return famille;
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<Famille> updateFamille(
            @PathVariable Long id,
            @RequestPart("familleData") String familleData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        Famille dto = objectMapper.readValue(familleData, Famille.class);

        Famille updated = familleService.updateFamille(id, dto, file);
        return ResponseEntity.ok(updated);
    }
}
