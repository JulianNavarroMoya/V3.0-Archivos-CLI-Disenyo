package org.example.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.Map;

/**
 * Crea la fábrica de EntityManager de Hibernate con la conexión de config.properties.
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
     * @return nuevo EntityManager; quien lo pide debe cerrarlo
     */
    public static EntityManager crearEntityManager() {
        return FABRICA.createEntityManager();
    }

    /**
     * Cierra la fábrica al terminar la aplicación.
     */
    public static void cerrar() {
        FABRICA.close();
    }
}