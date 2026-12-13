package org.example.ui.dialogo;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Window;
import org.example.exception.TrackerException;
import org.example.model.Empresa;
import org.example.model.EstadoOferta;
import org.example.model.Entrevista;
import org.example.model.Nota;
import org.example.model.Oferta;
import org.example.service.EmpresaService;
import org.example.service.OfertaService;
import org.example.ui.Navegador;
import org.example.ui.Servicios;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Formularios de alta, edición y detalle de ofertas.
 *
 * <p>Incluye la creación de empresas desde el propio formulario de la oferta,
 * porque una oferta siempre necesita una empresa asociada.</p>
 */
public final class OfertaDialogo {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final OfertaService ofertas;
    private final EmpresaService empresas;

    /**
     * @param ofertas servicio de ofertas
     * @param empresas servicio de empresas
     */
    public OfertaDialogo(OfertaService ofertas, EmpresaService empresas) {
        this.ofertas = Objects.requireNonNull(ofertas);
        this.empresas = Objects.requireNonNull(empresas);
    }

    /**
     * Muestra el formulario de alta.
     *
     * @param propietario ventana sobre la que se abre el diálogo
     * @return oferta guardada, o vacío si se canceló
     */
    public Optional<Oferta> alta(Window propietario) {
        return mostrar(propietario, null);
    }

    /**
     * Muestra el formulario de edición.
     *
     * @param propietario ventana sobre la que se abre el diálogo
     * @param oferta      oferta a editar
     * @return oferta guardada, o vacío si se canceló
     */
    public Optional<Oferta> edicion(Window propietario, Oferta oferta) {
        return mostrar(propietario, Objects.requireNonNull(oferta));
    }

    /**
     * Muestra la ficha completa de una oferta.
     *
     * @param propietario ventana sobre la que se abre el diálogo
     * @param oferta      oferta que se quiere consultar
     */
    public void mostrarDetalle(Window propietario, Oferta oferta) {
        Dialog<Void> ficha = new Dialog<>();
        Navegador.aplicarEstilo(ficha);
        if (propietario != null) {
            ficha.initOwner(propietario);
        }
        ficha.setTitle("Oferta #" + oferta.id());
        ficha.setHeaderText(oferta.titulo());
        ficha.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        ficha.getDialogPane().setPrefWidth(620);
        ficha.setResizable(true);

        TabPane pestanas = new TabPane();
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        pestanas.getTabs().addAll(
                new Tab("Resumen", resumen(oferta)),
                new Tab("Entrevistas", entrevistas(oferta)),
                new Tab("Notas", notas(oferta)));
        ficha.getDialogPane().setContent(pestanas);
        ficha.showAndWait();
    }

    private static GridPane resumen(Oferta oferta) {
        NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));
        String[][] campos = {
                {"Empresa", Objects.toString(oferta.nombreEmpresa(), "")},
                {"Estado", oferta.estado() == null ? "" : oferta.estado().valorBd()},
                {"Fecha", oferta.fechaPostulacion() == null ? "" : oferta.fechaPostulacion().format(FECHA)},
                {"Salario", oferta.salario() == null ? "" : moneda.format(oferta.salario())},
                {"Enlace", Objects.toString(oferta.enlace(), "")},
                {"Descripción", Objects.toString(oferta.descripcion(), "")}
        };
        GridPane rejilla = new GridPane();
        rejilla.setHgap(12);
        rejilla.setVgap(8);
        rejilla.setPadding(new Insets(12));
        for (int i = 0; i < campos.length; i++) {
            Label etiqueta = new Label(campos[i][0]);
            etiqueta.setStyle("-fx-font-weight: bold;");
            Label valor = new Label(campos[i][1]);
            valor.setWrapText(true);
            rejilla.addRow(i, etiqueta, valor);
        }
        return rejilla;
    }

    private static TableView<Entrevista> entrevistas(Oferta oferta) {
        TableColumn<Entrevista, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().fecha() == null ? "" : c.getValue().fecha().format(FECHA)));
        TableColumn<Entrevista, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().tipo() == null ? "" : c.getValue().tipo().name()));
        TableColumn<Entrevista, String> colResultado = new TableColumn<>("Resultado");
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().resultado() == null ? "" : c.getValue().resultado().valorBd()));
        TableColumn<Entrevista, String> colNotas = new TableColumn<>("Notas");
        colNotas.setCellValueFactory(c -> new SimpleStringProperty(Objects.toString(c.getValue().notas(), "")));

        TableView<Entrevista> tabla = new TableView<>();
        tabla.getColumns().addAll(colFecha, colTipo, colResultado, colNotas);
        tabla.setItems(FXCollections.observableArrayList(Servicios.entrevistas().listarPorOferta(oferta.id())));
        tabla.setPlaceholder(new Label("Sin entrevistas"));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        return tabla;
    }

    private static ListView<String> notas(Oferta oferta) {
        ListView<String> lista = new ListView<>();
        lista.setPlaceholder(new Label("Sin notas"));
        for (Nota nota : Servicios.notas().listarPorOferta(oferta.id())) {
            String fecha = nota.fecha() == null ? "" : nota.fecha().format(FECHA) + " — ";
            lista.getItems().add(fecha + nota.contenido());
        }
        return lista;
    }

    private Optional<Oferta> mostrar(Window propietario, Oferta existente) {
        Dialog<ButtonType> dialogo = new Dialog<>();
        Navegador.aplicarEstilo(dialogo);
        if (propietario != null) {
            dialogo.initOwner(propietario);
        }
        boolean alta = existente == null;
        dialogo.setTitle(alta ? "Nueva oferta" : "Editar oferta");
        dialogo.setHeaderText(alta ? "Datos de la nueva candidatura"
                : "Editando la oferta #" + existente.id());

        ButtonType guardar = new ButtonType(alta ? "Guardar" : "Guardar cambios",
                ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, cancelar);

        ComboBox<Empresa> cmbEmpresa = new ComboBox<>();
        cmbEmpresa.getItems().setAll(empresas.listarEmpresas());
        cmbEmpresa.setMaxWidth(Double.MAX_VALUE);
        Button btnEmpresa = new Button("Nueva...");
        btnEmpresa.setOnAction(e -> nuevaEmpresa(dialogo.getOwner()).ifPresent(empresa -> {
            cmbEmpresa.getItems().add(empresa);
            cmbEmpresa.setValue(empresa);
        }));
        HBox cajaEmpresa = new HBox(8, cmbEmpresa, btnEmpresa);
        HBox.setHgrow(cmbEmpresa, Priority.ALWAYS);

        TextField txtTitulo = new TextField();
        TextArea txtDescripcion = new TextArea();
        txtDescripcion.setPrefRowCount(3);
        ComboBox<EstadoOferta> cmbEstado = new ComboBox<>();
        cmbEstado.getItems().setAll(EstadoOferta.values());
        cmbEstado.setValue(EstadoOferta.PENDIENTE);
        DatePicker dpFecha = new DatePicker(LocalDate.now());
        TextField txtEnlace = new TextField();
        TextField txtSalario = new TextField();
        TextArea txtNotas = new TextArea();
        txtNotas.setPrefRowCount(2);

        for (TextField campo : new TextField[]{txtTitulo, txtEnlace, txtSalario}) {
            campo.setMaxWidth(Double.MAX_VALUE);
        }
        for (TextArea area : new TextArea[]{txtDescripcion, txtNotas}) {
            area.setMaxWidth(Double.MAX_VALUE);
            area.setWrapText(true);
        }
        cmbEstado.setMaxWidth(Double.MAX_VALUE);
        dpFecha.setMaxWidth(Double.MAX_VALUE);

        if (!alta) {
            Empresa empresa = cmbEmpresa.getItems().stream()
                    .filter(e -> Objects.equals(e.id(), existente.idEmpresa()))
                    .findFirst()
                    .orElseGet(existente::empresa);
            if (!cmbEmpresa.getItems().contains(empresa)) {
                cmbEmpresa.getItems().add(empresa);
            }
            cmbEmpresa.setValue(empresa);
            txtTitulo.setText(existente.titulo());
            txtDescripcion.setText(existente.descripcion());
            if (existente.estado() != null) {
                cmbEstado.setValue(existente.estado());
            }
            dpFecha.setValue(existente.fechaPostulacion());
            txtEnlace.setText(existente.enlace());
            txtSalario.setText(existente.salario() == null ? "" : existente.salario().toPlainString());
        }

        GridPane rejilla = new GridPane();
        rejilla.setHgap(10);
        rejilla.setVgap(8);
        rejilla.setPadding(new Insets(10));
        rejilla.getColumnConstraints().addAll(columnaEtiquetas(), columnaCampos());
        int fila = 0;
        rejilla.addRow(fila++, new Label("Empresa *"), cajaEmpresa);
        rejilla.addRow(fila++, new Label("Título *"), txtTitulo);
        rejilla.addRow(fila++, new Label("Descripción"), txtDescripcion);
        rejilla.addRow(fila++, new Label("Estado"), cmbEstado);
        rejilla.addRow(fila++, new Label("Fecha"), dpFecha);
        rejilla.addRow(fila++, new Label("Enlace"), txtEnlace);
        rejilla.addRow(fila++, new Label("Salario"), txtSalario);
        rejilla.addRow(fila, new Label("Nueva nota"), txtNotas);

        ScrollPane scroll = new ScrollPane(rejilla);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefViewportWidth(520);
        scroll.setMaxWidth(Double.MAX_VALUE);
        scroll.setMaxHeight(Double.MAX_VALUE);

        dialogo.getDialogPane().setContent(scroll);
        dialogo.getDialogPane().setPrefWidth(560);
        dialogo.getDialogPane().setMinWidth(440);
        dialogo.setResizable(true);

        Oferta[] guardada = new Oferta[1];
        Button botonGuardar = (Button) dialogo.getDialogPane().lookupButton(guardar);
        botonGuardar.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                Empresa empresa = cmbEmpresa.getValue();
                if (empresa == null) {
                    throw new TrackerException(
                            "Debes seleccionar una empresa. Pulsa 'Nueva...' para crearla.");
                }
                LocalDate fecha = dpFecha.getValue();
                BigDecimal salario = parsearSalario(txtSalario.getText());
                Oferta oferta;
                if (alta) {
                    oferta = new Oferta(empresa, txtTitulo.getText(), txtDescripcion.getText(),
                            cmbEstado.getValue(), fecha, txtEnlace.getText(), salario);
                } else {
                    existente.actualizar(empresa, txtTitulo.getText(), txtDescripcion.getText(),
                            cmbEstado.getValue(), fecha, txtEnlace.getText(), salario);
                    oferta = existente;
                }
                guardada[0] = ofertas.guardarOferta(oferta);
                String nota = txtNotas.getText();
                if (nota != null && !nota.isBlank()) {
                    Servicios.notas().guardarNota(new Nota(guardada[0], nota.trim(), LocalDate.now()));
                }
            } catch (TrackerException e) {
                mostrarError(dialogo.getOwner(), e.getMessage());
                evento.consume();
            }
        });

        dialogo.showAndWait();
        return Optional.ofNullable(guardada[0]);
    }

    private Optional<Empresa> nuevaEmpresa(Window propietario) {
        Dialog<ButtonType> dialogo = new Dialog<>();
        Navegador.aplicarEstilo(dialogo);
        if (propietario != null) {
            dialogo.initOwner(propietario);
        }
        dialogo.setTitle("Nueva empresa");
        dialogo.setHeaderText("Datos de la empresa");

        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, cancelar);

        TextField txtNombre = new TextField();
        TextField txtSector = new TextField();
        TextField txtWeb = new TextField();
        for (TextField campo : new TextField[]{txtNombre, txtSector, txtWeb}) {
            campo.setMaxWidth(Double.MAX_VALUE);
        }

        GridPane rejilla = new GridPane();
        rejilla.setHgap(10);
        rejilla.setVgap(8);
        rejilla.setPadding(new Insets(10));
        rejilla.getColumnConstraints().addAll(columnaEtiquetas(), columnaCampos());
        rejilla.addRow(0, new Label("Nombre *"), txtNombre);
        rejilla.addRow(1, new Label("Sector"), txtSector);
        rejilla.addRow(2, new Label("Web"), txtWeb);
        dialogo.getDialogPane().setContent(rejilla);
        dialogo.getDialogPane().setPrefWidth(420);
        dialogo.getDialogPane().setMinWidth(360);
        dialogo.setResizable(true);

        Empresa[] creada = new Empresa[1];
        Button botonGuardar = (Button) dialogo.getDialogPane().lookupButton(guardar);
        botonGuardar.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                creada[0] = empresas.guardarEmpresa(new Empresa(txtNombre.getText(),
                        txtSector.getText(), txtWeb.getText(), LocalDate.now()));
            } catch (TrackerException e) {
                mostrarError(dialogo.getOwner(), e.getMessage());
                evento.consume();
            }
        });

        dialogo.showAndWait();
        return Optional.ofNullable(creada[0]);
    }

    private static ColumnConstraints columnaEtiquetas() {
        ColumnConstraints columna = new ColumnConstraints();
        columna.setMinWidth(Region.USE_PREF_SIZE);
        return columna;
    }

    private static ColumnConstraints columnaCampos() {
        ColumnConstraints columna = new ColumnConstraints();
        columna.setHgrow(Priority.ALWAYS);
        columna.setFillWidth(true);
        return columna;
    }

    private static BigDecimal parsearSalario(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new TrackerException(
                    "El salario debe ser un número, por ejemplo 24000 o 24000,50.");
        }
    }

    private static String textoNotas(Oferta oferta) {
        return oferta.notas().stream()
                .map(Nota::contenido)
                .collect(Collectors.joining("\n"));
    }

    private static String textoDetalle(Oferta oferta) {
        NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));
        StringBuilder texto = new StringBuilder();
        texto.append("Empresa:     ").append(Objects.toString(oferta.nombreEmpresa(), "")).append('\n');
        texto.append("Estado:      ").append(oferta.estado() == null ? "" : oferta.estado().valorBd()).append('\n');
        texto.append("Fecha:       ").append(oferta.fechaPostulacion() == null
                ? "" : oferta.fechaPostulacion().format(FECHA)).append('\n');
        texto.append("Salario:     ").append(oferta.salario() == null
                ? "" : moneda.format(oferta.salario())).append('\n');
        texto.append("Enlace:      ").append(Objects.toString(oferta.enlace(), "")).append('\n');
        texto.append("Descripción: ").append(Objects.toString(oferta.descripcion(), "")).append('\n');
        texto.append("Notas:       ").append(textoNotas(oferta));
        return texto.toString();
    }

    private static void mostrarError(Window propietario, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR,
                mensaje == null || mensaje.isBlank() ? "No se pudo guardar el registro." : mensaje);
        Navegador.aplicarEstilo(alerta);
        if (propietario != null) {
            alerta.initOwner(propietario);
        }
        alerta.setHeaderText("Revisa los datos");
        alerta.setResizable(true);
        alerta.showAndWait();
    }
}
