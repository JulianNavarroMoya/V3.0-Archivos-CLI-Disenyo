package org.example.repository.jpa;

import jakarta.persistence.EntityManager;
import org.example.model.Nota;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a las notas con EntityManager.
 */
public class NotaRepositorio {

    /**
     * @param idOferta identificador de la oferta
     * @return notas de la oferta, de la más reciente a la más antigua
     */
    public List<Nota> porOferta(EntityManager em, long idOferta) {
        return em.createQuery(
                        "select n from Nota n where n.oferta.id = :id order by n.fecha desc, n.id desc", Nota.class)
                .setParameter("id", idOferta)
                .getResultList();
    }

    public Optional<Nota> porId(EntityManager em, long id) {
        return Optional.ofNullable(em.find(Nota.class, id));
    }

    public void guardar(EntityManager em, Nota nota) {
        em.persist(nota);
    }

    public void borrar(EntityManager em, Nota nota) {
        em.remove(nota);
    }
}
