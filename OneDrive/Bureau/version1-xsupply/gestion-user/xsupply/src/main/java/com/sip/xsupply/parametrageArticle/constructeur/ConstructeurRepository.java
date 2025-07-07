package com.sip.xsupply.parametrageArticle.constructeur;


import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;


public interface ConstructeurRepository extends JpaRepository<Constructeur,Long> {
    Constructeur findByNom(String nom);
}
