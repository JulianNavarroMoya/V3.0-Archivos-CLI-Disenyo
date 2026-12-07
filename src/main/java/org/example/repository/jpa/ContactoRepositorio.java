package org.example.repository.jpa;

import jakarta.persistence.EntityManager;
import org.example.model.Contacto;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a los contactos con EntityManager.
 */
public class ContactoRepositorio {

    /**
     * @return todos los contactos, ordenados por nombre
     */
    public List<Contacto> todos(EntityManager em) {
        return em.createQuery("select c from Contacto c order by c.nombre", Contacto.class).getResultList();
    }

    public Optional<Contacto> porId(EntityManager em, long id) {
        return Optional.ofNullable(em.find(Contacto.class, id));
    }

    public void guardar(EntityManager em, Contacto contacto) {
        em.persist(contacto);
    }

    public void borrar(EntityManager em, Contacto contacto) {
        em.remove(contacto);
    }
}
