package cl.duoc.comida.controller;

import cl.duoc.comida.dao.PersistenciaException;
import cl.duoc.comida.model.Categoria;
import cl.duoc.comida.model.Comida;
import cl.duoc.comida.model.Completo;
import cl.duoc.comida.model.EstadoComida;
import cl.duoc.comida.model.Hamburguesa;
import cl.duoc.comida.repository.ComidaRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormComidaController {

    private ComidaRepository repository;
    private Comida comidaEnEdicion;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Categoria> cbCategoria;

    @FXML private TextField txtNuevaCategoriaNombre;
    @FXML private TextField txtNuevaCategoriaDescripcion;
    @FXML private Button btnAgregarCategoria;

    @FXML private ComboBox<String> cbEstado;

    @FXML private ComboBox<String> cbTipoSalchicha;
    @FXML private ComboBox<String> cbTipoCarne;
    @FXML private TextField txtCantidadMedallones;
    @FXML private CheckBox chkExtra;
    @FXML private CheckBox chkTomate;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    public void setRepository(ComidaRepository repository) {
        this.repository = repository;
        cargarCategorias();
    }

    public void setComida(Comida comida) {
        this.comidaEnEdicion = comida;
        inicializarFormulario();
    }

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                Completo.TIPO,
                Hamburguesa.TIPO
        ));
        cbTipo.valueProperty().addListener((obs, o, n) -> actualizarCamposPorTipo());

        cbEstado.setItems(FXCollections.observableArrayList(EstadoComida.VALORES));
        cbTipoSalchicha.setItems(FXCollections.observableArrayList(Completo.TIPOS_SALCHICHA));
        cbTipoCarne.setItems(FXCollections.observableArrayList(Hamburguesa.TIPOS_CARNE));

        cbTipo.setValue(Completo.TIPO);
        cbEstado.setValue(EstadoComida.INICIAL);
        actualizarCamposPorTipo();
    }

    private void inicializarFormulario() {
        if (comidaEnEdicion == null) {
            cbTipo.setDisable(false);
            txtCodigo.setDisable(false);
            cbTipo.setValue(Completo.TIPO);
            cbEstado.setValue(EstadoComida.INICIAL);
            cbEstado.setDisable(true);
            btnGuardar.setText("Registrar");
            limpiarCampos();
        } else {
            cbTipo.setValue(comidaEnEdicion.getTipo());
            cbTipo.setDisable(true);
            txtCodigo.setText(comidaEnEdicion.getCodigo());
            txtCodigo.setDisable(true);
            txtNombre.setText(comidaEnEdicion.getNombre());
            txtPrecioBase.setText(String.valueOf(comidaEnEdicion.getPrecioBase()));
            cbCategoria.setValue(comidaEnEdicion.getCategoria());
            cbEstado.setValue(comidaEnEdicion.getEstado());
            cbEstado.setDisable(false);

            if (comidaEnEdicion instanceof Completo completo) {
                cbTipoSalchicha.setValue(completo.getTipoSalchicha());
                chkExtra.setSelected(completo.isConExtra());
                chkTomate.setSelected(completo.isConTomate());
            } else if (comidaEnEdicion instanceof Hamburguesa hamburguesa) {
                cbTipoCarne.setValue(hamburguesa.getTipoCarne());
                txtCantidadMedallones.setText(String.valueOf(hamburguesa.getCantidadMedallones()));
                chkExtra.setSelected(hamburguesa.isConExtra());
                chkTomate.setSelected(false);
            }

            btnGuardar.setText("Guardar cambios");
            actualizarCamposPorTipo();
        }
    }

    private void cargarCategorias() {
        if (repository == null) {
            return;
        }
        try {
            cbCategoria.setItems(FXCollections.observableArrayList(
                    repository.listarCategorias()
            ));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAgregarCategoria() {
        if (repository == null) {
            return;
        }
        try {
            Categoria nueva = new Categoria(
                    txtNuevaCategoriaNombre.getText(),
                    txtNuevaCategoriaDescripcion.getText()
            );
            repository.registrarCategoria(nueva);
            cargarCategorias();
            cbCategoria.setValue(nueva);
            txtNuevaCategoriaNombre.clear();
            txtNuevaCategoriaDescripcion.clear();
            mostrarExito("Categoría registrada correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        if (repository == null) {
            mostrarError("Repositorio no inicializado.");
            return;
        }

        try {
            String tipo = cbTipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Selecciona el tipo de comida.");
            }

            String codigo = txtCodigo.getText();
            String nombre = txtNombre.getText();
            double precioBase = leerDecimal(
                    txtPrecioBase.getText(),
                    "El precio base debe ser un número."
            );
            Categoria categoria = cbCategoria.getValue();
            String estado = cbEstado.getValue();

            if (categoria == null) {
                throw new IllegalArgumentException("Selecciona o registra una categoría.");
            }
            if (estado == null) {
                throw new IllegalArgumentException("Selecciona un estado.");
            }

            Comida comida;
            if (Completo.TIPO.equals(tipo)) {
                String tipoSalchicha = cbTipoSalchicha.getValue();
                if (tipoSalchicha == null) {
                    throw new IllegalArgumentException("Selecciona el tipo de salchicha.");
                }
                comida = new Completo(
                        codigo, nombre, precioBase, categoria,
                        tipoSalchicha,
                        chkExtra.isSelected(),
                        chkTomate.isSelected()
                );
            } else {
                String tipoCarne = cbTipoCarne.getValue();
                if (tipoCarne == null) {
                    throw new IllegalArgumentException("Selecciona el tipo de carne.");
                }
                int cantidadMedallones = leerEntero(
                        txtCantidadMedallones.getText(),
                        "La cantidad de medallones debe ser un número entero."
                );
                comida = new Hamburguesa(
                        codigo, nombre, precioBase, categoria,
                        tipoCarne, cantidadMedallones, chkExtra.isSelected()
                );
            }

            comida.setEstado(estado);

            if (comidaEnEdicion == null) {
                repository.registrar(comida);
            } else {
                comida.setId(comidaEnEdicion.getId());
                repository.actualizar(comida);
            }

            cerrarVentana();

        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void actualizarCamposPorTipo() {
        boolean esCompleto = Completo.TIPO.equals(cbTipo.getValue());
        boolean esHamburguesa = Hamburguesa.TIPO.equals(cbTipo.getValue());

        cbTipoSalchicha.setDisable(!esCompleto);
        cbTipoCarne.setDisable(!esHamburguesa);
        txtCantidadMedallones.setDisable(!esHamburguesa);
        chkTomate.setDisable(!esCompleto);

        chkExtra.setDisable(!(esCompleto || esHamburguesa));

        if (esCompleto) {
            chkExtra.setText("Con palta");
        } else if (esHamburguesa) {
            chkExtra.setText("Con queso");
        } else {
            chkExtra.setText("Con ingrediente extra");
        }

        if (!esCompleto) {
            chkTomate.setSelected(false);
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void limpiarCampos() {
        txtCodigo.clear();
        txtNombre.clear();
        txtPrecioBase.clear();
        cbTipoSalchicha.setValue(null);
        cbTipoCarne.setValue(null);
        txtCantidadMedallones.clear();
        chkExtra.setSelected(false);
        chkTomate.setSelected(false);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle(
                "-fx-padding: 8 10 8 10; "
                        + "-fx-background-color: " + fondo + "; "
                        + "-fx-border-color: " + borde + "; "
                        + "-fx-text-fill: " + texto + ";"
        );
        lblMensaje.setText(mensaje);
    }
}