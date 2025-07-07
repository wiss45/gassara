package com.sip.xsupply.parametrageArticle.constructeur;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "constructeur")
public class Constructeur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_constructeur;

    @Column(nullable = false)
    @Size(min = 3, max = 30)
    private String nom;


    private String image;

//    @ManyToOne
//    @JoinColumn(name = "id_ref")
//    private Reference reference;

}
