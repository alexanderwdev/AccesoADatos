package com.ejemplo.entidades;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Column;

@Entity
@Table(name = "libro")
public class Libro {

    @Id
    private Integer id;

    private String titulo;

    @Column(name = "anio_publicacion")
    private Integer anioPublicacion;

    // Constructor vacío
    public Libro() {
    }

    // Getters
    public Integer getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }
}