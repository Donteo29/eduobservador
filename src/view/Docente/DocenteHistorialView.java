package view.Docente;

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
 * Vista Historial de Estudiante para Docente — EduObservador
 * RF6 – El docente puede consultar el historial completo de observaciones de cualquier estudiante.
 * Idéntico en estructura al HistorialEstudianteView del coordinador pero con navbar del docente.
 */
public class DocenteHistorialView {

    private static final String GRIS_FONDO = "#F0F0F0";
    private static final String VERDE_NAV  = "#1A7A1A";
    private static final double W          = 1440;
    private static final double H          = 900;

    @SuppressWarnings("unchecked")
    public static void mostrar(Stage stage, Usuario usuario,
                               UsuarioController usuCtrl,
                               ObservacionController obsCtrl) {

        if (!(usuario instanceof Docente)) {
            new Alert(Alert.AlertType.ERROR, "Solo los docentes pueden acceder a esta vista.").showAndWait();
            return;
        }
        Docente docente = (Docente) usuario;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + GRIS_FONDO + ";");
        root.setTop(NavbarHelper.buildGeneric("Historial Estudiante", NavbarHelper.VERDE_NAV, "Docente",
                new NavbarHelper.NavItem[]{
                        new NavbarHelper.NavItem("Inicio",                 () -> DocenteViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                        new NavbarHelper.NavItem("Registrar Observación",  () -> DocenteObservacionesView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                        new NavbarHelper.NavItem("Historial Estudiante",   () -> DocenteHistorialView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                },
                docente.getNombreCompleto(), "usuario.png", stage));

        VBox cuerpo = new VBox(20);
        cuerpo.setPadding(new Insets(40, 60, 40, 60));

        Label titulo = new Label("Historial de Estudiantes");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titulo.setTextFill(Color.web("#111133"));

        Label lblSub = new Label("RF6 — Consulta el registro de observaciones de cualquier estudiante");
        lblSub.setFont(Font.font("Segoe UI", 13));
        lblSub.setTextFill(Color.web("#555577"));

        Separator sep = new Separator();

        // ── SplitPane: lista izq | detalle der ───────────────────────────────
        SplitPane splitPane = new SplitPane();
        splitPane.setDividerPositions(0.36);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        // ─ Panel izquierdo: lista de estudiantes ─────────────────────────────
        VBox panelIzq = new VBox(12);
        panelIzq.setPadding(new Insets(16));
        panelIzq.setStyle("-fx-background-color:white;");

        Label lblTituloEst = new Label("Estudiantes");
        lblTituloEst.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblTituloEst.setTextFill(Color.web("#111133"));

        TextField buscarEst = new TextField();
        buscarEst.setPromptText("🔍  Buscar estudiante...");
        buscarEst.setPrefHeight(36);
        buscarEst.setStyle(
                "-fx-background-color:#F5F5FF;" +
                        "-fx-background-radius:8;-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:8;-fx-font-size:13px;-fx-padding:0 10 0 10;"
        );

        TableView<EstFila> tablaEst = new TableView<>();
        tablaEst.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(tablaEst, Priority.ALWAYS);
        tablaEst.setStyle(
                "-fx-background-color:white;-fx-border-color:#EEEEEE;-fx-font-size:13px;"
        );

        TableColumn<EstFila, String> cNombre = new TableColumn<>("Estudiante");
        cNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        cNombre.setPrefWidth(200);

        TableColumn<EstFila, String> cGrado = new TableColumn<>("Grado");
        cGrado.setCellValueFactory(new PropertyValueFactory<>("grado"));
        cGrado.setPrefWidth(70);

        TableColumn<EstFila, Integer> cFaltas = new TableColumn<>("Faltas");
        cFaltas.setCellValueFactory(new PropertyValueFactory<>("totalFaltas"));
        cFaltas.setPrefWidth(70);
        cFaltas.setCellFactory(tc -> new TableCell<>() {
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

        tablaEst.getColumns().addAll(cNombre, cGrado, cFaltas);
        tablaEst.setPlaceholder(new ProgressIndicator());

        ObservableList<EstFila> todosEst = FXCollections.observableArrayList();

        panelIzq.getChildren().addAll(lblTituloEst, buscarEst, tablaEst);

        // ─ Panel derecho: detalle del estudiante seleccionado ─────────────────
        VBox panelDer = new VBox(16);
        panelDer.setPadding(new Insets(20));
        panelDer.setStyle("-fx-background-color:#FAFAFE;");

        Label lblDetalle = new Label("Selecciona un estudiante para ver su historial");
        lblDetalle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        lblDetalle.setTextFill(Color.web("#333355"));
        lblDetalle.setWrapText(true);

        // Tarjetas resumen
        Label cardTotal = tarjeta("Total",          "—", "#0000CC");
        Label cardAcad  = tarjeta("Académicas",     "—", "#1E90FF");
        Label cardDisc  = tarjeta("Disciplinarias", "—", "#FF4500");
        Label cardAnul  = tarjeta("Anuladas",       "—", "#888888");

        HBox tarjetas = new HBox(16, cardTotal, cardAcad, cardDisc, cardAnul);
        tarjetas.setAlignment(Pos.CENTER_LEFT);

        // Tabla de observaciones del estudiante
        TableView<ObsFila> tablaObs = new TableView<>();
        tablaObs.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(tablaObs, Priority.ALWAYS);
        tablaObs.setStyle(
                "-fx-background-color:white;-fx-background-radius:10;" +
                        "-fx-border-color:#DDDDEE;-fx-border-radius:10;"
        );
        tablaObs.setPlaceholder(new Label("Selecciona un estudiante."));

        TableColumn<ObsFila, String> oFecha = col("Fecha",       "fecha",       100);
        TableColumn<ObsFila, String> oDesc  = col("Descripción", "descripcion", 280);
        TableColumn<ObsFila, String> oDoc   = col("Docente",     "docente",     180);
        TableColumn<ObsFila, String> oDet   = col("Detalle",     "detalle",     160);

        TableColumn<ObsFila, String> oTipo = new TableColumn<>("Tipo");
        oTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        oTipo.setPrefWidth(120);
        oTipo.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = item.equals("ACADEMICA") ? "#1E90FF" : "#FF6A00";
                Label b = badge(item, color); setGraphic(b); setAlignment(Pos.CENTER);
            }
        });

        TableColumn<ObsFila, String> oSev = new TableColumn<>("Severidad");
        oSev.setCellValueFactory(new PropertyValueFactory<>("severidad"));
        oSev.setPrefWidth(110);
        oSev.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = switch (item) {
                    case "LEVE"      -> "#22BB55";
                    case "GRAVE"     -> "#FF8C00";
                    case "GRAVISIMA" -> "#CC2222";
                    default          -> "#888888";
                };
                Label b = badge(item, color); setGraphic(b); setAlignment(Pos.CENTER);
            }
        });

        TableColumn<ObsFila, String> oEst = new TableColumn<>("Estado");
        oEst.setCellValueFactory(new PropertyValueFactory<>("estado"));
        oEst.setPrefWidth(100);
        oEst.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = item.equals("ACTIVA") ? "#22BB55" : "#888888";
                Label b = badge(item, color); setGraphic(b); setAlignment(Pos.CENTER);
            }
        });

        tablaObs.getColumns().addAll(oFecha, oTipo, oSev, oDesc, oDoc, oDet, oEst);

        // Filas alternadas
        tablaObs.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(ObsFila item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setStyle(""); return; }
                setStyle(getIndex() % 2 == 0
                        ? "-fx-background-color:#FAFAFF;"
                        : "-fx-background-color:#F0F0FA;");
            }
        });

        panelDer.getChildren().addAll(lblDetalle, tarjetas, tablaObs);
        VBox.setVgrow(tablaObs, Priority.ALWAYS);

        splitPane.getItems().addAll(panelIzq, panelDer);

        // ── Cargar estudiantes en hilo separado ───────────────────────────────
        Task<List<EstFila>> taskEst = new Task<>() {
            @Override
            protected List<EstFila> call() throws Exception {
                var conteos = obsCtrl.contarFaltasPorEstudiante();
                List<EstFila> resultado = new ArrayList<>();
                for (Usuario u : usuCtrl.listarUsuarios()) {
                    if (u instanceof Estudiante e) {
                        int faltas = conteos.getOrDefault(e.getId(), 0);
                        resultado.add(new EstFila(e.getId(), e.getNombreCompleto(),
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
        });
        new Thread(taskEst).start();

        // Búsqueda
        buscarEst.textProperty().addListener((o, ov, nv) -> {
            String t = nv.toLowerCase();
            ObservableList<EstFila> fil = FXCollections.observableArrayList();
            for (EstFila f : todosEst)
                if (t.isBlank() || f.getNombre().toLowerCase().contains(t)) fil.add(f);
            tablaEst.setItems(fil);
        });

        // ── Selección: cargar detalle ─────────────────────────────────────────
        tablaEst.getSelectionModel().selectedItemProperty().addListener((obs, ov, sel) -> {
            if (sel == null) return;
            lblDetalle.setText("Historial de: " + sel.getNombre()
                    + "  |  Grado: " + sel.getGrado()
                    + "  |  Código: " + sel.getCodigo());

            tablaObs.setPlaceholder(new ProgressIndicator());
            tablaObs.setItems(FXCollections.observableArrayList());

            Task<List<Observacion>> taskObs = new Task<>() {
                @Override protected List<Observacion> call() throws Exception {
                    return obsCtrl.consultarHistorialEstudiante(sel.getId());
                }
            };

            taskObs.setOnSucceeded(e -> {
                List<Observacion> lista = taskObs.getValue();
                ObservableList<ObsFila> filas = FXCollections.observableArrayList();
                long acad = 0, disc = 0, anul = 0;
                for (Observacion ob : lista) {
                    filas.add(new ObsFila(
                            ob.getFecha().toString(),
                            ob.getResumenTipo(),
                            ob.getDescripcion(),
                            ob.getSeveridad().name(),
                            ob.getDocente().getNombreCompleto(),
                            ob.getDetalleEspecifico(),
                            ob.getEstado().name()
                    ));
                    if (ob.getResumenTipo().equals("ACADEMICA")) acad++; else disc++;
                    if (ob.getEstado() == EstadoObservacion.ANULADA) anul++;
                }
                tablaObs.setItems(filas);
                tablaObs.setPlaceholder(new Label("No hay observaciones para este estudiante."));
                actualizarTarjeta(cardTotal, "Total",          String.valueOf(filas.size()), "#0000CC");
                actualizarTarjeta(cardAcad,  "Académicas",     String.valueOf(acad),         "#1E90FF");
                actualizarTarjeta(cardDisc,  "Disciplinarias", String.valueOf(disc),         "#FF4500");
                actualizarTarjeta(cardAnul,  "Anuladas",       String.valueOf(anul),         "#888888");
            });

            taskObs.setOnFailed(e ->
                    tablaObs.setPlaceholder(new Label("Error al cargar historial.")));

            new Thread(taskObs).start();
        });

        cuerpo.getChildren().addAll(titulo, lblSub, sep, splitPane);
        root.setCenter(cuerpo);

        // Animación
        cuerpo.setOpacity(0); cuerpo.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(500), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("EduObservador — Historial de Estudiantes");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static <T> TableColumn<ObsFila, T> col(String titulo, String prop, double w) {
        TableColumn<ObsFila, T> c = new TableColumn<>(titulo);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }

    private static Label badge(String texto, String color) {
        Label b = new Label(texto);
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        b.setTextFill(Color.WHITE);
        b.setPadding(new Insets(3, 8, 3, 8));
        b.setStyle("-fx-background-radius:8;-fx-background-color:" + color + ";");
        return b;
    }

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
        Label wrapper = new Label(); wrapper.setGraphic(box);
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

    // ── DTOs ──────────────────────────────────────────────────────────────────
    public static class EstFila {
        private final javafx.beans.property.SimpleStringProperty  id, nombre, grado, codigo;
        private final javafx.beans.property.SimpleIntegerProperty totalFaltas;

        public EstFila(String id, String nombre, String grado, String codigo, int faltas) {
            this.id         = new javafx.beans.property.SimpleStringProperty(id);
            this.nombre     = new javafx.beans.property.SimpleStringProperty(nombre);
            this.grado      = new javafx.beans.property.SimpleStringProperty(grado);
            this.codigo     = new javafx.beans.property.SimpleStringProperty(codigo);
            this.totalFaltas= new javafx.beans.property.SimpleIntegerProperty(faltas);
        }

        public String getId()          { return id.get(); }
        public String getNombre()      { return nombre.get(); }
        public String getGrado()       { return grado.get(); }
        public String getCodigo()      { return codigo.get(); }
        public int    getTotalFaltas() { return totalFaltas.get(); }

        public javafx.beans.property.SimpleStringProperty  nombreProperty()      { return nombre; }
        public javafx.beans.property.SimpleStringProperty  gradoProperty()       { return grado; }
        public javafx.beans.property.SimpleIntegerProperty totalFaltasProperty() { return totalFaltas; }
    }

    public static class ObsFila {
        private final javafx.beans.property.SimpleStringProperty
                fecha, tipo, descripcion, severidad, docente, detalle, estado;

        public ObsFila(String fecha, String tipo, String descripcion,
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
