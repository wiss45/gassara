package com.sip.xsupply.parametrageArticle.magasin;


import com.sip.xsupply.parametrageArticle.magasin.enums.TypeMagasin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MagasinRepository extends JpaRepository<Magasin,Long> {


    Magasin findByNom(String nom);

    Magasin findByTypeMagasin(TypeMagasin typeMagasin);

}
