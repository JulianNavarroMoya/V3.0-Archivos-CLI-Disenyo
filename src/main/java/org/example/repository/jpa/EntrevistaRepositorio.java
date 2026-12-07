package org.example.repository.jpa;

import jakarta.persistence.EntityManager;
import org.example.model.Entrevista;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a las entrevistas con EntityManager.
 */
public class EntrevistaRepositorio {

    /**
     * @param idOferta identificador de la oferta
     * @return entrevistas de la oferta, ordenadas por fecha
     */
    public List<Entrevista> porOferta(EntityManager em, long idOferta) {
        return em.createQuery(
                        "select e from Entrevista e where e.oferta.id = :id order by e.fecha", Entrevista.class)
                .setParameter("id", idOferta)
                .getResultList();
    }

    public Optional<Entrevista> porId(EntityManager em, long id) {
        return Optional.ofNullable(em.find(Entrevista.class, id));
    }

    public void guardar(EntityManager em, Entrevista entrevista) {
        em.persist(entrevista);
    }

    public void borrar(EntityManager em, Entrevista entrevista) {
        em.remove(entrevista);
    }
}
