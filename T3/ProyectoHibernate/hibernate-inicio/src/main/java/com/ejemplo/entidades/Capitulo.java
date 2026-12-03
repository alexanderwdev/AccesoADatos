package com.ejemplo.entidades;

import jakarta.persistence.*;

/**
 * Representa un capítulo perteneciente a un libro.
 *
 * @author Alexander Wheatley
 */
@Entity
@Table(name = "capitulo")
public class Capitulo {
    @Id
    private long id;

    private Integer numero;
    private String titulo;
    private Integer paginas;

    @ManyToOne
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;

    /**
     * Constructor vacío necesario para Hibernate.
     */
    public Capitulo() {
    }

    /**
     * Crea un capítulo con todos sus datos.
     *
     * @param id identificador del capítulo
     * @param numero número del capítulo
     * @param titulo título del capítulo
     * @param paginas número de páginas
     * @param libro libro al que pertenece
     */
    public Capitulo(long id, int numero, String titulo, int paginas, Libro libro) {
        this.id = id;
        this.numero = numero;
        this.titulo = titulo;
        this.paginas = paginas;
        this.libro = libro;
    }

    /**
     * Obtiene el identificador del capítulo.
     *
     * @return identificador del capítulo
     */
    public long getId() { return id; }

    /**
     * Obtiene el número del capítulo.
     *
     * @return número del capítulo
     */
    public Integer getNumero() { return numero; }

    /**
     * Obtiene el título del capítulo.
     *
     * @return título del capítulo
     */
    public String getTitulo() { return titulo; }

    /**
     * Obtiene el número de páginas del capítulo.
     *
     * @return número de páginas
     */
    public Integer getPaginas() { return paginas; }

    /**
     * Obtiene el libro al que pertenece el capítulo.
     *
     * @return libro asociado
     */
    public Libro getLibro() { return libro; }

    /**
     * Modifica el identificador del capítulo.
     *
     * @param id nuevo identificador
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Modifica el número del capítulo.
     *
     * @param numero nuevo número
     */
    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    /**
     * Modifica el título del capítulo.
     *
     * @param titulo nuevo título
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Modifica el número de páginas del capítulo.
     *
     * @param paginas nuevo número de páginas
     */
    public void setPaginas(Integer paginas) {
        this.paginas = paginas;
    }

    /**
     * Modifica el libro al que pertenece el capítulo.
     *
     * @param libro nuevo libro asociado
     */
    public void setLibro(Libro libro) {
        this.libro = libro;
    }
}