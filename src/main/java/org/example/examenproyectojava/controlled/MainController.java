package org.example.examenproyectojava.controlled;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.examenproyectojava.dao.ConsolaDaoClass;
import org.example.examenproyectojava.dao.PersistenciaException;
import org.example.examenproyectojava.model.Cliente;
import org.example.examenproyectojava.model.Consola;
import org.example.examenproyectojava.model.PS5;
import org.example.examenproyectojava.model.XboxSeriesX;
import org.example.examenproyectojava.repository.GamezoneRepository;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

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

    private final GamezoneRepository repository = new GamezoneRepository(new ConsolaDaoClass());
    private final ObservableList<Consola> listaConsolas = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("PS5", "XBOX Series X"));
        cmbCondicion.setItems(FXCollections.observableArrayList("Nueva", "Usada"));
        cmbGarantia.setItems(FXCollections.observableArrayList(3, 6, 9, 12));
        cmbEstado.setItems(FXCollections.observableArrayList(
                Consola.ESTADO_RESERVADA,
                Consola.ESTADO_PAGADA,
                Consola.ESTADO_ENTREGADA
        ));
        cmbControles.setItems(FXCollections.observableArrayList(1, 2));

        cmbTipo.setValue("PS5");
        cmbCondicion.setValue("Nueva");
        cmbGarantia.setValue(12);
        cmbEstado.setValue(Consola.ESTADO_RESERVADA);
        cmbControles.setValue(1);

        configurarTabla();
        onTipoChanged();
        cargarDatosTabla();
    }
    @FXML
    private void onModificar() {
        Consola seleccionada = tblConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una consola de la tabla para modificarla.");
            return;
        }

        try {
            Consola consolaModificada = construirConsolaDesdeFormulario(true);
            consolaModificada.setId(seleccionada.getId()); //

            repository.actualizarConsola(consolaModificada);
            cargarDatosTabla();
            limpiarCampos();
            mostrarInfo("Consola " + consolaModificada.getCodigoId() + " modificada correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }


    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoConsola()));
        colCondicion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCondicion()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getNombre() + " (" + c.getValue().getCliente().getRut() + ")"
        ));
        colGarantia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMesesGarantia() + " meses"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatoMoneda.format(c.getValue().calcularPrecioFinal())));
        tblConsolas.setItems(listaConsolas);
        tblConsolas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                cargarConsolaEnFormulario(seleccionada);
            }
        });
    }

    @FXML
    private void onTipoChanged() {
        boolean esPs5 = "PS5".equals(cmbTipo.getValue());
        if (panelPs5 != null) {
            panelPs5.setDisable(!esPs5);
        }
        chkGamePass.setDisable(esPs5);
        chkCargador.setDisable(esPs5);
        if (esPs5) {
            chkGamePass.setSelected(false);
            chkCargador.setSelected(false);
        } else {
            chkGta.setSelected(false);
        }
    }

    @FXML
    private void onCalcular() {
        try {
            Consola consola = construirConsolaDesdeFormulario(false);
            lblPrecioFinal.setText(formatoMoneda.format(consola.calcularPrecioFinal()));
            lblDetalleGarantia.setText(consola.obtenerDetalleGarantia());
            mostrarInfo("Cálculo realizado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onReservar() {
        try {
            Consola consola = construirConsolaDesdeFormulario(true);
            repository.registrarConsola(consola);
            cargarDatosTabla();
            limpiarCampos();
            mostrarInfo("Consola " + consola.getCodigoId() + " (" + consola.getTipoConsola() + ") registrada correctamente.");
        } catch (Throwable e) {
            e.printStackTrace();
            mostrarError("ERROR (" + e.getClass().getSimpleName() + "): " + e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarCampos();
        mostrarInfo("Formulario limpio.");
    }

    private void limpiarCampos() {
        txtRut.clear();
        txtNombre.clear();
        txtCodigo.clear();
        txtPrecioBase.clear();
        cmbTipo.setValue("PS5");
        cmbCondicion.setValue("Nueva");
        cmbGarantia.setValue(12);
        cmbEstado.setValue(Consola.ESTADO_RESERVADA);
        cmbControles.setValue(1);
        chkGta.setSelected(false);
        chkGamePass.setSelected(false);
        chkCargador.setSelected(false);
        lblPrecioFinal.setText("$0");
        lblDetalleGarantia.setText("Detalle de garantía");
        onTipoChanged();
        txtRut.setDisable(false);
        txtCodigo.setDisable(false);
        cmbTipo.setDisable(false);
        tblConsolas.getSelectionModel().clearSelection();
    }

    @FXML
    private void onAvanzarEstado() {
        Consola seleccionada = tblConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una consola de la tabla para avanzar su estado.");
            return;
        }
        try {
            String estadoActual = seleccionada.getEstado();
            if (Consola.ESTADO_RESERVADA.equalsIgnoreCase(estadoActual)) {
                seleccionada.setEstado(Consola.ESTADO_PAGADA);
            } else if (Consola.ESTADO_PAGADA.equalsIgnoreCase(estadoActual)) {
                seleccionada.setEstado(Consola.ESTADO_ENTREGADA);
            } else {
                mostrarError("La consola ya se encuentra en estado Entregada.");
                return;
            }
            repository.actualizarConsola(seleccionada);
            cargarDatosTabla();
            mostrarInfo("Estado actualizado a: " + seleccionada.getEstado());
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
        lblPrecioFinal.setText(formatoMoneda.format(seleccionada.calcularPrecioFinal()));
        lblDetalleGarantia.setText(seleccionada.obtenerDetalleGarantia());
        mostrarInfo("Detalle de " + seleccionada.getCodigoId() + ": " + seleccionada.obtenerDetalleGarantia());
    }

    private Consola construirConsolaDesdeFormulario(boolean validarClienteYCodigo) {
        Cliente cliente;
        String codigo;

        if (validarClienteYCodigo) {
            String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
            String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
            if (rut.isEmpty() || nombre.isEmpty()) {
                throw new IllegalArgumentException("Debe ingresar el RUT y el Nombre del cliente.");
            }
            cliente = new Cliente(rut, nombre);

            codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
            if (codigo.isEmpty()) {
                throw new IllegalArgumentException("Debe ingresar el código único de la consola (ej: GZ0013).");
            }
        } else {
            cliente = new Cliente("11111111-1", "Cotizacion");
            codigo = "GZ0000";
        }

        String tipo = cmbTipo.getValue();
        String condicion = cmbCondicion.getValue();
        Integer garantia = cmbGarantia.getValue();
        String estado = cmbEstado.getValue() != null ? cmbEstado.getValue() : Consola.ESTADO_RESERVADA;

        if (tipo == null || condicion == null || garantia == null) {
            throw new IllegalArgumentException("Complete Tipo, Condición y Garantía.");
        }

        int precioBase;
        try {
            precioBase = Integer.parseInt(txtPrecioBase.getText().trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("El Precio Base debe ser un número entero válido (ej: 500000).");
        }

        Consola consola;
        if ("PS5".equals(tipo)) {
            int controles = cmbControles.getValue() != null ? cmbControles.getValue() : 1;
            consola = new PS5(0, codigo, condicion, precioBase, garantia, estado, cliente, controles, chkGta.isSelected());
        } else {
            consola = new XboxSeriesX(0, codigo, condicion, precioBase, garantia, estado, cliente, chkGamePass.isSelected(), chkCargador.isSelected());
        }
        consola.setCliente(cliente);
        return consola;
    }

    private void cargarDatosTabla() {
        try {
            listaConsolas.clear();
            listaConsolas.addAll(repository.listarConsolas());
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar datos: " + e.getMessage());
        }
    }

    private void mostrarInfo(String mensaje) {
        if (lblMensaje != null) {
            lblMensaje.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
            lblMensaje.setText(mensaje);
        }
    }

    private void mostrarError(String mensaje) {
        if (lblMensaje != null) {
            lblMensaje.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
            lblMensaje.setText(mensaje);
        }
    }
    private void cargarConsolaEnFormulario(Consola c) {
        txtRut.setText(c.getCliente().getRut());
        txtNombre.setText(c.getCliente().getNombre());
        txtCodigo.setText(c.getCodigoId());
        cmbTipo.setValue(c instanceof PS5 ? "PS5" : "XBOX Series X");
        cmbCondicion.setValue(c.getCondicion());
        txtPrecioBase.setText(String.valueOf(c.getPrecioBase()));
        cmbGarantia.setValue(c.getMesesGarantia());
        cmbEstado.setValue(c.getEstado());

        txtRut.setDisable(true);
        txtCodigo.setDisable(true);
        cmbTipo.setDisable(true);

        onTipoChanged();
        if (c instanceof PS5 p) {
            cmbControles.setValue(p.getCantidadControles());
            chkGta.setSelected(p.isIncluyeGtaVI());
        } else if (c instanceof XboxSeriesX x) {
            chkGamePass.setSelected(x.isIncluyeGamePass());
            chkCargador.setSelected(x.isIncluyeCargadorBaterias());
        }
    }

    @FXML
    //
    private void onEliminar() {
        Consola seleccionada = tblConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una consola de la tabla para eliminarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la consola " + seleccionada.getCodigoId() + "?");
        confirmacion.setContentText("Cliente: " + seleccionada.getCliente().getNombre() +
                " (" + seleccionada.getCliente().getRut() + ")\nEsta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarConsola(seleccionada.getId());
                cargarDatosTabla();
                limpiarCampos();
                mostrarInfo("Consola " + seleccionada.getCodigoId() + " eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

}