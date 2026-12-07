package org.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Anotación con fecha asociada a una oferta. Un {@code id} nulo indica que aún no está guardada.
 */
@Entity
@Table(name = "nota")
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "oferta_id", nullable = false)
    private Oferta oferta;

    @Column(nullable = false, length = 2000)
    private String contenido;

    @Column(nullable = false)
    private LocalDate fecha;

    /** Constructor exigido por JPA. */
    protected Nota() {
    }

    public Nota(Oferta oferta, String contenido, LocalDate fecha) {
        this.oferta = oferta;
        this.contenido = contenido;
        this.fecha = fecha;
    }

    public Long id() {
        return id;
    }

    public Oferta oferta() {
        return oferta;
    }

    public String contenido() {
        return contenido;
    }

    public LocalDate fecha() {
        return fecha;
    }

    /**
     * Cambia el texto de la nota.
     */
    public void actualizar(String contenido) {
        this.contenido = contenido;
    }
}
