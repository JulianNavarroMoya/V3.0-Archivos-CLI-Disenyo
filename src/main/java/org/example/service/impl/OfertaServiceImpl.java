package org.example.service.impl;

import org.example.config.JpaUtil;
import org.example.exception.TrackerException;
import org.example.model.Empresa;
import org.example.model.EstadoOferta;
import org.example.model.FiltroOferta;
import org.example.model.Oferta;
import org.example.repository.jpa.EmpresaRepositorio;
import org.example.repository.jpa.OfertaRepositorio;
import org.example.service.OfertaService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.example.service.impl.Validaciones.obligatorio;
import static org.example.service.impl.Validaciones.opcional;
import static org.example.service.impl.Validaciones.urlValida;

public class OfertaServiceImpl implements OfertaService {

    private final OfertaRepositorio ofertas;
    private final EmpresaRepositorio empresas;

    public OfertaServiceImpl(OfertaRepositorio ofertas, EmpresaRepositorio empresas) {
        this.ofertas = ofertas;
        this.empresas = empresas;
    }

    @Override
    public List<Oferta> listarOfertas(FiltroOferta filtro) {
        return JpaUtil.transaccion(em -> ofertas.buscar(em, filtro));
    }

    @Override
    public Optional<Oferta> buscarOferta(long id) {
        return JpaUtil.transaccion(em -> ofertas.porId(em, id));
    }

    @Override
    public Oferta guardarOferta(Oferta oferta) {
        if (oferta == null) {
            throw new TrackerException("No hay ninguna oferta que guardar.");
        }
        if (oferta.idEmpresa() == null) {
            throw new TrackerException("Debes seleccionar una empresa existente.");
        }
        String titulo = obligatorio(oferta.titulo(), "El título del puesto es obligatorio.");
        String enlace = opcional(oferta.enlace());
        urlValida(enlace, "El enlace de la oferta debe empezar por http:// o https://.");
        if (oferta.salario() != null && oferta.salario().signum() < 0) {
            throw new TrackerException("El salario no puede ser negativo.");
        }
        String descripcion = opcional(oferta.descripcion());
        EstadoOferta estado = oferta.estado() != null ? oferta.estado() : EstadoOferta.PENDIENTE;
        LocalDate fecha = oferta.fechaPostulacion() != null ? oferta.fechaPostulacion() : LocalDate.now();
        BigDecimal salario = oferta.salario();
        long idEmpresa = oferta.idEmpresa();

        return JpaUtil.transaccion(em -> {
            Empresa empresa = empresas.porId(em, idEmpresa)
                    .orElseThrow(() -> new TrackerException("Debes seleccionar una empresa existente."));
            if (oferta.id() == null) {
                Oferta nueva = new Oferta(empresa, titulo, descripcion, estado, fecha, enlace, salario);
                ofertas.guardar(em, nueva);
                return nueva;
            }
            Oferta existente = ofertas.porId(em, oferta.id())
                    .orElseThrow(() -> new TrackerException("No existe la oferta con ID " + oferta.id() + "."));
            existente.actualizar(empresa, titulo, descripcion, estado, fecha, enlace, salario);
            return existente;
        });
    }

    @Override
    public void cambiarEstado(long id, EstadoOferta nuevoEstado) {
        if (nuevoEstado == null) {
            throw new TrackerException("Debes indicar un estado.");
        }
        JpaUtil.transaccionSinResultado(em -> {
            Oferta oferta = ofertas.porId(em, id)
                    .orElseThrow(() -> new TrackerException("No existe la oferta con ID " + id + "."));
            oferta.cambiarEstado(nuevoEstado);
        });
    }

    @Override
    public void borrarOferta(long id) {
        JpaUtil.transaccionSinResultado(em -> {
            Oferta oferta = ofertas.porId(em, id)
                    .orElseThrow(() -> new TrackerException("No existe la oferta con ID " + id + "."));
            ofertas.borrar(em, oferta);
        });
    }

    /**
     * Importa el CSV en una única transacción: si una fila falla al guardar, no se guarda ninguna.
     */
    @Override
    public int importarCsv(Path ruta) {
        if (ruta == null || !Files.isRegularFile(ruta)) {
            throw new TrackerException("No se encuentra el fichero " + ruta + ".");
        }
        List<String> lineas;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new TrackerException("No se puede leer el fichero CSV.", e);
        }

        List<FilaCsv> filas = new ArrayList<>();
        List<String> errores = new ArrayList<>();
        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank()) {
                continue;
            }
            try {
                filas.add(parsearFila(i + 1, linea));
            } catch (IllegalArgumentException e) {
                errores.add("Línea " + (i + 1) + ": " + e.getMessage());
            }
        }
        if (!errores.isEmpty()) {
            throw new TrackerException("El CSV contiene errores, no se ha importado nada:\n"
                    + String.join("\n", errores));
        }

        return JpaUtil.transaccion(em -> {
            for (FilaCsv fila : filas) {
                Empresa empresa = empresas.porNombre(em, fila.empresa()).orElseGet(() -> {
                    Empresa nueva = new Empresa(fila.empresa(), null, null, LocalDate.now());
                    empresas.guardar(em, nueva);
                    return nueva;
                });
                ofertas.guardar(em, new Oferta(empresa, fila.titulo(), null, fila.estado(),
                        fila.fechaPostulacion(), fila.enlace(), fila.salario()));
            }
            return filas.size();
        });
    }

    /**
     * Fila del CSV ya validada.
     */
    private record FilaCsv(int linea, String empresa, String titulo, EstadoOferta estado,
                           LocalDate fechaPostulacion, BigDecimal salario, String enlace, String notas) {
    }

    /**
     * Formato esperado: empresa;titulo;estado;fechaPostulacion;salario;enlace;notas
     */
    private FilaCsv parsearFila(int numero, String linea) {
        String[] c = linea.split(";", -1);
        if (c.length != 7) {
            throw new IllegalArgumentException("se esperaban 7 columnas y hay " + c.length);
        }
        String empresa = c[0].trim();
        String titulo = c[1].trim();
        if (empresa.isEmpty() || titulo.isEmpty()) {
            throw new IllegalArgumentException("empresa y título son obligatorios");
        }
        EstadoOferta estado = Arrays.stream(EstadoOferta.values())
                .filter(e -> e.valorBd().equals(c[2].trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("estado no válido: '" + c[2].trim() + "'"));
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(c[3].trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("fecha no válida (use aaaa-mm-dd): '" + c[3].trim() + "'");
        }
        BigDecimal salario = null;
        String textoSalario = c[4].trim();
        if (!textoSalario.isEmpty()) {
            try {
                salario = new BigDecimal(textoSalario);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("salario no numérico: '" + textoSalario + "'");
            }
            if (salario.signum() < 0) {
                throw new IllegalArgumentException("el salario no puede ser negativo");
            }
        }
        return new FilaCsv(numero, empresa, titulo, estado, fecha, salario,
                opcional(c[5]), opcional(c[6]));
    }
}
