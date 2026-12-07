package org.example.service;

import org.example.model.Nota;

import java.util.List;

/**
 * Operaciones de negocio sobre las notas de una oferta.
 */
public interface NotaService {

    /**
     * @param idOferta identificador de la oferta
     * @return notas de la oferta, de la más reciente a la más antigua
     */
    List<Nota> listarPorOferta(long idOferta);

    /**
     * Inserta la nota si no tiene id, o la actualiza si ya lo tiene.
     *
     * @param nota nota a guardar; debe indicar una oferta existente
     * @return nota guardada con su id definitivo
     * @throws org.example.exception.TrackerException si los datos no son válidos
     */
    Nota guardarNota(Nota nota);

    /**
     * @param id identificador de la nota
     */
    void borrarNota(long id);
}
