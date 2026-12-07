package org.example.repository.jpa;

import jakarta.persistence.EntityManager;
import org.example.model.FiltroOferta;
import org.example.model.Oferta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Acceso a las ofertas con EntityManager. Los filtros se construyen solo con los criterios indicados,
 * para no enviar parámetros nulos a PostgreSQL.
 */
public class OfertaRepositorio {

    /**
     * @param filtro criterios combinados con AND; puede ser {@code null} o tener campos vacíos
     * @return ofertas ordenadas por fecha de postulación descendente
     */
    public List<Oferta> buscar(EntityManager em, FiltroOferta filtro) {
        FiltroOferta f = filtro != null ? filtro : new FiltroOferta(null, null, null, null, null);
        StringBuilder jpql = new StringBuilder(
                "select o from Oferta o join fetch o.empresa e where 1 = 1");
        Map<String, Object> parametros = new HashMap<>();

        if (f.idEmpresa() != null) {
            jpql.append(" and e.id = :idEmpresa");
            parametros.put("idEmpresa", f.idEmpresa());
        }
        if (f.estado() != null) {
            jpql.append(" and o.estado = :estado");
            parametros.put("estado", f.estado());
        }
        if (f.salarioMinimo() != null) {
            jpql.append(" and o.salario >= :salarioMinimo");
            parametros.put("salarioMinimo", f.salarioMinimo());
        }
        if (f.fechaDesde() != null) {
            jpql.append(" and o.fechaPostulacion >= :fechaDesde");
            parametros.put("fechaDesde", f.fechaDesde());
        }
        if (f.fechaHasta() != null) {
            jpql.append(" and o.fechaPostulacion <= :fechaHasta");
            parametros.put("fechaHasta", f.fechaHasta());
        }
        jpql.append(" order by o.fechaPostulacion desc, o.id desc");

        var consulta = em.createQuery(jpql.toString(), Oferta.class);
        parametros.forEach((nombre, valor) -> consulta.setParameter(nombre, valor));
        return consulta.getResultList();
    }

    /**
     * @param id identificador de la oferta
     * @return oferta encontrada o vacío si no existe
     */
    public Optional<Oferta> porId(EntityManager em, long id) {
        return Optional.ofNullable(em.find(Oferta.class, id));
    }

    /**
     * @return filas {@code [nombre de empresa, número de ofertas]}, de más a menos ofertas
     */
    public List<Object[]> contarPorEmpresa(EntityManager em) {
        return em.createQuery(
                "select o.empresa.nombre, count(o) from Oferta o "
                        + "group by o.empresa.nombre order by count(o) desc, o.empresa.nombre",
                Object[].class).getResultList();
    }

    /**
     * @return filas {@code [estado, número de ofertas]}
     */
    public List<Object[]> contarPorEstado(EntityManager em) {
        return em.createQuery(
                "select o.estado, count(o) from Oferta o group by o.estado",
                Object[].class).getResultList();
    }

    /**
     * @return filas {@code [año, mes, número de ofertas]}, en orden cronológico
     */
    public List<Object[]> contarPorMes(EntityManager em) {
        return em.createQuery(
                "select year(o.fechaPostulacion), month(o.fechaPostulacion), count(o) from Oferta o "
                        + "group by year(o.fechaPostulacion), month(o.fechaPostulacion) "
                        + "order by year(o.fechaPostulacion), month(o.fechaPostulacion)",
                Object[].class).getResultList();
    }

    public void guardar(EntityManager em, Oferta oferta) {
        em.persist(oferta);
    }

    /**
     * Borra la oferta junto con sus entrevistas y notas (cascada JPA).
     */
    public void borrar(EntityManager em, Oferta oferta) {
        em.remove(oferta);
    }
}
