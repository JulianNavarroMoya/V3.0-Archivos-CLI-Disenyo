package org.example.ui.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;
import org.example.exception.TrackerException;
import org.example.model.Contacto;
import org.example.model.Empresa;
import org.example.service.ContactoService;
import org.example.ui.Navegador;
import org.example.ui.Servicios;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

/**
 * Controlador de la pantalla de contactos: listado, alta, edición y borrado.
 */
public class ContactosController {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TableView<Contacto> tabla;
    @FXML private TableColumn<Contacto, String> colNombre;
    @FXML private TableColumn<Contacto, String> colEmpresa;
    @FXML private TableColumn<Contacto, String> colPuesto;
    @FXML private TableColumn<Contacto, String> colEmail;
    @FXML private TableColumn<Contacto, String> colTelefono;
    @FXML private TableColumn<Contacto, String> colFecha;

    private final ContactoService servicio = Servicios.contactos();
    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(texto(c.getValue().nombre())));
        colEmpresa.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().empresa() == null ? "" : texto(c.getValue().empresa().nombre())));
        colPuesto.setCellValueFactory(c -> new SimpleStringProperty(texto(c.getValue().puesto())));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(texto(c.getValue().email())));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(texto(c.getValue().telefono())));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().fechaContacto() == null
                ? "" : c.getValue().fechaContacto().format(FECHA)));

        tabla.setItems(contactos);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        recargar();
    }

    @FXML
    private void nuevo() {
        abrirFormulario(null).ifPresent(c -> recargar());
    }

    @FXML
    private void editar() {
        Contacto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selecciona un contacto para editarlo.");
            return;
        }
        abrirFormulario(seleccionado).ifPresent(c -> recargar());
    }

    @FXML
    private void borrar() {
        Contacto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selecciona un contacto para borrarlo.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Borrar el contacto '" + seleccionado.nombre() + "'?");
        Navegador.aplicarEstilo(confirmacion);
        confirmacion.setResizable(true);
        confirmacion.initOwner(ventana());
        confirmacion.showAndWait().filter(ButtonType.OK::equals).ifPresent(boton -> {
            try {
                servicio.borrarContacto(seleccionado.id());
                recargar();
            } catch (TrackerException e) {
                mostrarAlerta(Alert.AlertType.ERROR, e.getMessage());
            }
        });
    }

    @FXML
    private void volver() {
        Navegador.ir("listado-ofertas");
    }

    private void recargar() {
        contactos.setAll(servicio.listarContactos());
    }

    /**
     * Muestra el formulario de un contacto nuevo o existente.
     *
     * @return contacto guardado, o vacío si se canceló
     */
    private Optional<Contacto> abrirFormulario(Contacto existente) {
        Dialog<ButtonType> dialogo = new Dialog<>();
        Navegador.aplicarEstilo(dialogo);
        if (ventana() != null) {
            dialogo.initOwner(ventana());
        }
        dialogo.setTitle(existente == null ? "Nuevo contacto" : "Editar contacto");
        dialogo.setHeaderText(existente == null ? "Datos del contacto" : "Editando a " + existente.nombre());

        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, ButtonType.CANCEL);

        ComboBox<Empresa> cmbEmpresa = new ComboBox<>(
                FXCollections.observableArrayList(Servicios.empresas().listarEmpresas()));
        cmbEmpresa.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Empresa empresa) {
                return empresa == null ? "" : empresa.nombre();
            }

            @Override
            public Empresa fromString(String texto) {
                return null;
            }
        });
        cmbEmpresa.setMaxWidth(Double.MAX_VALUE);
        TextField txtNombre = new TextField();
        TextField txtEmail = new TextField();
        TextField txtTelefono = new TextField();
        TextField txtPuesto = new TextField();
        DatePicker dpFecha = new DatePicker(LocalDate.now());
        TextArea txtNotas = new TextArea();
        txtNotas.setPrefRowCount(3);
        txtNotas.setWrapText(true);

        if (existente != null) {
            cmbEmpresa.getItems().stream()
                    .filter(e -> existente.empresa() != null && Objects.equals(e.id(), existente.empresa().id()))
                    .findFirst()
                    .ifPresent(cmbEmpresa::setValue);
            txtNombre.setText(existente.nombre());
            txtEmail.setText(texto(existente.email()));
            txtTelefono.setText(texto(existente.telefono()));
            txtPuesto.setText(texto(existente.puesto()));
            dpFecha.setValue(existente.fechaContacto());
            txtNotas.setText(texto(existente.notas()));
        }

        GridPane rejilla = new GridPane();
        rejilla.setHgap(10);
        rejilla.setVgap(8);
        rejilla.setPadding(new Insets(10));
        rejilla.addRow(0, new Label("Empresa *"), cmbEmpresa);
        rejilla.addRow(1, new Label("Nombre *"), txtNombre);
        rejilla.addRow(2, new Label("Email"), txtEmail);
        rejilla.addRow(3, new Label("Teléfono"), txtTelefono);
        rejilla.addRow(4, new Label("Puesto"), txtPuesto);
        rejilla.addRow(5, new Label("Fecha de contacto"), dpFecha);
        rejilla.addRow(6, new Label("Notas"), txtNotas);
        dialogo.getDialogPane().setContent(rejilla);

        Contacto[] guardado = new Contacto[1];
        Button botonGuardar = (Button) dialogo.getDialogPane().lookupButton(guardar);
        botonGuardar.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                Empresa empresa = cmbEmpresa.getValue();
                if (existente == null) {
                    guardado[0] = servicio.guardarContacto(new Contacto(empresa, txtNombre.getText(),
                            txtEmail.getText(), txtTelefono.getText(), txtPuesto.getText(),
                            dpFecha.getValue(), txtNotas.getText()));
                } else {
                    existente.actualizar(empresa, txtNombre.getText(), txtEmail.getText(),
                            txtTelefono.getText(), txtPuesto.getText(), dpFecha.getValue(), txtNotas.getText());
                    guardado[0] = servicio.guardarContacto(existente);
                }
            } catch (TrackerException e) {
                mostrarAlerta(Alert.AlertType.ERROR, e.getMessage());
                evento.consume();
            }
        });

        dialogo.showAndWait();
        return Optional.ofNullable(guardado[0]);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private Window ventana() {
        return tabla.getScene() == null ? null : tabla.getScene().getWindow();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        Navegador.aplicarEstilo(alerta);
        alerta.setResizable(true);
        alerta.initOwner(ventana());
        alerta.showAndWait();
    }
}
