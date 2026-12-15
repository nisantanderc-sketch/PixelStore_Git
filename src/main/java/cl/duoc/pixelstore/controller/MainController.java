package cl.duoc.pixelstore.controller;

import cl.duoc.pixelstore.dao.PersistenciaException;
import cl.duoc.pixelstore.dao.ProveedorDAOImpl;
import cl.duoc.pixelstore.dao.VideojuegoDAOImpl;
import cl.duoc.pixelstore.model.*;
import cl.duoc.pixelstore.repository.ProveedorRepository;
import cl.duoc.pixelstore.repository.VideojuegoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final VideojuegoRepository videojuegoRepo = new VideojuegoRepository(new VideojuegoDAOImpl());
    private final ProveedorRepository proveedorRepo = new ProveedorRepository(new ProveedorDAOImpl());
    private final ObservableList<Videojuego> datosTabla = FXCollections.observableArrayList();

    // Componentes del formulario (izquierda)
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecio;
    @FXML private ComboBox<Proveedor> cbProveedor;
    @FXML private ComboBox<EstadoVideojuego> cbEstado;

    // Datos propios de Juego Físico
    @FXML private ComboBox<String> cbPlataforma;
    @FXML private CheckBox chkCajaOriginal;

    // Datos propios de Juego Digital
    @FXML private TextField txtTamanoGb;
    @FXML private CheckBox chkSuscripcion;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // Componentes de la tabla y búsqueda (derecha)
    @FXML private TextField txtBuscar;
    @FXML private TableView<Videojuego> tabla;
    @FXML private TableColumn<Videojuego, String> colCodigo;
    @FXML private TableColumn<Videojuego, String> colTipo;
    @FXML private TableColumn<Videojuego, String> colTitulo;
    @FXML private TableColumn<Videojuego, String> colDetalle;
    @FXML private TableColumn<Videojuego, String> colProveedor;
    @FXML private TableColumn<Videojuego, String> colEstado;
    @FXML private TableColumn<Videojuego, String> colPrecio;

    // Mensaje inferior
    @FXML private Label lblMensaje;

    private Videojuego videojuegoEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(JuegoFisico.TIPO, JuegoDigital.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoVideojuego.values()));
        cbPlataforma.setItems(FXCollections.observableArrayList(JuegoFisico.PLATAFORMAS));

        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().obtenerDetalleComercial()));
        colProveedor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProveedor().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioFinal())));

        tabla.setItems(datosTabla);
        tabla.setPlaceholder(new Label("No hay videojuegos registrados."));

        // Búsqueda en tiempo real por código o proveedor
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrarTabla(actual));

        cargarProveedores();
        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Videojuego videojuego;
        try {
            videojuego = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (videojuegoEnEdicion == null) {
                videojuegoRepo.registrar(videojuego);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(videojuego.getTitulo() + " (" + videojuego.getCodigo() + ") registrado correctamente.");
            } else {
                videojuegoRepo.actualizar(videojuego);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(videojuego.getTitulo() + " (" + videojuego.getCodigo() + ") actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Videojuego seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego de la tabla para editar.");
            return;
        }

        videojuegoEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(seleccionado.getTitulo());
        txtAnio.setText(String.valueOf(seleccionado.getAnioLanzamiento()));
        txtPrecio.setText(String.format("%.0f", seleccionado.getPrecioBase()));
        cbProveedor.setValue(seleccionado.getProveedor());
        cbEstado.setValue(seleccionado.getEstado());
        cbEstado.setDisable(false);

        if (seleccionado instanceof JuegoFisico) {
            JuegoFisico fisico = (JuegoFisico) seleccionado;
            cbPlataforma.setValue(fisico.getPlataforma());
            chkCajaOriginal.setSelected(fisico.isCajaOriginal());
        } else if (seleccionado instanceof JuegoDigital) {
            JuegoDigital digital = (JuegoDigital) seleccionado;
            txtTamanoGb.setText(String.valueOf(digital.getTamanoGb()));
            chkSuscripcion.setSelected(digital.isRequiereSuscripcion());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtTitulo.requestFocus();
        mostrarInfo("Editando " + seleccionado.getCodigo() + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Videojuego seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego de la tabla para eliminar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar el videojuego " + seleccionado.getCodigo() + "?");
        alerta.setContentText("Se eliminará \"" + seleccionado.getTitulo() + "\" de la base de datos.");

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                videojuegoRepo.eliminar(seleccionado.getCodigo());
                if (videojuegoEnEdicion != null && videojuegoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                    limpiarFormulario();
                }
                cargarTabla();
                mostrarExito(seleccionado.getTitulo() + " (" + seleccionado.getCodigo() + ") eliminado correctamente.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private Videojuego crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de videojuego (Físico o Digital).");
        }

        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        int anio = leerEntero(txtAnio.getText(), "El año debe ser un número entero.");
        double precio = leerDecimal(txtPrecio.getText(), "El precio base debe ser un número válido.");
        Proveedor proveedor = cbProveedor.getValue();
        EstadoVideojuego estado = cbEstado.getValue();

        if (JuegoFisico.TIPO.equals(tipo)) {
            return new JuegoFisico(
                    codigo, titulo, anio, precio, estado, proveedor,
                    cbPlataforma.getValue(), chkCajaOriginal.isSelected()
            );
        } else {
            double tamanoGb = leerDecimal(txtTamanoGb.getText(), "El tamaño en GB debe ser un número válido.");
            return new JuegoDigital(
                    codigo, titulo, anio, precio, estado, proveedor,
                    tamanoGb, chkSuscripcion.isSelected()
            );
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esFisico = JuegoFisico.TIPO.equals(cbTipo.getValue());
        boolean esDigital = JuegoDigital.TIPO.equals(cbTipo.getValue());

        cbPlataforma.setDisable(!esFisico);
        chkCajaOriginal.setDisable(!esFisico);

        txtTamanoGb.setDisable(!esDigital);
        chkSuscripcion.setDisable(!esDigital);
    }

    private void limpiarFormulario() {
        videojuegoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtTitulo.clear();
        txtAnio.clear();
        txtPrecio.clear();
        cbProveedor.setValue(null);
        cbEstado.setValue(EstadoVideojuego.DISPONIBLE);
        cbEstado.setDisable(true);

        cbPlataforma.setValue(null);
        chkCajaOriginal.setSelected(false);
        txtTamanoGb.clear();
        chkSuscripcion.setSelected(false);

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private void cargarProveedores() {
        try {
            cbProveedor.setItems(FXCollections.observableArrayList(proveedorRepo.listarTodos()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            videojuegoRepo.listarTodos();
            filtrarTabla(txtBuscar.getText());
        } catch (PersistenciaException e) {
            datosTabla.clear();
            mostrarError(e.getMessage());
        }
    }

    private void filtrarTabla(String texto) {
        datosTabla.setAll(videojuegoRepo.buscar(texto));
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private String formatearPrecio(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
