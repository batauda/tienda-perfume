package com.perfumeria.controller;

import com.perfumeria.exception.PersistenciaException;
import com.perfumeria.exception.ValidacionException;
import com.perfumeria.model.Perfume;
import com.perfumeria.model.PerfumeFactory;
import com.perfumeria.repository.PerfumeRepository;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private ComboBox<String> cmbGama;
    @FXML private TextField txtMililitros;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;
    @FXML private Label lblError;

    private PerfumeRepository repositorio;
    private Perfume original;

    @FXML
    private void initialize() {
        cmbGama.getItems().addAll("ALTA", "MEDIA", "BAJA");
    }

    /** Recibe el repositorio y el perfume a editar (null si es uno nuevo). */
    public void configurar(PerfumeRepository repositorio, Perfume perfume) {
        this.repositorio = repositorio;
        this.original = perfume;
        if (perfume != null) {
            lblTitulo.setText("Editar perfume");
            txtNombre.setText(perfume.getNombre());
            txtMarca.setText(perfume.getMarca());
            cmbGama.setValue(perfume.getGama());
            txtMililitros.setText(String.valueOf(perfume.getMililitros()));
            txtPrecio.setText(String.valueOf(perfume.getPrecioBase()));
            txtStock.setText(String.valueOf(perfume.getStock()));
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Perfume perfume = construirDesdeFormulario();
            if (original == null) {
                repositorio.agregar(perfume);
            } else {
                repositorio.actualizar(perfume);
            }
            cerrar();
        } catch (ValidacionException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblError.setText("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Perfume construirDesdeFormulario() throws ValidacionException {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            throw new ValidacionException("El nombre es obligatorio.");
        }
        String marca = txtMarca.getText().trim();
        if (marca.isEmpty()) {
            throw new ValidacionException("La marca es obligatoria.");
        }
        String gama = cmbGama.getValue();
        if (gama == null) {
            throw new ValidacionException("Seleccione una gama.");
        }
        int mililitros = leerEntero(txtMililitros, "Los mililitros");
        double precio = leerDecimal(txtPrecio, "El precio base");
        int stock = leerEntero(txtStock, "El stock");

        int id = original == null ? 0 : original.getId();
        try {
            return PerfumeFactory.crear(gama, id, nombre, marca, mililitros, precio, stock);
        } catch (IllegalArgumentException e) {
            throw new ValidacionException(e.getMessage());
        }
    }

    private int leerEntero(TextField campo, String nombreCampo) throws ValidacionException {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombreCampo + " debe ser un número entero.");
        }
    }

    private double leerDecimal(TextField campo, String nombreCampo) throws ValidacionException {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombreCampo + " debe ser un número.");
        }
    }

    private void cerrar() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }
}
