package org.example.service;

import org.example.model.Contacto;

import java.util.List;

/**
 * Operaciones de negocio sobre contactos profesionales.
 */
public interface ContactoService {

    /**
     * @return todos los contactos, ordenados por nombre
     */
    List<Contacto> listarContactos();

    /**
     * Inserta el contacto si no tiene id, o lo actualiza si ya lo tiene.
     *
     * @param contacto contacto a guardar; debe indicar una empresa existente
     * @return contacto guardado con su id definitivo
     * @throws org.example.exception.TrackerException si los datos no son válidos
     */
    Contacto guardarContacto(Contacto contacto);

    /**
     * @param id identificador del contacto
     */
    void borrarContacto(long id);
}
