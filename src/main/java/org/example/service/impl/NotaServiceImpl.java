package org.example.service.impl;

import org.example.config.JpaUtil;
import org.example.exception.TrackerException;
import org.example.model.Nota;
import org.example.model.Oferta;
import org.example.repository.jpa.NotaRepositorio;
import org.example.repository.jpa.OfertaRepositorio;
import org.example.service.NotaService;

import java.time.LocalDate;
import java.util.List;

public class NotaServiceImpl implements NotaService {

    private static final int LONGITUD_MAXIMA = 2000;

    private final NotaRepositorio notas;
    private final OfertaRepositorio ofertas;

    public NotaServiceImpl(NotaRepositorio notas, OfertaRepositorio ofertas) {
        this.notas = notas;
        this.ofertas = ofertas;
    }

    @Override
    public List<Nota> listarPorOferta(long idOferta) {
        return JpaUtil.transaccion(em -> notas.porOferta(em, idOferta));
    }

    @Override
    public Nota guardarNota(Nota nota) {
        if (nota == null) {
            throw new TrackerException("No hay ninguna nota que guardar.");
        }
        if (nota.oferta() == null || nota.oferta().id() == null) {
            throw new TrackerException("La nota debe pertenecer a una oferta existente.");
        }
        String contenido = obligatorio(nota.contenido());
        long idOferta = nota.oferta().id();
        LocalDate fecha = nota.fecha() != null ? nota.fecha() : LocalDate.now();

        return JpaUtil.transaccion(em -> {
            Oferta oferta = ofertas.porId(em, idOferta)
                    .orElseThrow(() -> new TrackerException("La nota debe pertenecer a una oferta existente."));
            if (nota.id() == null) {
                Nota nueva = new Nota(oferta, contenido, fecha);
                notas.guardar(em, nueva);
                return nueva;
            }
            Nota existente = notas.porId(em, nota.id())
                    .orElseThrow(() -> new TrackerException("No existe la nota con ID " + nota.id() + "."));
            existente.actualizar(contenido);
            return existente;
        });
    }

    @Override
    public void borrarNota(long id) {
        JpaUtil.transaccionSinResultado(em -> {
            Nota nota = notas.porId(em, id)
                    .orElseThrow(() -> new TrackerException("No existe la nota con ID " + id + "."));
            notas.borrar(em, nota);
        });
    }

    private static String obligatorio(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new TrackerException("El contenido de la nota es obligatorio.");
        }
        if (texto.length() > LONGITUD_MAXIMA) {
            throw new TrackerException("La nota no puede tener más de " + LONGITUD_MAXIMA + " caracteres.");
        }
        return texto.trim();
    }
}
