package org.example.ui;

import org.example.repository.jpa.ContactoRepositorio;
import org.example.repository.jpa.EmpresaRepositorio;
import org.example.repository.jpa.EntrevistaRepositorio;
import org.example.repository.jpa.NotaRepositorio;
import org.example.repository.jpa.OfertaRepositorio;
import org.example.service.ContactoService;
import org.example.service.EmpresaService;
import org.example.service.EntrevistaService;
import org.example.service.NotaService;
import org.example.service.OfertaService;
import org.example.service.impl.ContactoServiceImpl;
import org.example.service.impl.EmpresaServiceImpl;
import org.example.service.impl.EntrevistaServiceImpl;
import org.example.service.impl.NotaServiceImpl;
import org.example.service.impl.OfertaServiceImpl;

/**
 * Punto único donde la interfaz obtiene los servicios.
 */
public final class Servicios {

    private static final EmpresaRepositorio EMPRESAS_REPO = new EmpresaRepositorio();
    private static final OfertaRepositorio OFERTAS_REPO = new OfertaRepositorio();
    private static final EntrevistaRepositorio ENTREVISTAS_REPO = new EntrevistaRepositorio();
    private static final ContactoRepositorio CONTACTOS_REPO = new ContactoRepositorio();
    private static final NotaRepositorio NOTAS_REPO = new NotaRepositorio();

    private static final OfertaService OFERTAS = new OfertaServiceImpl(OFERTAS_REPO, EMPRESAS_REPO, NOTAS_REPO);
    private static final EmpresaService EMPRESAS = new EmpresaServiceImpl(EMPRESAS_REPO);
    private static final EntrevistaService ENTREVISTAS = new EntrevistaServiceImpl(ENTREVISTAS_REPO, OFERTAS_REPO);
    private static final ContactoService CONTACTOS = new ContactoServiceImpl(CONTACTOS_REPO, EMPRESAS_REPO);
    private static final NotaService NOTAS = new NotaServiceImpl(NOTAS_REPO, OFERTAS_REPO);

    private Servicios() {
    }

    /**
     * @return servicio de ofertas usado por la interfaz
     */
    public static OfertaService ofertas() {
        return OFERTAS;
    }

    /**
     * @return servicio de empresas usado por la interfaz
     */
    public static EmpresaService empresas() {
        return EMPRESAS;
    }

    /**
     * @return servicio de entrevistas usado por la interfaz
     */
    public static EntrevistaService entrevistas() {
        return ENTREVISTAS;
    }

    /**
     * @return servicio de contactos usado por la interfaz
     */
    public static ContactoService contactos() {
        return CONTACTOS;
    }

    /**
     * @return servicio de notas usado por la interfaz
     */
    public static NotaService notas() {
        return NOTAS;
    }
}
