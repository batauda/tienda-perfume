package com.perfumeria.controller;

import com.perfumeria.exception.DescuentoInvalidoException;
import com.perfumeria.exception.PersistenciaException;
import com.perfumeria.model.Perfume;
import com.perfumeria.repository.PerfumeRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtFiltro;
    @FXML private TableView<Perfume> tablaPerfumes;
    @FXML private TableColumn<Perfume, Integer> colId;
    @FXML private TableColumn<Perfume, String> colNombre;
    @FXML private TableColumn<Perfume, String> colMarca;
    @FXML private TableColumn<Perfume, String> colGama;
    @FXML private TableColumn<Perfume, Integer> colMililitros;
    @FXML private TableColumn<Perfume, Double> colPrecioBase;
    @FXML private TableColumn<Perfume, Double> colPrecioFinal;
    @FXML private TableColumn<Perfume, Integer> colStock;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblDetalle;
    @FXML private Label lblEstado;

    private PerfumeRepository repositorio;
    private FilteredList<Perfume> filtrados;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colNombre.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNombre()));
        colMarca.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getMarca()));
        colGama.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getGama()));
        colMililitros.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getMililitros()));
        colPrecioBase.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPrecioBase()));
        colPrecioFinal.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().calcularPrecioFinal()));
        colStock.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStock()));
        formatearDinero(colPrecioBase);
        formatearDinero(colPrecioFinal);

        tablaPerfumes.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> mostrarDetalle(seleccionado));
        mostrarDetalle(null);
    }

    /** El controlador solo recibe y usa el Repository. */
    public void setRepositorio(PerfumeRepository repositorio) {
        this.repositorio = repositorio;
        filtrados = new FilteredList<>(repositorio.getPerfumes(), p -> true);
        SortedList<Perfume> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaPerfumes.comparatorProperty());
        tablaPerfumes.setItems(ordenados);

        // Filtro dinámico: se actualiza con cada cambio de texto, sin botón de confirmación.
        txtFiltro.textProperty().addListener((obs, anterior, texto) ->
                filtrados.setPredicate(p -> coincide(p, texto)));
        actualizarEstado();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Perfume seleccionado = tablaPerfumes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Seleccione un perfume de la tabla para editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Perfume seleccionado = tablaPerfumes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Seleccione un perfume de la tabla para eliminarlo.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar \"" + seleccionado.getNombre() + "\"?", ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText("Confirmar eliminación");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repositorio.eliminar(seleccionado);
                actualizarEstado();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, e.getMessage());
            }
        }
    }

    private void abrirFormulario(Perfume perfume) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/formulario.fxml"));
            Parent raiz = loader.load();
            FormularioController controlador = loader.getController();
            controlador.configurar(repositorio, perfume);

            Stage ventana = new Stage();
            ventana.setTitle(perfume == null ? "Nuevo perfume" : "Editar perfume");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaPerfumes.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            tablaPerfumes.refresh();
            actualizarEstado();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private boolean coincide(Perfume p, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return p.getNombre().toLowerCase().contains(buscado)
                || p.getMarca().toLowerCase().contains(buscado)
                || p.getGama().toLowerCase().contains(buscado);
    }

    private void mostrarDetalle(Perfume p) {
        if (p == null) {
            lblDetalle.setText("Seleccione un perfume para ver su detalle.");
            return;
        }
        try {
            double conDescuento = p.calcularPrecioConDescuento(p.getDescuentoMaximo());
            lblDetalle.setText(p.getDescripcionGama() + " | Con descuento máximo ("
                    + (int) p.getDescuentoMaximo() + "%): " + formatoDinero(conDescuento));
        } catch (DescuentoInvalidoException e) {
            lblDetalle.setText(e.getMessage());
        }
    }

    private void actualizarEstado() {
        lblEstado.setText("Perfumes: " + repositorio.cantidad()
                + " | Valor del inventario: " + formatoDinero(repositorio.calcularValorInventario()));
    }

    private void formatearDinero(TableColumn<Perfume, Double> columna) {
        columna.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : formatoDinero(valor));
            }
        });
    }

    private static String formatoDinero(double valor) {
        return String.format("$%,.0f", valor);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
