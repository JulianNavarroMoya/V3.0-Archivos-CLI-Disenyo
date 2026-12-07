package org.example.tools;

import org.example.config.JpaUtil;
import org.example.exception.TrackerException;
import org.example.ui.Servicios;

import java.nio.file.Path;

/**
 * Importa el CSV de datos iniciales a la base de datos, sin pasar por la interfaz gráfica.
 *
 * <p>Solo importa si la base de datos todavía no tiene ofertas, para no duplicar datos
 * si se ejecuta dos veces. Uso: ejecutar la clase con el argumento de la ruta del CSV
 * (por defecto {@code candidaturas.csv}, en la raíz del proyecto).</p>
 */
public final class ImportarCsv {

    private ImportarCsv() {
    }

    public static void main(String[] args) {
        Path ruta = Path.of(args.length > 0 ? args[0] : "candidaturas.csv");
        try {
            if (!Servicios.ofertas().listarOfertas(null).isEmpty()) {
                System.out.println("La base de datos ya tiene ofertas. No se importa nada.");
                return;
            }
            int importadas = Servicios.ofertas().importarCsv(ruta);
            System.out.println("Importadas " + importadas + " ofertas desde " + ruta.toAbsolutePath());
        } catch (TrackerException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } finally {
            JpaUtil.cerrar();
        }
    }
}
