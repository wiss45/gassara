package com.sip.xsupply.parametrageArticle.sousfamille;

import com.sip.xsupply.parametrageArticle.famille.Famille;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sous_famille")
public class SousFamille {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_sousFamille;

    @Column(nullable = false)
    @Size(min = 3, max = 30)
    private String nom;


    private String image;

    @NotNull(message = "La famille est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_famille", nullable = false)
    private Famille famille;

}
