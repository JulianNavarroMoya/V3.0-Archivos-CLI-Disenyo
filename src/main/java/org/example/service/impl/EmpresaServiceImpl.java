package org.example.service.impl;

import org.example.config.JpaUtil;
import org.example.exception.TrackerException;
import org.example.model.Empresa;
import org.example.repository.jpa.EmpresaRepositorio;
import org.example.service.EmpresaService;

import java.time.LocalDate;
import java.util.List;

import static org.example.service.impl.Validaciones.obligatorio;
import static org.example.service.impl.Validaciones.opcional;
import static org.example.service.impl.Validaciones.urlValida;

public class EmpresaServiceImpl implements EmpresaService {

    private final EmpresaRepositorio repositorio;

    public EmpresaServiceImpl(EmpresaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Empresa> listarEmpresas() {
        return JpaUtil.transaccion(repositorio::todas);
    }

    @Override
    public Empresa guardarEmpresa(Empresa empresa) {
        if (empresa == null) {
            throw new TrackerException("No hay ninguna empresa que guardar.");
        }
        String nombre = obligatorio(empresa.nombre(), "El nombre de la empresa es obligatorio.");
        if (nombre.length() > 120) {
            throw new TrackerException("El nombre de la empresa no puede tener más de 120 caracteres.");
        }
        String sector = opcional(empresa.sector());
        if (sector != null && sector.length() > 100) {
            throw new TrackerException("El sector no puede tener más de 100 caracteres.");
        }
        String web = opcional(empresa.web());
        urlValida(web, "La web de la empresa debe empezar por http:// o https://.");
        LocalDate fechaRegistro = empresa.fechaRegistro() != null ? empresa.fechaRegistro() : LocalDate.now();

        return JpaUtil.transaccion(em -> {
            boolean repetida = repositorio.porNombre(em, nombre)
                    .filter(e -> !e.id().equals(empresa.id()))
                    .isPresent();
            if (repetida) {
                throw new TrackerException("Ya existe una empresa llamada '" + nombre + "'.");
            }
            if (empresa.id() == null) {
                Empresa nueva = new Empresa(nombre, sector, web, fechaRegistro);
                repositorio.guardar(em, nueva);
                return nueva;
            }
            Empresa existente = repositorio.porId(em, empresa.id())
                    .orElseThrow(() -> new TrackerException("No existe la empresa con ID " + empresa.id() + "."));
            existente.actualizar(nombre, sector, web);
            return existente;
        });
    }

    @Override
    public void borrarEmpresa(long id) {
        JpaUtil.transaccionSinResultado(em -> {
            Empresa empresa = repositorio.porId(em, id)
                    .orElseThrow(() -> new TrackerException("No existe la empresa con ID " + id + "."));
            if (repositorio.contarOfertas(em, id) > 0) {
                throw new TrackerException("No se puede borrar la empresa porque tiene ofertas asociadas.");
            }
            if (repositorio.contarContactos(em, id) > 0) {
                throw new TrackerException("No se puede borrar la empresa porque tiene contactos asociados.");
            }
            repositorio.borrar(em, empresa);
        });
    }
}
