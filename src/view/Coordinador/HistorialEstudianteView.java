package view.Coordinador;

import controller.ObservacionController;
import controller.UsuarioController;
import javafx.animation.*;
import javafx.collections.*;
import javafx.concurrent.Task;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import model.*;
import view.NavbarHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Vista Historial de Estudiante — EduObservador
 * Muestra todos los estudiantes con el conteo de sus observaciones.
 * Al seleccionar uno, despliega el detalle de cada falta.
 */
public class HistorialEstudianteView {

    private static final String GRIS_FONDO = "#F0F0F0";
    private static final double W          = 1440;
    private static final double H          = 900;

    public static void mostrar(Stage stage, Usuario usuario,
                               UsuarioController usuCtrl,
                               ObservacionController obsCtrl) {

        Coordinador coordinador = (Coordinador) usuario;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + GRIS_FONDO + ";");

        root.setTop(NavbarHelper.build("Historial", coordinador, stage, usuario, usuCtrl, obsCtrl));

        // ── Cuerpo ────────────────────────────────────────────────────────────
        VBox cuerpo = new VBox(20);
        cuerpo.setPadding(new Insets(40, 60, 40, 60));

        Label titulo = new Label("Historial de Estudiantes");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titulo.setTextFill(Color.web("#111133"));

        Separator sep = new Separator();

        // Layout: panel izquierdo (lista de estudiantes) | panel derecho (detalle)
        SplitPane splitPane = new SplitPane();
        splitPane.setDividerPositions(0.38);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        // ── Panel izquierdo: lista de estudiantes ─────────────────────────────
        VBox panelIzq = new VBox(12);
        panelIzq.setPadding(new Insets(16));
        panelIzq.setStyle("-fx-background-color:white;");

        Label lblEstudiantes = new Label("Estudiantes");
        lblEstudiantes.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblEstudiantes.setTextFill(Color.web("#111133"));

        TextField buscarEst = new TextField();
        buscarEst.setPromptText("🔍  Buscar estudiante...");
        buscarEst.setPrefHeight(36);
        buscarEst.setStyle(
                "-fx-background-color:#F5F5FF;" +
                        "-fx-background-radius:8;" +
                        "-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:8;" +
                        "-fx-font-size:13px;" +
                        "-fx-padding:0 10 0 10;"
        );

        TableView<EstudianteFila> tablaEst = new TableView<>();
        tablaEst.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(tablaEst, Priority.ALWAYS);
        tablaEst.setStyle(
                "-fx-background-color:white;" +
                        "-fx-border-color:#EEEEEE;" +
                        "-fx-font-size:13px;"
        );

        TableColumn<EstudianteFila, String> cNombre = new TableColumn<>("Estudiante");
        cNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        cNombre.setPrefWidth(200);

        TableColumn<EstudianteFila, String> cGrado = new TableColumn<>("Grado");
        cGrado.setCellValueFactory(new PropertyValueFactory<>("grado"));
        cGrado.setPrefWidth(80);

        TableColumn<EstudianteFila, Integer> cTotal = new TableColumn<>("Faltas");
        cTotal.setCellValueFactory(new PropertyValueFactory<>("totalFaltas"));
        cTotal.setPrefWidth(70);
        cTotal.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                Label badge = new Label(String.valueOf(v));
                badge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                badge.setTextFill(Color.WHITE);
                badge.setPadding(new Insets(2, 8, 2, 8));
                String color = v == 0 ? "#22BB55" : v < 3 ? "#FF8C00" : "#CC3333";
                badge.setStyle("-fx-background-radius:10;-fx-background-color:" + color + ";");
                setGraphic(badge); setAlignment(Pos.CENTER);
            }
        });

        tablaEst.getColumns().addAll(cNombre, cGrado, cTotal);

        // Spinner de carga para la tabla de estudiantes
        ProgressIndicator cargandoEst = new ProgressIndicator();
        cargandoEst.setMaxSize(40, 40);
        tablaEst.setPlaceholder(cargandoEst);

        panelIzq.getChildren().addAll(lblEstudiantes, buscarEst, tablaEst);

        // ── Panel derecho: detalle de observaciones ───────────────────────────
        VBox panelDer = new VBox(14);
        panelDer.setPadding(new Insets(16));
        panelDer.setStyle("-fx-background-color:white;");

        Label lblDetalle = new Label("Selecciona un estudiante para ver su historial");
        lblDetalle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblDetalle.setTextFill(Color.web("#111133"));

        // Resumen tarjetas
        HBox tarjetas = new HBox(16);
        Label cardTotal  = tarjeta("Total", "0", "#0000CC");
        Label cardAcad   = tarjeta("Académicas", "0", "#1E90FF");
        Label cardDisc   = tarjeta("Disciplinarias", "0", "#FF4500");
        Label cardAnul   = tarjeta("Anuladas", "0", "#888888");
        tarjetas.getChildren().addAll(cardTotal, cardAcad, cardDisc, cardAnul);

        // Tabla de observaciones
        TableView<ObservacionFila> tablaObs = new TableView<>();
        tablaObs.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(tablaObs, Priority.ALWAYS);
        tablaObs.setStyle("-fx-background-color:white;-fx-border-color:#EEEEEE;-fx-font-size:13px;");
        tablaObs.setPlaceholder(new Label("No hay observaciones para este estudiante."));

        TableColumn<ObservacionFila, String> oFecha  = new TableColumn<>("Fecha");
        oFecha.setCellValueFactory(new PropertyValueFactory<>("fecha")); oFecha.setPrefWidth(110);

        TableColumn<ObservacionFila, String> oTipo = new TableColumn<>("Tipo");
        oTipo.setCellValueFactory(new PropertyValueFactory<>("tipo")); oTipo.setPrefWidth(130);
        oTipo.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                String color = v.contains("ACAD") ? "#1E90FF" : "#FF4500";
                Label b = new Label(v);
                b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                b.setTextFill(Color.WHITE);
                b.setPadding(new Insets(2, 8, 2, 8));
                b.setStyle("-fx-background-radius:8;-fx-background-color:" + color + ";");
                setGraphic(b); setAlignment(Pos.CENTER);
            }
        });

        TableColumn<ObservacionFila, String> oDesc    = new TableColumn<>("Descripción");
        oDesc.setCellValueFactory(new PropertyValueFactory<>("descripcion")); oDesc.setPrefWidth(320);

        TableColumn<ObservacionFila, String> oSeveridad = new TableColumn<>("Severidad");
        oSeveridad.setCellValueFactory(new PropertyValueFactory<>("severidad")); oSeveridad.setPrefWidth(110);

        TableColumn<ObservacionFila, String> oDocente = new TableColumn<>("Docente");
        oDocente.setCellValueFactory(new PropertyValueFactory<>("docente")); oDocente.setPrefWidth(180);

        TableColumn<ObservacionFila, String> oDetalle = new TableColumn<>("Detalle");
        oDetalle.setCellValueFactory(new PropertyValueFactory<>("detalle")); oDetalle.setPrefWidth(180);

        TableColumn<ObservacionFila, String> oEstado  = new TableColumn<>("Estado");
        oEstado.setCellValueFactory(new PropertyValueFactory<>("estado")); oEstado.setPrefWidth(100);
        oEstado.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                Label b = new Label(v);
                b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                b.setTextFill(Color.WHITE);
                b.setPadding(new Insets(2, 8, 2, 8));
                b.setStyle("-fx-background-radius:8;-fx-background-color:" +
                        (v.equals("ACTIVA") ? "#22BB55" : "#888888") + ";");
                setGraphic(b); setAlignment(Pos.CENTER);
            }
        });

        tablaObs.getColumns().addAll(oFecha, oTipo, oDesc, oSeveridad, oDocente, oDetalle, oEstado);

        panelDer.getChildren().addAll(lblDetalle, tarjetas, tablaObs);

        splitPane.getItems().addAll(panelIzq, panelDer);

        // ── Cargar estudiantes en hilo separado ───────────────────────────────
        ObservableList<EstudianteFila> todosEst = FXCollections.observableArrayList();

        Task<List<EstudianteFila>> taskEst = new Task<>() {
            @Override
            protected List<EstudianteFila> call() throws Exception {
                // 1 sola query para todos los conteos (antes: 1 query por estudiante → N+1)
                java.util.Map<String, Integer> conteos = obsCtrl.contarFaltasPorEstudiante();

                List<EstudianteFila> resultado = new ArrayList<>();
                List<Usuario> lista = usuCtrl.listarUsuarios();
                for (Usuario u : lista) {
                    if (u instanceof Estudiante e) {
                        int faltas = conteos.getOrDefault(e.getId(), 0);
                        resultado.add(new EstudianteFila(e.getId(), e.getNombreCompleto(),
                                e.getGrado(), e.getCodigoEstudiantil(), faltas));
                    }
                }
                return resultado;
            }
        };

        taskEst.setOnSucceeded(e -> {
            todosEst.setAll(taskEst.getValue());
            tablaEst.setItems(todosEst);
            tablaEst.setPlaceholder(new Label("No hay estudiantes registrados."));
        });

        taskEst.setOnFailed(e -> {
            tablaEst.setPlaceholder(new Label("Error al cargar estudiantes."));
            mostrarError("Error al cargar estudiantes:\n" + taskEst.getException().getMessage());
        });

        new Thread(taskEst).start();

        // Búsqueda
        buscarEst.textProperty().addListener((o, ov, nv) -> {
            String t = nv.toLowerCase();
            ObservableList<EstudianteFila> fil = FXCollections.observableArrayList();
            for (EstudianteFila f : todosEst)
                if (t.isBlank() || f.getNombre().toLowerCase().contains(t)) fil.add(f);
            tablaEst.setItems(fil);
        });

        // ── Selección: cargar detalle en hilo separado ────────────────────────
        tablaEst.getSelectionModel().selectedItemProperty().addListener((obs, ov, sel) -> {
            if (sel == null) return;

            lblDetalle.setText("Historial de: " + sel.getNombre() +
                    "  |  Grado: " + sel.getGrado() +
                    "  |  Código: " + sel.getCodigo());

            // Mostrar spinner mientras carga
            tablaObs.setPlaceholder(new ProgressIndicator());
            tablaObs.setItems(FXCollections.observableArrayList());

            Task<List<Observacion>> taskObs = new Task<>() {
                @Override
                protected List<Observacion> call() throws Exception {
                    return obsCtrl.consultarHistorialEstudiante(sel.getId());
                }
            };

            taskObs.setOnSucceeded(e -> {
                List<Observacion> lista = taskObs.getValue();
                ObservableList<ObservacionFila> filas = FXCollections.observableArrayList();
                long acad = 0, disc = 0, anul = 0;

                for (Observacion ob : lista) {
                    filas.add(new ObservacionFila(
                            ob.getFecha().toString(),
                            ob.getResumenTipo(),
                            ob.getDescripcion(),
                            ob.getSeveridad().name(),
                            ob.getDocente().getNombreCompleto(),
                            ob.getDetalleEspecifico(),
                            ob.getEstado().name()
                    ));
                    if (ob.getResumenTipo().equals("ACADEMICA")) acad++;
                    else disc++;
                    if (ob.getEstado() == EstadoObservacion.ANULADA) anul++;
                }

                tablaObs.setItems(filas);
                tablaObs.setPlaceholder(new Label("No hay observaciones para este estudiante."));
                actualizarTarjeta(cardTotal,  "Total",          String.valueOf(filas.size()), "#0000CC");
                actualizarTarjeta(cardAcad,   "Académicas",     String.valueOf(acad),         "#1E90FF");
                actualizarTarjeta(cardDisc,   "Disciplinarias", String.valueOf(disc),         "#FF4500");
                actualizarTarjeta(cardAnul,   "Anuladas",       String.valueOf(anul),         "#888888");
            });

            taskObs.setOnFailed(e -> {
                tablaObs.setPlaceholder(new Label("Error al cargar historial."));
                mostrarError("Error al cargar historial:\n" + taskObs.getException().getMessage());
            });

            new Thread(taskObs).start();
        });

        cuerpo.getChildren().addAll(titulo, sep, splitPane);
        root.setCenter(cuerpo);

        // Animación
        cuerpo.setOpacity(0); cuerpo.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(500), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        Scene scene = new Scene(root, W, H);
        stage.setScene(scene);
        stage.setTitle("EduObservador — Historial de Estudiantes");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static Label tarjeta(String titulo, String valor, String color) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10, 20, 10, 20));
        box.setStyle("-fx-background-color:" + color + ";-fx-background-radius:10;");
        Label lv = new Label(valor);
        lv.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        lv.setTextFill(Color.WHITE);
        Label lt = new Label(titulo);
        lt.setFont(Font.font("Segoe UI", 12));
        lt.setTextFill(Color.web("#DDDDFF"));
        box.getChildren().addAll(lv, lt);
        Label wrapper = new Label();
        wrapper.setGraphic(box);
        return wrapper;
    }

    private static void actualizarTarjeta(Label wrapper, String titulo, String valor, String color) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10, 20, 10, 20));
        box.setStyle("-fx-background-color:" + color + ";-fx-background-radius:10;");
        Label lv = new Label(valor);
        lv.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        lv.setTextFill(Color.WHITE);
        Label lt = new Label(titulo);
        lt.setFont(Font.font("Segoe UI", 12));
        lt.setTextFill(Color.web("#DDDDFF"));
        box.getChildren().addAll(lv, lt);
        wrapper.setGraphic(box);
    }

    private static void centrar(Stage s) {
        javafx.geometry.Rectangle2D p = Screen.getPrimary().getBounds();
        s.setX((p.getWidth() - W) / 2); s.setY((p.getHeight() - H) / 2);
    }

    private static void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    // ── DTOs ──────────────────────────────────────────────────────────────────
    public static class EstudianteFila {
        private final javafx.beans.property.SimpleStringProperty id, nombre, grado, codigo;
        private final javafx.beans.property.SimpleIntegerProperty totalFaltas;
        public EstudianteFila(String id, String nombre, String grado, String codigo, int faltas) {
            this.id = new javafx.beans.property.SimpleStringProperty(id);
            this.nombre = new javafx.beans.property.SimpleStringProperty(nombre);
            this.grado  = new javafx.beans.property.SimpleStringProperty(grado);
            this.codigo = new javafx.beans.property.SimpleStringProperty(codigo);
            this.totalFaltas = new javafx.beans.property.SimpleIntegerProperty(faltas);
        }
        public String getId()     { return id.get(); }
        public String getNombre() { return nombre.get(); }
        public String getGrado()  { return grado.get(); }
        public String getCodigo() { return codigo.get(); }
        public int    getTotalFaltas() { return totalFaltas.get(); }
        public javafx.beans.property.SimpleStringProperty  nombreProperty()     { return nombre; }
        public javafx.beans.property.SimpleStringProperty  gradoProperty()      { return grado; }
        public javafx.beans.property.SimpleIntegerProperty totalFaltasProperty(){ return totalFaltas; }
    }

    public static class ObservacionFila {
        private final javafx.beans.property.SimpleStringProperty
                fecha, tipo, descripcion, severidad, docente, detalle, estado;
        public ObservacionFila(String fecha, String tipo, String descripcion,
                               String severidad, String docente, String detalle, String estado) {
            this.fecha       = new javafx.beans.property.SimpleStringProperty(fecha);
            this.tipo        = new javafx.beans.property.SimpleStringProperty(tipo);
            this.descripcion = new javafx.beans.property.SimpleStringProperty(descripcion);
            this.severidad   = new javafx.beans.property.SimpleStringProperty(severidad);
            this.docente     = new javafx.beans.property.SimpleStringProperty(docente);
            this.detalle     = new javafx.beans.property.SimpleStringProperty(detalle);
            this.estado      = new javafx.beans.property.SimpleStringProperty(estado);
        }
        public String getFecha()       { return fecha.get(); }
        public String getTipo()        { return tipo.get(); }
        public String getDescripcion() { return descripcion.get(); }
        public String getSeveridad()   { return severidad.get(); }
        public String getDocente()     { return docente.get(); }
        public String getDetalle()     { return detalle.get(); }
        public String getEstado()      { return estado.get(); }

        public javafx.beans.property.SimpleStringProperty fechaProperty()       { return fecha; }
        public javafx.beans.property.SimpleStringProperty tipoProperty()        { return tipo; }
        public javafx.beans.property.SimpleStringProperty descripcionProperty() { return descripcion; }
        public javafx.beans.property.SimpleStringProperty severidadProperty()   { return severidad; }
        public javafx.beans.property.SimpleStringProperty docenteProperty()     { return docente; }
        public javafx.beans.property.SimpleStringProperty detalleProperty()     { return detalle; }
        public javafx.beans.property.SimpleStringProperty estadoProperty()      { return estado; }
    }
}