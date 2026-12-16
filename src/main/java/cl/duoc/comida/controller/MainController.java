package cl.duoc.comida.controller;

import cl.duoc.comida.dao.CategoriaMysqlDAO;
import cl.duoc.comida.dao.ComidaMysqlDAO;
import cl.duoc.comida.dao.PersistenciaException;
import cl.duoc.comida.model.Comida;
import cl.duoc.comida.model.Completo;
import cl.duoc.comida.model.ConExtra;
import cl.duoc.comida.model.EstadoComida;
import cl.duoc.comida.model.Hamburguesa;
import cl.duoc.comida.repository.ComidaRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MainController {

    private final ComidaRepository repository = new ComidaRepository(
            new ComidaMysqlDAO(),
            new CategoriaMysqlDAO()
    );

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblTotalRegistros;
    @FXML private Label lblSumaCostos;

    @FXML private TableView<Comida> tabla;
    @FXML private TableColumn<Comida, String> colCodigo;
    @FXML private TableColumn<Comida, String> colTipo;
    @FXML private TableColumn<Comida, String> colNombre;
    @FXML private TableColumn<Comida, String> colCategoria;
    @FXML private TableColumn<Comida, String> colEstado;
    @FXML private TableColumn<Comida, String> colCosto;
    @FXML private TableColumn<Comida, String> colExtra;

    @FXML private Label lblMensaje;

    private ObservableList<Comida> datosMaestros = FXCollections.observableArrayList();
    private FilteredList<Comida> datosFiltrados;

    @FXML
    private void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos",
                Completo.TIPO,
                Hamburguesa.TIPO
        ));
        cbFiltroTipo.setValue("Todos");

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colCategoria.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCategoria().getNombre()));
        colEstado.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoVenta())));
        colExtra.setCellValueFactory(c -> {
            Comida comida = c.getValue();
            if (comida instanceof Completo completo) {
                boolean palta = completo.isConExtra();
                boolean tomate = completo.isConTomate();
                if (palta && tomate) return new SimpleStringProperty("Palta, Tomate");
                if (palta) return new SimpleStringProperty("Palta");
                if (tomate) return new SimpleStringProperty("Tomate");
                return new SimpleStringProperty("No");
            }
            if (comida instanceof ConExtra extra && extra.isConExtra()) {
                return new SimpleStringProperty("Queso");
            }
            return new SimpleStringProperty("No");
        });

        tabla.setPlaceholder(new Label("No hay comidas para mostrar."));
        configurarEstiloFilas();

        txtBuscar.textProperty().addListener((obs, o, n) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, o, n) -> aplicarFiltro());

        cargarTabla();
    }

    @FXML
    private void onNuevaComida() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Comida seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una comida de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        Comida seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una comida de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar comida");
        confirmacion.setContentText("¿Seguro que deseas eliminar "
                + seleccionada.getNombre() + " (" + seleccionada.getCodigo() + ")?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminar(seleccionada.getId());
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Comida comida) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/comida/view/form-comida.fxml")
            );
            Parent root = loader.load();

            FormComidaController controller = loader.getController();
            controller.setRepository(repository);
            controller.setComida(comida);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tabla.getScene().getWindow());
            stage.setTitle(comida == null ? "Registrar comida" : "Editar comida");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            cargarTabla();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            List<Comida> todas = repository.listarTodas();
            datosMaestros = FXCollections.observableArrayList(todas);
            datosFiltrados = new FilteredList<>(datosMaestros, c -> true);

            SortedList<Comida> ordenada = new SortedList<>(datosFiltrados);
            ordenada.comparatorProperty().bind(tabla.comparatorProperty());
            tabla.setItems(ordenada);

            aplicarFiltro();
            actualizarIndicadores();
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        if (datosFiltrados == null) {
            return;
        }

        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();

        datosFiltrados.setPredicate(comida -> {
            boolean coincideTipo = tipo == null
                    || "Todos".equalsIgnoreCase(tipo)
                    || comida.getTipo().equalsIgnoreCase(tipo);

            boolean coincideTexto = texto.isEmpty()
                    || comida.getCodigo().toLowerCase().contains(texto)
                    || comida.getNombre().toLowerCase().contains(texto)
                    || comida.getCategoria().getNombre().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });
    }

    private void actualizarIndicadores() {
        lblTotalRegistros.setText("Registros: " + repository.contarComidas());
        lblSumaCostos.setText("Total venta: " + formatearCosto(repository.calcularTotalVenta()));
    }

    private void configurarEstiloFilas() {
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Comida item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll(
                        "estado-disponible",
                        "estado-preparacion",
                        "estado-agotado"
                );
                if (empty || item == null) {
                    return;
                }
                if (EstadoComida.DISPONIBLE.equals(item.getEstado())) {
                    getStyleClass().add("estado-disponible");
                } else if (EstadoComida.EN_PREPARACION.equals(item.getEstado())) {
                    getStyleClass().add("estado-preparacion");
                } else if (EstadoComida.AGOTADO.equals(item.getEstado())) {
                    getStyleClass().add("estado-agotado");
                }
            }
        });
    }

    private String describir(Comida comida) {
        return comida.getNombre() + " (" + comida.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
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