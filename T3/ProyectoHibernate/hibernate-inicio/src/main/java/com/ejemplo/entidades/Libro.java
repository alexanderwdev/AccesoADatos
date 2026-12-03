package com.ejemplo.entidades;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "libro")
public class Libro {
    @Id
    private Integer id;

    private String titulo;

    @Column(name = "anio_publicacion")
    private Integer anioPublicacion;

    @OneToMany(mappedBy = "libro")
    private List<Capitulo> capitulos;

    public Libro() { }

    public Libro(Integer id, String titulo, Integer anioPublicacion) {
        this.id = id;
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
    }

    public Integer getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public List<Capitulo> getCapitulos() {
        return capitulos;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public void setCapitulos(List<Capitulo> capitulos) {
        this.capitulos = capitulos;
    }
}