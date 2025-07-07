package com.sip.xsupply.parametrageArticle.magasin;




import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/magasin")
@CrossOrigin(origins = "*", maxAge = 3600)
public class MagasinController {
    private final MagasinService magasinService;

    @GetMapping("/")
    public List<Magasin> getAllMagasins() {
        return magasinService.getAllMagasins();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMagasinById(@PathVariable Long id) {
        Magasin magasin = magasinService.getMagasinByID(id);
        if (magasin != null) {
            return new ResponseEntity<>(magasin, HttpStatus.OK);
        }
        return new ResponseEntity<>("This Magasin doesn't exist", HttpStatus.NOT_FOUND);
    }

    @PostMapping("/add")
    public ResponseEntity<?> saveMagasin(@RequestBody Magasin magasin) {

        Magasin result = magasinService.saveMagasin(magasin);
        if (result != null) {
            return new ResponseEntity<>(result, HttpStatus.OK);
        }
        return new ResponseEntity<>("Problem with adding Magasin", HttpStatus.BAD_REQUEST);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Magasin> updateMagasin(@PathVariable Long id, @RequestBody Magasin magasin) {
        try {
            Magasin updatedMagasin = magasinService.updateMagasin(id, magasin);
            return ResponseEntity.ok(updatedMagasin);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMagasin(@PathVariable Long id) {
        Magasin magasin = magasinService.getMagasinByID(id);
        if (magasin != null) {
            magasinService.deleteMagasin(id);
            return new ResponseEntity<>(magasin, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Magasin not found", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/byNom/{nom}")
    public ResponseEntity<?>  getMagasinByNom(@PathVariable String nom ) {
        Magasin magasin = magasinService.getMagasinByNom(nom);
        if (magasin != null) {
            return new ResponseEntity<>(magasin, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Magasin not found", HttpStatus.NOT_FOUND);
        }    }

    @GetMapping("/principal")
    public ResponseEntity<?> getMagasinPrincipal() {
        Magasin magasin = magasinService.getMagasinPrincipal();
        if (magasin != null) {
            return new ResponseEntity<>(magasin, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Magasin not found", HttpStatus.NOT_FOUND);
        }    }
}
