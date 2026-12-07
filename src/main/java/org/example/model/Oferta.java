package org.example.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Candidatura a una oferta de empleo. Un {@code id} nulo indica que aún no está guardada.
 */
@Entity
@Table(name = "oferta")
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 2000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoOferta estado;

    @Column(name = "fecha_postulacion", nullable = false)
    private LocalDate fechaPostulacion;

    @Column(length = 500)
    private String enlace;

    @Column(precision = 10, scale = 2)
    private BigDecimal salario;

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.REMOVE)
    private List<Entrevista> entrevistas = new ArrayList<>();

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.REMOVE)
    @OrderBy("fecha DESC")
    private List<Nota> notas = new ArrayList<>();

    /** Constructor exigido por JPA. */
    public Oferta(Long aLong, Long id, Object descripcion, String text, String txtDescripcionText, EstadoOferta value, LocalDate dpFechaValue, String txtEnlaceText, BigDecimal bigDecimal, String txtNotasText) {
    }

    public Oferta(Empresa empresa, String titulo, String descripcion, EstadoOferta estado,
                  LocalDate fechaPostulacion, String enlace, BigDecimal salario) {
        this.empresa = empresa;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaPostulacion = fechaPostulacion;
        this.enlace = enlace;
        this.salario = salario;
    }

    public Long id() {
        return id;
    }

    public Empresa empresa() {
        return empresa;
    }

    public Long idEmpresa() {
        return empresa == null ? null : empresa.id();
    }

    public String nombreEmpresa() {
        return empresa == null ? null : empresa.nombre();
    }

    public String titulo() {
        return titulo;
    }

    public String descripcion() {
        return descripcion;
    }

    public EstadoOferta estado() {
        return estado;
    }

    public LocalDate fechaPostulacion() {
        return fechaPostulacion;
    }

    public String enlace() {
        return enlace;
    }

    public BigDecimal salario() {
        return salario;
    }

    public List<Entrevista> entrevistas() {
        return Collections.unmodifiableList(entrevistas);
    }

    public List<Nota> notas() {
        return Collections.unmodifiableList(notas);
    }

    /**
     * Cambia todos los datos editables de la oferta.
     */
    public void actualizar(Empresa empresa, String titulo, String descripcion, EstadoOferta estado,
                           LocalDate fechaPostulacion, String enlace, BigDecimal salario) {
        this.empresa = empresa;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaPostulacion = fechaPostulacion;
        this.enlace = enlace;
        this.salario = salario;
    }

    /**
     * Cambia solo el estado de la oferta.
     */
    public void cambiarEstado(EstadoOferta nuevoEstado) {
        this.estado = nuevoEstado;
    }
}
