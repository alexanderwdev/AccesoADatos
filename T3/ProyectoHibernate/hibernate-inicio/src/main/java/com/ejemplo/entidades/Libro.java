package com.ejemplo.entidades;

import jakarta.persistence.*;

import java.util.List;

/**
 * Representa un libro y sus capítulos asociados en la base de datos.
 *
 * @author Alexander Wheatley
 */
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

    /**
     * Constructor vacío necesario para Hibernate.
     */
    public Libro() { }

    /**
     * Crea un libro con sus datos principales.
     *
     * @param id identificador del libro
     * @param titulo título del libro
     * @param anioPublicacion año de publicación
     */
    public Libro(Integer id, String titulo, Integer anioPublicacion) {
        this.id = id;
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
    }

    /**
     * Obtiene el identificador del libro.
     *
     * @return identificador del libro
     */
    public Integer getId() {
        return id;
    }

    /**
     * Obtiene el título del libro.
     *
     * @return título del libro
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Obtiene el año de publicación del libro.
     *
     * @return año de publicación
     */
    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    /**
     * Obtiene la lista de capítulos del libro.
     *
     * @return lista de capítulos
     */
    public List<Capitulo> getCapitulos() {
        return capitulos;
    }

    /**
     * Modifica el identificador del libro.
     *
     * @param id nuevo identificador
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Modifica el título del libro.
     *
     * @param titulo nuevo título
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Modifica el año de publicación del libro.
     *
     * @param anioPublicacion nuevo año de publicación
     */
    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    /**
     * Modifica la lista de capítulos del libro.
     *
     * @param capitulos nueva lista de capítulos
     */
    public void setCapitulos(List<Capitulo> capitulos) {
        this.capitulos = capitulos;
    }
}