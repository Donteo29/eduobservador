package view.Estudiante;

import controller.ObservacionController;
import controller.UsuarioController;
import javafx.animation.*;
import javafx.collections.*;
import javafx.concurrent.Task;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.geometry.Side;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import model.*;
import view.LoginView;

import java.util.List;

/**
 * Hoja de Vida propia del Estudiante — EduObservador
 * RF7 – El estudiante consulta ÚNICAMENTE sus propias observaciones.
 *        No tiene acceso a información de otros estudiantes.
 */
public class EstudianteHojaVidaView {

    private static final String GRIS_FONDO = "#F0F0F0";
    private static final String MORADO_NAV = "#6A1AAA";
    private static final double W          = 1950;
    private static final double H          = 1090;

    @SuppressWarnings("unchecked")
    public static void mostrar(Stage stage, Usuario usuario,
                               UsuarioController usuCtrl,
                               ObservacionController obsCtrl) {

        if (!(usuario instanceof Estudiante)) {
            new Alert(Alert.AlertType.ERROR, "Solo los estudiantes pueden acceder a esta vista.").showAndWait();
            return;
        }
        Estudiante estudiante = (Estudiante) usuario;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + GRIS_FONDO + ";");
        root.setTop(buildNavbar(estudiante, stage, usuario, usuCtrl, obsCtrl));

        VBox cuerpo = new VBox(20);
        cuerpo.setPadding(new Insets(40, 60, 40, 60));

        Label titulo = new Label("Mi Hoja de Vida");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titulo.setTextFill(Color.web("#111133"));

        Separator sep = new Separator();

        // ── Tarjeta de resumen del perfil ─────────────────────────────────────
        HBox perfilCard = buildPerfilCard(estudiante);

        // ── Tarjetas de estadísticas ──────────────────────────────────────────
        Label cardTotal = tarjeta("Total",          "—", "#0000CC");
        Label cardAcad  = tarjeta("Académicas",     "—", "#1E90FF");
        Label cardDisc  = tarjeta("Disciplinarias", "—", "#FF4500");
        Label cardAnul  = tarjeta("Anuladas",       "—", "#888888");

        HBox tarjetas = new HBox(16, cardTotal, cardAcad, cardDisc, cardAnul);
        tarjetas.setAlignment(Pos.CENTER_LEFT);

        // ── Filtros ───────────────────────────────────────────────────────────
        HBox barraFiltros = new HBox(12);
        barraFiltros.setAlignment(Pos.CENTER_LEFT);

        TextField buscador = new TextField();
        buscador.setPromptText("🔍  Buscar en descripción o detalle...");
        buscador.setPrefWidth(340);
        buscador.setPrefHeight(38);
        buscador.setStyle(
                "-fx-background-color:white;-fx-background-radius:8;" +
                        "-fx-border-color:#CCCCEE;-fx-border-radius:8;" +
                        "-fx-font-size:14px;-fx-padding:0 12 0 12;"
        );

        ComboBox<String> filtroTipo = new ComboBox<>();
        filtroTipo.getItems().addAll("Todos", "ACADEMICA", "DISCIPLINARIA");
        filtroTipo.setValue("Todos");
        filtroTipo.setPrefHeight(38);
        filtroTipo.setStyle("-fx-font-size:13px;");

        ComboBox<String> filtroSev = new ComboBox<>();
        filtroSev.getItems().addAll("Todas", "LEVE", "GRAVE", "GRAVISIMA");
        filtroSev.setValue("Todas");
        filtroSev.setPrefHeight(38);
        filtroSev.setStyle("-fx-font-size:13px;");

        ComboBox<String> filtroEstado = new ComboBox<>();
        filtroEstado.getItems().addAll("Todos", "ACTIVA", "ANULADA");
        filtroEstado.setValue("Todos");
        filtroEstado.setPrefHeight(38);
        filtroEstado.setStyle("-fx-font-size:13px;");

        Label lblContador = new Label();
        lblContador.setFont(Font.font("Segoe UI", 13));
        lblContador.setTextFill(Color.web("#555577"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        barraFiltros.getChildren().addAll(buscador, filtroTipo, filtroSev, filtroEstado, spacer, lblContador);

        // ── Tabla de observaciones propias ────────────────────────────────────
        TableView<ObsFila> tablaObs = new TableView<>();
        tablaObs.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(tablaObs, Priority.ALWAYS);
        tablaObs.setStyle(
                "-fx-background-color:white;-fx-background-radius:12;" +
                        "-fx-border-color:#DDDDEE;-fx-border-radius:12;"
        );
        tablaObs.setPlaceholder(new ProgressIndicator());

        TableColumn<ObsFila, String> cFecha = col("Fecha",       "fecha",       110);
        TableColumn<ObsFila, String> cDesc  = col("Descripción", "descripcion", 300);
        TableColumn<ObsFila, String> cDoc   = col("Docente",     "docente",     200);
        TableColumn<ObsFila, String> cDet   = col("Detalle",     "detalle",     180);

        TableColumn<ObsFila, String> cTipo = new TableColumn<>("Tipo");
        cTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        cTipo.setPrefWidth(130);
        cTipo.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = item.equals("ACADEMICA") ? "#1E90FF" : "#FF6A00";
                setGraphic(badge(item, color)); setAlignment(Pos.CENTER);
            }
        });

        TableColumn<ObsFila, String> cSev = new TableColumn<>("Severidad");
        cSev.setCellValueFactory(new PropertyValueFactory<>("severidad"));
        cSev.setPrefWidth(115);
        cSev.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = switch (item) {
                    case "LEVE"      -> "#22BB55";
                    case "GRAVE"     -> "#FF8C00";
                    case "GRAVISIMA" -> "#CC2222";
                    default          -> "#888888";
                };
                setGraphic(badge(item, color)); setAlignment(Pos.CENTER);
            }
        });

        TableColumn<ObsFila, String> cEst = new TableColumn<>("Estado");
        cEst.setCellValueFactory(new PropertyValueFactory<>("estado"));
        cEst.setPrefWidth(100);
        cEst.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = item.equals("ACTIVA") ? "#22BB55" : "#888888";
                setGraphic(badge(item, color)); setAlignment(Pos.CENTER);
            }
        });

        tablaObs.getColumns().addAll(cFecha, cTipo, cSev, cDesc, cDoc, cDet, cEst);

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

        // ── Cargar observaciones propias del estudiante (RF7) ─────────────────
        ObservableList<ObsFila> todas = FXCollections.observableArrayList();

        Task<List<Observacion>> task = new Task<>() {
            @Override
            protected List<Observacion> call() throws Exception {
                // RF7: se consulta SOLO el historial del estudiante autenticado
                return obsCtrl.consultarHistorialEstudiante(estudiante.getId());
            }
        };

        task.setOnSucceeded(e -> {
            List<Observacion> lista = task.getValue();
            long acad = 0, disc = 0, anul = 0;
            for (Observacion ob : lista) {
                todas.add(new ObsFila(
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
            tablaObs.setItems(todas);
            tablaObs.setPlaceholder(new Label("No tienes observaciones registradas."));
            lblContador.setText("Total: " + todas.size());
            actualizarTarjeta(cardTotal, "Total",          String.valueOf(todas.size()), "#0000CC");
            actualizarTarjeta(cardAcad,  "Académicas",     String.valueOf(acad),         "#1E90FF");
            actualizarTarjeta(cardDisc,  "Disciplinarias", String.valueOf(disc),         "#FF4500");
            actualizarTarjeta(cardAnul,  "Anuladas",       String.valueOf(anul),         "#888888");
        });

        task.setOnFailed(e -> {
            tablaObs.setPlaceholder(new Label("Error al cargar tu historial."));
        });

        new Thread(task).start();

        // ── Filtrado dinámico ─────────────────────────────────────────────────
        Runnable aplicarFiltro = () -> {
            String texto  = buscador.getText().toLowerCase();
            String tipo   = filtroTipo.getValue();
            String sev    = filtroSev.getValue();
            String estado = filtroEstado.getValue();

            ObservableList<ObsFila> filtrada = FXCollections.observableArrayList();
            for (ObsFila f : todas) {
                boolean okTex = texto.isBlank() ||
                        f.getDescripcion().toLowerCase().contains(texto) ||
                        f.getDetalle().toLowerCase().contains(texto);
                boolean okTipo  = tipo.equals("Todos")   || f.getTipo().equals(tipo);
                boolean okSev   = sev.equals("Todas")    || f.getSeveridad().equals(sev);
                boolean okEst   = estado.equals("Todos") || f.getEstado().equals(estado);
                if (okTex && okTipo && okSev && okEst) filtrada.add(f);
            }
            tablaObs.setItems(filtrada);
            lblContador.setText("Mostrando: " + filtrada.size() + " / " + todas.size());
        };

        buscador.textProperty().addListener((o, ov, nv) -> aplicarFiltro.run());
        filtroTipo.valueProperty().addListener((o, ov, nv) -> aplicarFiltro.run());
        filtroSev.valueProperty().addListener((o, ov, nv) -> aplicarFiltro.run());
        filtroEstado.valueProperty().addListener((o, ov, nv) -> aplicarFiltro.run());

        cuerpo.getChildren().addAll(titulo, sep, perfilCard, tarjetas, barraFiltros, tablaObs);
        root.setCenter(cuerpo);

        // Animación entrada
        cuerpo.setOpacity(0); cuerpo.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(500), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("EduObservador — Mi Hoja de Vida");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    // ── Navbar del estudiante ─────────────────────────────────────────────────
    private static HBox buildNavbar(Estudiante estudiante, Stage stage,
                                    Usuario usuario, UsuarioController usuCtrl,
                                    ObservacionController obsCtrl) {
        HBox nav = new HBox(0);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPrefHeight(56);
        nav.setStyle("-fx-background-color:" + MORADO_NAV + ";");
        nav.setPadding(new Insets(0, 24, 0, 16));

        ImageView logo = loadImg("LogoEduObs.png", 36, 36, true);
        Label appName = new Label(" EduObservador");
        appName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        appName.setTextFill(Color.WHITE);

        Region spacerLeft = new Region();
        HBox.setHgrow(spacerLeft, Priority.ALWAYS);

        Label navInicio = navItem("Inicio", false);
        Label navHoja   = navItem("Mi Hoja de Vida", true);  // activo

        navInicio.setOnMouseClicked(e -> EstudianteViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl));
        navHoja.setOnMouseClicked(e   -> EstudianteHojaVidaView.mostrar(stage, usuario, usuCtrl, obsCtrl));

        Region spacerRight = new Region();
        spacerRight.setPrefWidth(24);

        double fotoR = 18, bordeW = 2.5;
        Circle fondoBlanco = new Circle(fotoR + bordeW); fondoBlanco.setFill(Color.WHITE);
        ImageView foto = loadImg("", fotoR * 2, fotoR * 2, false);
        Circle clipFoto = new Circle(fotoR, fotoR, fotoR); foto.setClip(clipFoto);
        Circle borde = new Circle(fotoR + bordeW);
        borde.setFill(Color.TRANSPARENT); borde.setStroke(Color.WHITE); borde.setStrokeWidth(bordeW);
        StackPane fotoConBorde = new StackPane(fondoBlanco, foto, borde);
        fotoConBorde.setPrefSize((fotoR + bordeW) * 2, (fotoR + bordeW) * 2);

        Label lblNombre = new Label(estudiante.getNombreCompleto());
        lblNombre.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblNombre.setTextFill(Color.WHITE);

        ImageView flecha = loadImg("flecha al lado de la foto.png", 16, 16, true);

        HBox perfilBox = new HBox(8, fotoConBorde, lblNombre, flecha);
        perfilBox.setAlignment(Pos.CENTER);
        perfilBox.setCursor(javafx.scene.Cursor.HAND);

        ContextMenu menu = new ContextMenu();
        MenuItem itemCerrar = new MenuItem("Cerrar sesión");
        itemCerrar.setOnAction(ev -> LoginView.mostrar(stage));
        menu.getItems().add(itemCerrar);
        perfilBox.setOnMouseClicked(e -> menu.show(perfilBox, Side.BOTTOM, 0, 0));

        nav.getChildren().addAll(logo, appName, spacerLeft, navInicio, navHoja, spacerRight, perfilBox);
        return nav;
    }

    // ── Tarjeta de perfil ─────────────────────────────────────────────────────
    private static HBox buildPerfilCard(Estudiante est) {
        HBox card = new HBox(20);
        card.setPadding(new Insets(16, 24, 16, 24));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(700);
        card.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 3);"
        );

        Label icono = new Label("🎓");
        icono.setFont(Font.font(36));

        VBox datos = new VBox(4);
        Label lblNombre = new Label(est.getNombreCompleto());
        lblNombre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblNombre.setTextFill(Color.web("#111133"));

        Label lblDatos = new Label(
                "ID: " + est.getId()
                        + "   |   Grado: " + est.getGrado()
                        + "   |   Código: " + est.getCodigoEstudiantil()
                        + "   |   Correo: " + est.getCorreo()
        );
        lblDatos.setFont(Font.font("Segoe UI", 13));
        lblDatos.setTextFill(Color.web("#555577"));

        datos.getChildren().addAll(lblNombre, lblDatos);
        card.getChildren().addAll(icono, datos);
        return card;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static Label navItem(String texto, boolean activo) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        lbl.setTextFill(Color.WHITE);
        lbl.setPadding(new Insets(0, 18, 0, 18));
        lbl.setCursor(javafx.scene.Cursor.HAND);
        if (activo) lbl.setUnderline(true);
        lbl.setOnMouseEntered(e -> lbl.setOpacity(0.75));
        lbl.setOnMouseExited(e  -> lbl.setOpacity(1.0));
        return lbl;
    }

    @SuppressWarnings("unchecked")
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

    private static ImageView loadImg(String name, double w, double h, boolean ratio) {
        ImageView iv = new ImageView();
        try {
            var url = EstudianteHojaVidaView.class.getResource("/" + name);
            if (url == null) url = EstudianteHojaVidaView.class.getClassLoader().getResource(name);
            if (url != null) iv.setImage(new Image(url.toExternalForm()));
        } catch (Exception ignored) {}
        iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(ratio);
        return iv;
    }

    private static void centrar(Stage s) {
        javafx.geometry.Rectangle2D p = Screen.getPrimary().getBounds();
        s.setX((p.getWidth() - W) / 2); s.setY((p.getHeight() - H) / 2);
    }

    // ── DTO de fila ───────────────────────────────────────────────────────────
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
