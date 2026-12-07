package org.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Empresa a la que se envían candidaturas. Un {@code id} nulo indica que aún no está guardada.
 */
@Entity
@Table(name = "empresa")
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String nombre;

    @Column(length = 100)
    private String sector;

    @Column(length = 255)
    private String web;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    @OneToMany(mappedBy = "empresa")
    private List<Oferta> ofertas = new ArrayList<>();

    @OneToMany(mappedBy = "empresa")
    private List<Contacto> contactos = new ArrayList<>();

    /** Constructor exigido por JPA. */
    public Empresa(Object nombre, String text, String txtSectorText, String txtWebText, Object o) {
    }

    public Empresa(String nombre, String sector, String web, LocalDate fechaRegistro) {
        this.nombre = nombre;
        this.sector = sector;
        this.web = web;
        this.fechaRegistro = fechaRegistro;
    }

    public Long id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }

    public String sector() {
        return sector;
    }

    public String web() {
        return web;
    }

    public LocalDate fechaRegistro() {
        return fechaRegistro;
    }

    public List<Oferta> ofertas() {
        return Collections.unmodifiableList(ofertas);
    }

    public List<Contacto> contactos() {
        return Collections.unmodifiableList(contactos);
    }

    /**
     * Cambia los datos editables. La fecha de registro no cambia.
     */
    public void actualizar(String nombre, String sector, String web) {
        this.nombre = nombre;
        this.sector = sector;
        this.web = web;
    }
}
