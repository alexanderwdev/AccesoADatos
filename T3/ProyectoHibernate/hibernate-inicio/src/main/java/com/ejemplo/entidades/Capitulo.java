package com.ejemplo.entidades;

import jakarta.persistence.*;

@Entity
@Table(name = "capitulo")
public class Capitulo {
    @Id
    private Integer id;

    private Integer numero;
    private String titulo;
    private Integer paginas;

    @ManyToOne
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;

    public Capitulo() { }

    public Integer getId() { return id; }

    public Integer getNumero() { return numero; }

    public String getTitulo() { return titulo; }

    public Integer getPaginas() { return paginas; }

    public Libro getLibro() { return libro; }
}
