package org.example.service.impl;

import org.example.config.JpaUtil;
import org.example.exception.TrackerException;
import org.example.model.Entrevista;
import org.example.model.Oferta;
import org.example.model.ResultadoEntrevista;
import org.example.repository.jpa.EntrevistaRepositorio;
import org.example.repository.jpa.OfertaRepositorio;
import org.example.service.EntrevistaService;

import java.util.List;

import static org.example.service.impl.Validaciones.opcional;

public class EntrevistaServiceImpl implements EntrevistaService {

    private final EntrevistaRepositorio entrevistas;
    private final OfertaRepositorio ofertas;

    public EntrevistaServiceImpl(EntrevistaRepositorio entrevistas, OfertaRepositorio ofertas) {
        this.entrevistas = entrevistas;
        this.ofertas = ofertas;
    }

    @Override
    public List<Entrevista> listarPorOferta(long idOferta) {
        return JpaUtil.transaccion(em -> entrevistas.porOferta(em, idOferta));
    }

    @Override
    public Entrevista guardarEntrevista(Entrevista entrevista) {
        if (entrevista == null) {
            throw new TrackerException("No hay ninguna entrevista que guardar.");
        }
        if (entrevista.idOferta() == null) {
            throw new TrackerException("La entrevista debe pertenecer a una oferta existente.");
        }
        if (entrevista.fecha() == null) {
            throw new TrackerException("La fecha de la entrevista es obligatoria.");
        }
        if (entrevista.tipo() == null) {
            throw new TrackerException("El tipo de entrevista es obligatorio.");
        }
        ResultadoEntrevista resultado = entrevista.resultado() != null
                ? entrevista.resultado() : ResultadoEntrevista.PENDIENTE;
        String notas = opcional(entrevista.notas());
        long idOferta = entrevista.idOferta();

        return JpaUtil.transaccion(em -> {
            Oferta oferta = ofertas.porId(em, idOferta)
                    .orElseThrow(() -> new TrackerException("La entrevista debe pertenecer a una oferta existente."));
            if (entrevista.id() == null) {
                Entrevista nueva = new Entrevista(oferta, entrevista.fecha(), entrevista.tipo(), notas, resultado);
                entrevistas.guardar(em, nueva);
                return nueva;
            }
            Entrevista existente = entrevistas.porId(em, entrevista.id())
                    .orElseThrow(() -> new TrackerException("No existe la entrevista con ID " + entrevista.id() + "."));
            existente.actualizar(entrevista.fecha(), entrevista.tipo(), notas, resultado);
            return existente;
        });
    }

    @Override
    public void borrarEntrevista(long id) {
        JpaUtil.transaccionSinResultado(em -> {
            Entrevista entrevista = entrevistas.porId(em, id)
                    .orElseThrow(() -> new TrackerException("No existe la entrevista con ID " + id + "."));
            entrevistas.borrar(em, entrevista);
        });
    }
}
