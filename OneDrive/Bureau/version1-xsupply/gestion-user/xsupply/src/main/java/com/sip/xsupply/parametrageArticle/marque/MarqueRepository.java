package com.sip.xsupply.parametrageArticle.marque;


import org.springframework.data.jpa.repository.JpaRepository;

public interface MarqueRepository extends JpaRepository<Marque,Long> {
    Marque findByNom(String nom);
}
