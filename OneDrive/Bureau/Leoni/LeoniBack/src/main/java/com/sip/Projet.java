package com.sip;

import jakarta.persistence.*;

@Entity
public class Projet {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	private String name;

	public Projet(String name) {
		super();
		this.name = name;
	}

}
