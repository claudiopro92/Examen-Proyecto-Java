
package org.example.examenproyectojava.controlled;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.examenproyectojava.dao.ConsolaDAO;
import org.example.examenproyectojava.dao.ConsolaDaoClass;
import org.example.examenproyectojava.dao.PersistenciaException;
import org.example.examenproyectojava.model.Cliente;
import org.example.examenproyectojava.model.Consola;
import org.example.examenproyectojava.model.PS5;
import org.example.examenproyectojava.model.XboxSeriesX;

import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigoId;
    @FXML private ComboBox<String> cmbCondicion;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Integer> cmbGarantia;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox boxPs5;
    @FXML private ComboBox<Integer> cmbControles;
    @FXML private CheckBox chkGtaVi;

    @FXML private VBox boxXbox;
    @FXML private CheckBox chkGamePass;
    @FXML private CheckBox chkCargador;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Consola> tblConsolas;
    @FXML private TableColumn<Consola, String> colCodigo;
    @FXML private TableColumn<Consola, String> colTipo;
    @FXML private TableColumn<Consola, String> colCondicion;
    @FXML private TableColumn<Consola, String> colCliente;
    @FXML private TableColumn<Consola, String> colEstado;
    @FXML private TableColumn<Consola, String> colGarantia;
    @FXML private TableColumn<Consola, String> colPrecioFinal;

    @FXML private Label lblMensaje;

    private final ConsolaDAO dao = new ConsolaDaoClass();
    private final ObservableList<Consola> listaConsolas = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    private Consola consolaEnEdicion = null;

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        cargarDatosTabla();
    }

    private void configurarCombos() {
        cmbTipo.setItems(FXCollections.observableArrayList("PS5", "XBOX Series X"));
        cmbCondicion.setItems(FXCollections.observableArrayList("Nueva", "Usada"));
        cmbGarantia.setItems(FXCollections.observableArrayList(3, 6, 9, 12));
        cmbEstado.setItems(FXCollections.observableArrayList(
                Consola.ESTADO_RESERVADA, Consola.ESTADO_PAGADA, Consola.ESTADO_ENTREGADA));
        cmbEstado.setValue(Consola.ESTADO_RESERVADA);

        cmbControles.setItems(FXCollections.observableArrayList(1, 2));
        cmbControles.setValue(1);

        // Habilita/deshabilita opciones específicas y sugiere precio base de referencia
        cmbTipo.valueProperty().addListener((obs, viejo, nuevo) -> {
            boolean esPs5 = "PS5".equals(nuevo);
            boolean esXbox = "XBOX Series X".equals(nuevo);

            boxPs5.setDisable(!esPs5);
            boxXbox.setDisable(!esXbox);

            if (consolaEnEdicion == null) {
                if (esPs5) {
                    txtPrecioBase.setText("500000");
                } else if (esXbox) {
                    txtPrecioBase.setText("450000");
                }
            }
        });
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoId()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoConsola()));
        colCondicion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCondicion()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colGarantia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().calcularMesesGarantia() + " meses"));
        colPrecioFinal.setCellValueFactory(d -> new SimpleStringProperty(formatoMoneda.format(d.getValue().calcularPrecioFinal())));

        tblConsolas.setItems(listaConsolas);
    }

    private void cargarDatosTabla() {
        try {
            listaConsolas.setAll(dao.obtenerTodas());
        } catch (PersistenciaException e) {
            mostrarError("Error de conexión: " + e.getMessage());
        }
    }

    @FXML
    private void onGuardarClick() {
        try {
            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Debe seleccionar el tipo de consola (PS5 o XBOX Series X).");
            }

            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText());
            String codigoId = txtCodigoId.getText();
            String condicion = cmbCondicion.getValue();
            Integer garantia = cmbGarantia.getValue();
            String estado = cmbEstado.getValue();

            if (garantia == null) {
                throw new IllegalArgumentException("Debe seleccionar los meses de garantía (3, 6, 9 o 12).");
            }

            int precioBase;
            try {
                precioBase = Integer.parseInt(txtPrecioBase.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El precio base debe ser un número entero válido.");
            }

            int id = (consolaEnEdicion != null) ? consolaEnEdicion.getId() : 0;
            Consola consola;

            if ("PS5".equals(tipo)) {
                int controles = (cmbControles.getValue() != null) ? cmbControles.getValue() : 1;
                consola = new PS5(id, codigoId, condicion, precioBase, garantia, estado, cliente, controles, chkGtaVi.isSelected());
            } else {
                consola = new XboxSeriesX(id, codigoId, condicion, precioBase, garantia, estado, cliente, chkGamePass.isSelected(), chkCargador.isSelected());
            }

            if (consolaEnEdicion == null) {
                dao.insertar(consola);
                mostrarExito("Consola " + consola.getCodigoId() + " (" + consola.getTipoConsola() + ") registrada correctamente.");
            } else {
                dao.actualizar(consola);
                mostrarExito("Consola " + consola.getCodigoId() + " actualizada correctamente.");
            }

            limpiarFormulario();
            cargarDatosTabla();

        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarClick() {
        Consola seleccionada = tblConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar una consola de la tabla para editarla.");
            return;
        }

        consolaEnEdicion = seleccionada;
        txtRut.setText(seleccionada.getCliente().getRut());
        txtRut.setDisable(true);
        txtNombre.setText(seleccionada.getCliente().getNombre());

        txtCodigoId.setText(seleccionada.getCodigoId());
        txtCodigoId.setDisable(true); // El código único no se modifica

        cmbTipo.setValue(seleccionada.getTipoConsola());
        cmbTipo.setDisable(true);

        cmbCondicion.setValue(seleccionada.getCondicion());
        txtPrecioBase.setText(String.valueOf(seleccionada.getPrecioBase()));
        cmbGarantia.setValue(seleccionada.getMesesGarantia());
        cmbEstado.setValue(seleccionada.getEstado());

        if (seleccionada instanceof PS5 p) {
            cmbControles.setValue(p.getCantidadControles());
            chkGtaVi.setSelected(p.isIncluyeGtaVI());
        } else if (seleccionada instanceof XboxSeriesX x) {
            chkGamePass.setSelected(x.isIncluyeGamePass());
            chkCargador.setSelected(x.isIncluyeCargadorBaterias());
        }

        btnGuardar.setText("Guardar Cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando consola " + seleccionada.getCodigoId() + ". Modifique los datos y presione Guardar Cambios.");
    }

    @FXML
    private void onEliminarClick() {
        Consola seleccionada = tblConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar una consola de la tabla para eliminarla.");
            return;
        }

        try {
            dao.eliminar(seleccionada.getId());
            if (consolaEnEdicion != null && consolaEnEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarDatosTabla();
            mostrarExito("Consola " + seleccionada.getCodigoId() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onVerGarantiaClick() {
        Consola seleccionada = tblConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una consola de la tabla para consultar su detalle de garantía.");
            return;
        }
        mostrarInfo(seleccionada.getCodigoId() + " -> " + seleccionada.obtenerDetalleGarantia());
    }

    @FXML
    private void onCancelarEdicionClick() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    private void limpiarFormulario() {
        consolaEnEdicion = null;
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtCodigoId.clear();
        txtCodigoId.setDisable(false);
        cmbTipo.setValue(null);
        cmbTipo.setDisable(false);
        cmbCondicion.setValue(null);
        txtPrecioBase.clear();
        cmbGarantia.setValue(null);
        cmbEstado.setValue(Consola.ESTADO_RESERVADA);

        cmbControles.setValue(1);
        chkGtaVi.setSelected(false);
        chkGamePass.setSelected(false);
        chkCargador.setSelected(false);

        boxPs5.setDisable(true);
        boxXbox.setDisable(true);

        btnGuardar.setText("Registrar");
        btnCancelar.setDisable(true);
    }

    private void mostrarExito(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }

    private void mostrarError(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }

    private void mostrarInfo(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #1d4ed8; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }
}