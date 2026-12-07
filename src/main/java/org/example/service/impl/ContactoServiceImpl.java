package org.example.service.impl;

import org.example.config.JpaUtil;
import org.example.exception.TrackerException;
import org.example.model.Contacto;
import org.example.model.Empresa;
import org.example.repository.jpa.ContactoRepositorio;
import org.example.repository.jpa.EmpresaRepositorio;
import org.example.service.ContactoService;

import java.util.List;

import static org.example.service.impl.Validaciones.obligatorio;
import static org.example.service.impl.Validaciones.opcional;

public class ContactoServiceImpl implements ContactoService {

    private final ContactoRepositorio contactos;
    private final EmpresaRepositorio empresas;

    public ContactoServiceImpl(ContactoRepositorio contactos, EmpresaRepositorio empresas) {
        this.contactos = contactos;
        this.empresas = empresas;
    }

    @Override
    public List<Contacto> listarContactos() {
        return JpaUtil.transaccion(contactos::todos);
    }

    @Override
    public Contacto guardarContacto(Contacto contacto) {
        if (contacto == null) {
            throw new TrackerException("No hay ningún contacto que guardar.");
        }
        if (contacto.empresa() == null || contacto.empresa().id() == null) {
            throw new TrackerException("Debes seleccionar la empresa del contacto.");
        }
        String nombre = obligatorio(contacto.nombre(), "El nombre del contacto es obligatorio.");
        String email = opcional(contacto.email());
        String telefono = opcional(contacto.telefono());
        String puesto = opcional(contacto.puesto());
        String notas = opcional(contacto.notas());
        long idEmpresa = contacto.empresa().id();

        return JpaUtil.transaccion(em -> {
            Empresa empresa = empresas.porId(em, idEmpresa)
                    .orElseThrow(() -> new TrackerException("La empresa seleccionada no existe."));
            if (contacto.id() == null) {
                Contacto nuevo = new Contacto(empresa, nombre, email, telefono, puesto,
                        contacto.fechaContacto(), notas);
                contactos.guardar(em, nuevo);
                return nuevo;
            }
            Contacto existente = contactos.porId(em, contacto.id())
                    .orElseThrow(() -> new TrackerException("No existe el contacto con ID " + contacto.id() + "."));
            existente.actualizar(empresa, nombre, email, telefono, puesto, contacto.fechaContacto(), notas);
            return existente;
        });
    }

    @Override
    public void borrarContacto(long id) {
        JpaUtil.transaccionSinResultado(em -> {
            Contacto contacto = contactos.porId(em, id)
                    .orElseThrow(() -> new TrackerException("No existe el contacto con ID " + id + "."));
            contactos.borrar(em, contacto);
        });
    }
}
