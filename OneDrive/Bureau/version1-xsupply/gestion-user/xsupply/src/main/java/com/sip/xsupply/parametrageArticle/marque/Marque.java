package com.sip.xsupply.parametrageArticle.marque;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "marque")
public class Marque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_marque;

    @Column(nullable = false)
    @Size( max = 30)
    private String nom;


    private String image;

    /*@Column(columnDefinition = "TEXT")
    private String infos;*/

}
