package com.sip.xsupply.parametrageArticle.marque;

import com.fasterxml.jackson.databind.ObjectMapper;


import com.sip.xsupply.parametrageArticle.famille.Famille;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;



@RestController
@RequiredArgsConstructor
@RequestMapping("/api/marque")
@CrossOrigin(origins = "*", maxAge = 3600)
public class MarqueController {


    private final ObjectMapper objectMapper;

    private final MarqueService marqueService;

    @GetMapping("/")
    public List<Marque> getAllMarques() {
        return marqueService.getAllMarqques();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMarqueById(@PathVariable Long id) {
        Marque marque = marqueService.getMarqueByID(id);
        if (marque != null) {
            return new ResponseEntity<>(marque, HttpStatus.OK);
        }
        return new ResponseEntity<>("This Marque doesn't exist", HttpStatus.NOT_FOUND);
    }


    @PostMapping(value="/",consumes = "multipart/form-data")
    public ResponseEntity<Long> createMarque(
            @RequestPart("marqueData") String marqueData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        Marque marque = objectMapper.readValue(marqueData, Marque.class);


        Marque saved = marqueService.saveMarque(marque, file);

        return ResponseEntity.ok(saved.getId_marque());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMarque(@PathVariable Long id) {
        Marque marque = marqueService.getMarqueByID(id);
        if (marque != null) {
            marqueService.deleteMarque(id);
            return new ResponseEntity<>(marque, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Marque not found", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/byNom/{nom}")
    public Marque getMarqueByNom(@PathVariable String nom) {
        Marque marque = marqueService.getMarqueByNom(nom);
        return marque;
    }


    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<Marque> updateMarque(
            @PathVariable Long id,
            @RequestPart("marqueData") String marqueData,
            @RequestPart(name = "file", required = false) MultipartFile file) throws IOException {


        Marque dto = objectMapper.readValue(marqueData, Marque.class);

        Marque updated = marqueService.updateMarque(id, dto, file);
        return ResponseEntity.ok(updated);
    }


}

