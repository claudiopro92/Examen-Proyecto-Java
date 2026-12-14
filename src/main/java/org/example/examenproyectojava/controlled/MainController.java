package org.example.examenproyectojava.controlled;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.examenproyectojava.dao.ConsolaDaoClass;
import org.example.examenproyectojava.dao.ConsolaDaoClass;
import org.example.examenproyectojava.dao.PersistenciaException;
import org.example.examenproyectojava.model.Cliente;
import org.example.examenproyectojava.model.Consola;
import org.example.examenproyectojava.model.PS5;
import org.example.examenproyectojava.model.XboxSeriesX;
import org.example.examenproyectojava.repository.GamezoneRepository;

import java.text.NumberFormat;
import java.util.Locale;


public class MainController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbCondicion;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Integer> cmbGarantia;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private GridPane panelPs5;
    @FXML private ComboBox<Integer> cmbControles;
    @FXML private CheckBox chkGta;

    @FXML private CheckBox chkGamePass;
    @FXML private CheckBox chkCargador;

    @FXML private Label lblPrecioFinal;
    @FXML private Label lblDetalleGarantia;
    @FXML private Label lblMensaje;

    @FXML private TableView<Consola> tblConsolas;
    @FXML private TableColumn<Consola, String> colCodigo;
    @FXML private TableColumn<Consola, String> colTipo;
    @FXML private TableColumn<Consola, String> colCondicion;
    @FXML private TableColumn<Consola, String> colCliente;
    @FXML private TableColumn<Consola, String> colGarantia;
    @FXML private TableColumn<Consola, String> colEstado;
    @FXML private TableColumn<Consola, String> colPrecio;

    private final ConsolaDaoClass dao = new ConsolaDaoClass();
    private final ObservableList<Consola> listaConsolas = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private final GamezoneRepository repository = new GamezoneRepository();

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("PS5", "XBOX Series X"));
        cmbCondicion.setItems(FXCollections.observableArrayList("Nueva", "Usada"));
        cmbGarantia.setItems(FXCollections.observableArrayList(3, 6, 9, 12));
        cmbEstado.setItems(FXCollections.observableArrayList(
                Consola.ESTADO_RESERVADA, Consola.ESTADO_PAGADA, Consola.ESTADO_ENTREGADA));
        cmbEstado.setValue(Consola.ESTADO_RESERVADA);

        cmbControles.setItems(FXCollections.observableArrayList(1, 2));
        cmbControles.setValue(1);

        configurarTabla();
        cargarDatosTabla();
    }





    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoId()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoConsola()));
        colCondicion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCondicion()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().toString()));
        colGarantia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().calcularMesesGarantia() + " meses"));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colPrecio.setCellValueFactory(d -> new SimpleStringProperty(formatoMoneda.format(d.getValue().calcularPrecioFinal())));

        tblConsolas.setItems(listaConsolas);
    }

    private void cargarDatosTabla() {
        try {
            listaConsolas.setAll(dao.obtenerTodas());
        } catch (PersistenciaException e) {
            mostrarError("Error de conexión con Oracle Cloud: " + e.getMessage());
        }
    }

    @FXML
    private void onTipoChanged() {
        String tipo = cmbTipo.getValue();
        boolean esPs5 = "PS5".equals(tipo);
        boolean esXbox = "XBOX Series X".equals(tipo);

        if (panelPs5 != null) panelPs5.setDisable(!esPs5);
        cmbControles.setDisable(!esPs5);
        chkGta.setDisable(!esPs5);

        chkGamePass.setDisable(!esXbox);
        chkCargador.setDisable(!esXbox);

        if (esPs5) {
            txtPrecioBase.setText("500000");
            chkGamePass.setSelected(false);
            chkCargador.setSelected(false);
        } else if (esXbox) {
            txtPrecioBase.setText("450000");
            cmbControles.setValue(1);
            chkGta.setSelected(false);
        }
    }

    @FXML
    private void onCalcular() {
        try {
            Consola consola = construirConsolaDesdeFormulario();
            if (lblPrecioFinal != null) {
                lblPrecioFinal.setText(formatoMoneda.format(consola.calcularPrecioFinal()));
            }
            if (lblDetalleGarantia != null) {
                lblDetalleGarantia.setText(consola.obtenerDetalleGarantia());
            }
            mostrarInfo("Cálculo realizado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onReservar() {
        try {
            Consola consola = construirConsolaDesdeFormulario();
            dao.insertar(consola);
            cargarDatosTabla();
            mostrarExito("Consola " + consola.getCodigoId() + " (" + consola.getTipoConsola() + ") registrada correctamente.");
            onLimpiar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Consola seleccionada = tblConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar una consola de la tabla para avanzar su estado.");
            return;
        }

        try {
            String estadoActual = seleccionada.getEstado();
            if (Consola.ESTADO_RESERVADA.equalsIgnoreCase(estadoActual)) {
                seleccionada.setEstado(Consola.ESTADO_PAGADA);
            } else if (Consola.ESTADO_PAGADA.equalsIgnoreCase(estadoActual)) {
                seleccionada.setEstado(Consola.ESTADO_ENTREGADA);
            } else {
                mostrarInfo("La consola " + seleccionada.getCodigoId() + " ya se encuentra en estado Entregada.");
                return;
            }

            dao.actualizar(seleccionada);
            cargarDatosTabla();
            mostrarExito("Estado actualizado a '" + seleccionada.getEstado() + "' para " + seleccionada.getCodigoId() + ".");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onVerDetalle() {
        Consola seleccionada = tblConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una consola de la tabla para ver su detalle.");
            return;
        }
        String detalle = seleccionada.getCodigoId() + " -> " + seleccionada.obtenerDetalleGarantia()
                + " | Precio final: " + formatoMoneda.format(seleccionada.calcularPrecioFinal());
        if (lblDetalleGarantia != null) {
            lblDetalleGarantia.setText(seleccionada.obtenerDetalleGarantia());
        }
        mostrarInfo(detalle);
    }

    @FXML
    private void onLimpiar() {
        if (txtRut != null) txtRut.clear();
        if (txtNombre != null) txtNombre.clear();
        cmbTipo.setValue(null);
        txtCodigo.clear();
        cmbCondicion.setValue(null);
        txtPrecioBase.clear();
        cmbGarantia.setValue(null);
        cmbEstado.setValue(Consola.ESTADO_RESERVADA);

        cmbControles.setValue(1);
        chkGta.setSelected(false);
        chkGamePass.setSelected(false);
        chkCargador.setSelected(false);

        if (lblPrecioFinal != null) lblPrecioFinal.setText("$0");
        if (lblDetalleGarantia != null) lblDetalleGarantia.setText("Detalle de garantía");
    }

    private Consola construirConsolaDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de consola (PS5 o XBOX Series X).");
        }

        String rut = (txtRut != null) ? txtRut.getText() : "";
        String nombre = (txtNombre != null) ? txtNombre.getText() : "";
        Cliente cliente = new Cliente(rut, nombre);

        Integer garantia = cmbGarantia.getValue();
        if (garantia == null) {
            throw new IllegalArgumentException("Debe seleccionar los meses de garantía (3, 6, 9 o 12).");
        }

        int precioBase;
        try {
            precioBase = Integer.parseInt(txtPrecioBase.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio base debe ser un número entero válido.");
        }

        String codigo = txtCodigo.getText();
        String condicion = cmbCondicion.getValue();
        String estado = (cmbEstado.getValue() != null) ? cmbEstado.getValue() : Consola.ESTADO_RESERVADA;

        if ("PS5".equals(tipo)) {
            int controles = (cmbControles.getValue() != null) ? cmbControles.getValue() : 1;
            return new PS5(0, codigo, condicion, precioBase, garantia, estado, cliente, controles, chkGta.isSelected());
        } else {
            return new XboxSeriesX(0, codigo, condicion, precioBase, garantia, estado, cliente, chkGamePass.isSelected(), chkCargador.isSelected());
        }
    }

    private void mostrarExito(String msg) {
        if (lblMensaje != null) {
            lblMensaje.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
            lblMensaje.setText(msg);
        }
    }

    private void mostrarError(String msg) {
        if (lblMensaje != null) {
            lblMensaje.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
            lblMensaje.setText(msg);
        }
    }

    private void mostrarInfo(String msg) {
        if (lblMensaje != null) {
            lblMensaje.setStyle("-fx-text-fill: #1d4ed8; -fx-font-weight: bold;");
            lblMensaje.setText(msg);
        }
    }
}