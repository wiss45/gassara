package com.sip.xsupply.parametrageArticle.magasin;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sip.xsupply.parametrageArticle.magasin.enums.TypeMagasin;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "magasin")

public class Magasin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_magasin;

    @Column(nullable=false)
    @Size(min=4,max=25)
    private String nom;

    @Column(nullable=false)
    @Enumerated(EnumType.STRING)
    private TypeMagasin typeMagasin;

   /* @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_magasin")
    @JsonIgnore
    List<PieceMagasin> pieceMagasins = new ArrayList<>();*/
}
