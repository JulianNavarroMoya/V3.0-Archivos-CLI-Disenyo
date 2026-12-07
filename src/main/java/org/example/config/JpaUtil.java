package org.example.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.example.exception.TrackerException;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Crea la fábrica de EntityManager de Hibernate con la conexión de config.properties
 * y ejecuta las operaciones dentro de transacciones.
 */
public final class JpaUtil {

    private static final String UNIDAD_PERSISTENCIA = "tracker";
    private static final EntityManagerFactory FABRICA = crearFabrica();

    private JpaUtil() {
    }

    private static EntityManagerFactory crearFabrica() {
        ConfiguracionBD configuracion = new ConfiguracionBD();
        Map<String, Object> propiedades = Map.of(
                "jakarta.persistence.jdbc.url", configuracion.url(),
                "jakarta.persistence.jdbc.user", configuracion.usuario(),
                "jakarta.persistence.jdbc.password", configuracion.password());
        return Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA, propiedades);
    }

    /**
     * Ejecuta el trabajo dentro de una transacción: confirma si todo va bien y la deshace si falla.
     *
     * @param trabajo operaciones sobre el EntityManager que recibe
     * @param <T>     tipo del resultado
     * @return resultado de {@code trabajo}
     * @throws TrackerException si falla la operación; los cambios se han deshecho
     */
    public static <T> T transaccion(Function<EntityManager, T> trabajo) {
        EntityManager em = FABRICA.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultado = trabajo.apply(em);
            tx.commit();
            return resultado;
        } catch (TrackerException e) {
            deshacer(tx);
            throw e;
        } catch (RuntimeException e) {
            deshacer(tx);
            // Muestra la causa real en la consola (la ventana solo muestra el mensaje genérico).
            e.printStackTrace();
            throw new TrackerException("No se ha podido guardar. No se ha cambiado nada.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Igual que {@link #transaccion(Function)} para operaciones que no devuelven nada.
     *
     * @param trabajo operaciones sobre el EntityManager que recibe
     */
    public static void transaccionSinResultado(Consumer<EntityManager> trabajo) {
        transaccion(em -> {
            trabajo.accept(em);
            return null;
        });
    }

    /**
     * Cierra la fábrica al terminar la aplicación.
     */
    public static void cerrar() {
        FABRICA.close();
    }

    private static void deshacer(EntityTransaction tx) {
        if (tx.isActive()) {
            tx.rollback();
        }
    }
}