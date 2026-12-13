package org.example.ui.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.model.Estadisticas;
import org.example.ui.Navegador;
import org.example.ui.Servicios;

/**
 * Controlador de la pantalla de estadísticas: totales, porcentaje de éxito, ofertas por estado
 * y ofertas por empresa, calculados por el servicio de ofertas.
 */
public class EstadisticasController {

    @FXML private Label lblTotal;
    @FXML private Label lblExito;
    @FXML private BarChart<String, Number> graficoEstados;
    @FXML private TableView<Estadisticas.OfertasPorEmpresa> tablaEmpresas;
    @FXML private TableColumn<Estadisticas.OfertasPorEmpresa, String> colEmpresa;
    @FXML private TableColumn<Estadisticas.OfertasPorEmpresa, String> colTotalEmpresa;

    @FXML
    public void initialize() {
        Estadisticas datos = Servicios.ofertas().estadisticas();

        lblTotal.setText(String.valueOf(datos.totalOfertas()));
        lblExito.setText(datos.porcentajeExito() + " %");

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Estadisticas.OfertasPorEstado estado : datos.porEstado()) {
            serie.getData().add(new XYChart.Data<>(estado.estado().valorBd(), estado.total()));
        }
        graficoEstados.getData().add(serie);

        colEmpresa.setCellValueFactory(f -> new SimpleStringProperty(f.getValue().empresa()));
        colTotalEmpresa.setCellValueFactory(f -> new SimpleStringProperty(String.valueOf(f.getValue().total())));
        tablaEmpresas.getItems().setAll(datos.porEmpresa());
    }

    @FXML
    private void volver() {
        Navegador.ir("listado-ofertas");
    }
}
