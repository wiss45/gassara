package com.sip.xsupply.parametrageArticle.famille;


import org.springframework.data.jpa.repository.JpaRepository;

public interface FamilleRepository extends JpaRepository<Famille,Long> {

    Famille findByNom(String nom);
}
