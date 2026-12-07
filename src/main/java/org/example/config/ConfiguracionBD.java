package org.example.config;

import org.example.exception.TrackerException;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.Callable;

/**
 * Datos de conexión a MySQL. Por defecto los lee de config.properties en la raíz del proyecto.
 */
public class ConfiguracionBD {

    private static final Path FICHERO = Path.of("config.properties");
    private static final ThreadLocal<Connection> CONEXION_TRANSACCION = new ThreadLocal<>();

    private final String url;
    private final String usuario;
    private final String password;

    /**
     * Lee la configuración de config.properties.
     *
     * @throws IllegalStateException si el fichero no existe o le faltan claves
     */
    public ConfiguracionBD() {
        if (!Files.isRegularFile(FICHERO)) {
            throw new IllegalStateException("No se encuentra config.properties en la raíz del proyecto. "
                    + "Copia config.example.properties y rellena tus datos.");
        }
        Properties props = new Properties();
        // UTF-8 para que las contraseñas con tildes o eñes se lean bien
        try (BufferedReader lector = Files.newBufferedReader(FICHERO, StandardCharsets.UTF_8)) {
            props.load(lector);
        } catch (IOException e) {
            throw new IllegalStateException("No se puede leer config.properties.", e);
        }
        this.url = obligatoria(props, "db.url");
        this.usuario = obligatoria(props, "db.user");
        this.password = obligatoria(props, "db.password");
    }

    /**
     * Configuración explícita, útil para las pruebas con una base de datos H2.
     *
     * @param url     URL JDBC
     * @param usuario usuario de la base de datos
     * @param password contraseña
     */
    public ConfiguracionBD(String url, String usuario, String password) {
        this.url = url;
        this.usuario = usuario;
        this.password = password;
    }
    public String url() {
        return url;
    }

    public String usuario() {
        return usuario;
    }

    public String password() {
        return password;
    }
    /**
     * Devuelve una conexión. Si el hilo actual está dentro de {@link #transaccion(Callable)},
     * devuelve la conexión de esa transacción, que no se cierra al cerrar la devuelta.
     *
     * @return conexión a la base de datos
     * @throws SQLException si no se puede conectar
     */
    public Connection abrirConexion() throws SQLException {
        Connection enCurso = CONEXION_TRANSACCION.get();
        if (enCurso != null) {
            return noCerrable(enCurso);
        }
        return DriverManager.getConnection(url, usuario, password);
    }

    /**
     * Ejecuta varias operaciones en una única transacción: si todas terminan bien se
     * confirman; si alguna lanza excepción, se deshacen todas.
     *
     * @param trabajo operaciones que usan los DAO dentro de la transacción
     * @param <T>     tipo del resultado
     * @return resultado de {@code trabajo}
     * @throws TrackerException si falla la transacción; los cambios se han deshecho
     */
    public <T> T transaccion(Callable<T> trabajo) {
        try (Connection conexion = DriverManager.getConnection(url, usuario, password)) {
            conexion.setAutoCommit(false);
            CONEXION_TRANSACCION.set(conexion);
            try {
                T resultado = trabajo.call();
                conexion.commit();
                return resultado;
            } catch (Exception e) {
                conexion.rollback();
                if (e instanceof TrackerException te) {
                    throw te;
                }
                throw new TrackerException("La operación se ha cancelado y no se ha guardado nada.", e);
            } finally {
                CONEXION_TRANSACCION.remove();
            }
        } catch (SQLException e) {
            throw new TrackerException("No se pudo completar la operación en la base de datos.", e);
        }
    }

    private static Connection noCerrable(Connection original) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, metodo, argumentos) -> {
                    if ("close".equals(metodo.getName())) {
                        return null;
                    }
                    try {
                        return metodo.invoke(original, argumentos);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    private static String obligatoria(Properties props, String clave) {
        String valor = props.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la clave '" + clave + "' en config.properties.");
        }
        return valor.trim();
    }
}