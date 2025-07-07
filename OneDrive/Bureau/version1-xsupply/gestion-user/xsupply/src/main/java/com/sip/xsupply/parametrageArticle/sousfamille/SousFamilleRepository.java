package com.sip.xsupply.parametrageArticle.sousfamille;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SousFamilleRepository extends JpaRepository<SousFamille,Long> {

    @Query("SELECT sf FROM SousFamille sf WHERE sf.famille.id_famille = :idFamille")
    List<SousFamille> findByFamilleId(@Param("idFamille") Long idFamille);

    SousFamille findByNom(String nom);
}
