package org.example.repository.jpa;

import jakarta.persistence.EntityManager;
import org.example.model.Empresa;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a las empresas con EntityManager. Las operaciones se ejecutan dentro de la transacción que las llama.
 */
public class EmpresaRepositorio {

    /**
     * @return todas las empresas, ordenadas por nombre
     */
    public List<Empresa> todas(EntityManager em) {
        return em.createQuery("select e from Empresa e order by e.nombre", Empresa.class).getResultList();
    }

    /**
     * @param id identificador de la empresa
     * @return empresa encontrada o vacío si no existe
     */
    public Optional<Empresa> porId(EntityManager em, long id) {
        return Optional.ofNullable(em.find(Empresa.class, id));
    }

    /**
     * @param nombre nombre de la empresa, sin distinguir mayúsculas
     * @return empresa encontrada o vacío si no existe
     */
    public Optional<Empresa> porNombre(EntityManager em, String nombre) {
        return em.createQuery("select e from Empresa e where lower(e.nombre) = lower(:nombre)", Empresa.class)
                .setParameter("nombre", nombre)
                .getResultList()
                .stream()
                .findFirst();
    }

    /**
     * @param empresaId identificador de la empresa
     * @return número de ofertas asociadas
     */
    public long contarOfertas(EntityManager em, long empresaId) {
        return em.createQuery("select count(o) from Oferta o where o.empresa.id = :id", Long.class)
                .setParameter("id", empresaId)
                .getSingleResult();
    }

    /**
     * @param empresaId identificador de la empresa
     * @return número de contactos asociados
     */
    public long contarContactos(EntityManager em, long empresaId) {
        return em.createQuery("select count(c) from Contacto c where c.empresa.id = :id", Long.class)
                .setParameter("id", empresaId)
                .getSingleResult();
    }

    public void guardar(EntityManager em, Empresa empresa) {
        em.persist(empresa);
    }

    public void borrar(EntityManager em, Empresa empresa) {
        em.remove(empresa);
    }
}
