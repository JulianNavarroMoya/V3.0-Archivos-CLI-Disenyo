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
 * Contacto profesional vinculado a la empresa en la que trabaja. Un {@code id} nulo indica que aún no está guardado.
 */
@Entity
@Table(name = "contacto")
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 150)
    private String email;

    @Column(length = 30)
    private String telefono;

    @Column(length = 120)
    private String puesto;

    @Column(name = "fecha_contacto")
    private LocalDate fechaContacto;

    @Column(length = 1000)
    private String notas;

    /** Constructor exigido por JPA. */
    protected Contacto() {
    }

    public Contacto(Empresa empresa, String nombre, String email, String telefono, String puesto,
                    LocalDate fechaContacto, String notas) {
        this.empresa = empresa;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.puesto = puesto;
        this.fechaContacto = fechaContacto;
        this.notas = notas;
    }

    public Long id() {
        return id;
    }

    public Empresa empresa() {
        return empresa;
    }

    public String nombre() {
        return nombre;
    }

    public String email() {
        return email;
    }

    public String telefono() {
        return telefono;
    }

    public String puesto() {
        return puesto;
    }

    public LocalDate fechaContacto() {
        return fechaContacto;
    }

    public String notas() {
        return notas;
    }

    /**
     * Cambia los datos editables del contacto.
     */
    public void actualizar(Empresa empresa, String nombre, String email, String telefono, String puesto,
                           LocalDate fechaContacto, String notas) {
        this.empresa = empresa;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.puesto = puesto;
        this.fechaContacto = fechaContacto;
        this.notas = notas;
    }
}
