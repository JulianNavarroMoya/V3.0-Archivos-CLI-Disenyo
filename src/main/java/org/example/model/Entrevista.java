package org.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Entrevista asociada a una oferta. Un {@code id} nulo indica que aún no está guardada.
 */
@Entity
@Table(name = "entrevista")
public class Entrevista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "oferta_id", nullable = false)
    private Oferta oferta;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoEntrevista tipo;

    @Column(length = 1000)
    private String notas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResultadoEntrevista resultado;

    /** Constructor exigido por JPA. */
    protected Entrevista() {
    }

    public Entrevista(Oferta oferta, LocalDate fecha, TipoEntrevista tipo, String notas,
                      ResultadoEntrevista resultado) {
        this.oferta = oferta;
        this.fecha = fecha;
        this.tipo = tipo;
        this.notas = notas;
        this.resultado = resultado;
    }

    public Long id() {
        return id;
    }

    public Oferta oferta() {
        return oferta;
    }

    public Long idOferta() {
        return oferta == null ? null : oferta.id();
    }

    public LocalDate fecha() {
        return fecha;
    }

    public TipoEntrevista tipo() {
        return tipo;
    }

    public String notas() {
        return notas;
    }

    public ResultadoEntrevista resultado() {
        return resultado;
    }

    /**
     * Cambia los datos editables de la entrevista.
     */
    public void actualizar(LocalDate fecha, TipoEntrevista tipo, String notas, ResultadoEntrevista resultado) {
        this.fecha = fecha;
        this.tipo = tipo;
        this.notas = notas;
        this.resultado = resultado;
    }
}
