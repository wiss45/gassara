package com.sip.xsupply.parametrageArticle.famille;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "famille")
public class Famille {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_famille;

    @Column(nullable = false)
    @Size(min = 5, max = 30)
    private String nom;


    private String image;


}

