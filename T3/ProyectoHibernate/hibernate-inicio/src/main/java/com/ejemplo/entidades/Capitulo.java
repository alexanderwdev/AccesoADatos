package com.ejemplo.entidades;

import jakarta.persistence.*;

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

    public Capitulo() {
    }

    public Capitulo(long id, int numero, String titulo, int paginas, Libro libro) {
        this.id = id;
        this.numero = numero;
        this.titulo = titulo;
        this.paginas = paginas;
        this.libro = libro;
    }

    public long getId() { return id; }

    public Integer getNumero() { return numero; }

    public String getTitulo() { return titulo; }

    public Integer getPaginas() { return paginas; }

    public Libro getLibro() { return libro; }

    public void setId(long id) {
        this.id = id;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setPaginas(Integer paginas) {
        this.paginas = paginas;
    }

    public void setLibro(Libro libro) {
        this.libro = libro;
    }
}
