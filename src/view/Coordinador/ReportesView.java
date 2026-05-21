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

import java.util.List;

/**
 * Vista de Reportes — EduObservador
 * 4 módulos: Reporte General | Faltas Académicas | Faltas Disciplinarias | Faltas Eliminadas
 */
public class ReportesView {

    private static final String GRIS_FONDO = "#F0F0F0";
    private static final double W          = 1440;
    private static final double H          = 900;

    public static void mostrar(Stage stage, Usuario usuario,
                               UsuarioController usuCtrl,
                               ObservacionController obsCtrl) {

        Coordinador coordinador = (Coordinador) usuario;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + GRIS_FONDO + ";");
        root.setTop(NavbarHelper.build("Reportes", coordinador, stage, usuario, usuCtrl, obsCtrl));

        // ── Cuerpo ────────────────────────────────────────────────────────────
        VBox cuerpo = new VBox(20);
        cuerpo.setPadding(new Insets(36, 60, 40, 60));

        Label titulo = new Label("Reportes");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titulo.setTextFill(Color.web("#111133"));

        Separator sep = new Separator();

        // ── Pestañas de módulos ───────────────────────────────────────────────
        HBox pestanas = new HBox(0);
        pestanas.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:12 12 0 0;" +
                        "-fx-border-color:#DDDDEE;" +
                        "-fx-border-radius:12 12 0 0;"
        );

        String[] modulos = {"  Reporte General", "  Faltas Académicas",
                "  Faltas Disciplinarias", "🗑️  Faltas Eliminadas"};
        String[] colores = {"#0000CC", "#1E90FF", "#FF4500", "#888888"};

        StackPane contenedorVistas = new StackPane();
        contenedorVistas.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:0 0 12 12;" +
                        "-fx-border-color:#DDDDEE;" +
                        "-fx-border-width:0 1 1 1;" +
                        "-fx-border-radius:0 0 12 12;"
        );
        VBox.setVgrow(contenedorVistas, Priority.ALWAYS);

        // ── Pantalla de carga ─────────────────────────────────────────────────
        ProgressIndicator loadingSpinner = new ProgressIndicator();
        loadingSpinner.setPrefSize(60, 60);
        Label lblCargando = new Label("Cargando reportes...");
        lblCargando.setFont(Font.font("Segoe UI", 15));
        lblCargando.setTextFill(Color.web("#555577"));
        VBox loadingBox = new VBox(14, loadingSpinner, lblCargando);
        loadingBox.setAlignment(Pos.CENTER);
        contenedorVistas.getChildren().add(loadingBox);

        // ── Botones de pestaña (se crean ya, se activan después de cargar) ────
        Label[] btnPestanas = new Label[modulos.length];
        for (int i = 0; i < modulos.length; i++) {
            Label btn = new Label(modulos[i]);
            btn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
            btn.setPadding(new Insets(14, 28, 14, 28));
            btn.setCursor(javafx.scene.Cursor.HAND);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setDisable(true); // deshabilitado hasta que carguen los datos
            HBox.setHgrow(btn, Priority.ALWAYS);
            if (i == 0) activarPestana(btn, colores[0]);
            else        desactivarPestana(btn);
            btnPestanas[i] = btn;
            pestanas.getChildren().add(btn);
        }

        cuerpo.getChildren().addAll(titulo, sep, pestanas, contenedorVistas);
        root.setCenter(cuerpo);

        // ── Animación de entrada ──────────────────────────────────────────────
        cuerpo.setOpacity(0); cuerpo.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(500), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        Scene scene = new Scene(root, W, H);
        stage.setScene(scene);
        stage.setTitle("EduObservador — Reportes");
        stage.setResizable(false);
        stage.show();
        centrar(stage);

        // ── Carga de datos en hilo de fondo (evita freeze de la UI) ──────────
        Task<List<Observacion>> tareaCargar = new Task<>() {
            @Override
            protected List<Observacion> call() throws Exception {
                return obsCtrl.listarObservaciones();
            }
        };

        tareaCargar.setOnSucceeded(e -> {
            List<Observacion> obs = tareaCargar.getValue();

            // Construir los 4 paneles ya en el hilo de JavaFX con los datos listos
            Node[] paneles = {
                    buildPanelGeneral(obs),
                    buildPanelTabla(obs, "ACADEMICA",     "#1E90FF"),
                    buildPanelTabla(obs, "DISCIPLINARIA", "#FF4500"),
                    buildPanelEliminadas(obs)
            };

            // Mostrar primer panel con fade
            contenedorVistas.getChildren().setAll(paneles[0]);
            paneles[0].setOpacity(0);

            FadeTransition ftInicial = new FadeTransition(Duration.millis(300), paneles[0]);
            ftInicial.setToValue(1);
            ftInicial.play();

            // Activar y conectar botones de pestaña
            for (int i = 0; i < btnPestanas.length; i++) {
                final int idx   = i;
                final String color = colores[idx];
                btnPestanas[i].setDisable(false);
                btnPestanas[i].setOnMouseClicked(ev -> {
                    contenedorVistas.getChildren().setAll(paneles[idx]);
                    paneles[idx].setOpacity(0);
                    FadeTransition ft300 = new FadeTransition(Duration.millis(300), paneles[idx]);
                    ft300.setToValue(1); ft300.play();
                    for (Label b : btnPestanas) desactivarPestana(b);
                    activarPestana(btnPestanas[idx], color);
                });
            }
        });

        tareaCargar.setOnFailed(e -> {
            contenedorVistas.getChildren().clear();
            mostrarError("Error al cargar observaciones:\n" +
                    tareaCargar.getException().getMessage());
        });

        Thread hilo = new Thread(tareaCargar, "hilo-carga-reportes");
        hilo.setDaemon(true);
        hilo.start();
    }

    // ── Panel Reporte General ─────────────────────────────────────────────────
    private static Node buildPanelGeneral(List<Observacion> obs) {
        VBox panel = new VBox(28);
        panel.setPadding(new Insets(32, 40, 32, 40));

        long total = obs.size();
        long acad  = obs.stream().filter(o -> o.getResumenTipo().equals("ACADEMICA")).count();
        long disc  = obs.stream().filter(o -> o.getResumenTipo().equals("DISCIPLINARIA")).count();
        long activ = obs.stream().filter(o -> o.getEstado() == EstadoObservacion.ACTIVA).count();
        long anul  = obs.stream().filter(o -> o.getEstado() == EstadoObservacion.ANULADA).count();

        HBox tarjetas = new HBox(20);
        tarjetas.setAlignment(Pos.CENTER_LEFT);
        tarjetas.getChildren().addAll(
                buildTarjetaStat("Total Observaciones", String.valueOf(total), "#0000CC"),
                buildTarjetaStat("Académicas",           String.valueOf(acad),  "#1E90FF"),
                buildTarjetaStat("Disciplinarias",        String.valueOf(disc),  "#FF4500"),
                buildTarjetaStat("Activas",               String.valueOf(activ), "#22BB55"),
                buildTarjetaStat("Anuladas",              String.valueOf(anul),  "#888888")
        );

        Label lblTabla = new Label("Resumen por Estudiante");
        lblTabla.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblTabla.setTextFill(Color.web("#111133"));

        TableView<ResumenFila> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(tabla, Priority.ALWAYS);
        tabla.setStyle("-fx-background-color:white;-fx-border-color:#EEEEEE;-fx-font-size:13px;");

        TableColumn<ResumenFila, String>  cEst  = col("Estudiante",       "estudiante",     260);
        TableColumn<ResumenFila, String>  cGrad = col("Grado",            "grado",           90);
        TableColumn<ResumenFila, Integer> cTot  = colInt("Total Faltas",  "total",          110);
        TableColumn<ResumenFila, Integer> cAc   = colInt("Académicas",    "academicas",     120);
        TableColumn<ResumenFila, Integer> cDi   = colInt("Disciplinarias","disciplinarias", 140);
        TableColumn<ResumenFila, Integer> cAn   = colInt("Anuladas",      "anuladas",       110);

        cTot.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(String.valueOf(v));
                String color = v == 0 ? "#22BB55" : v < 3 ? "#FF8C00" : "#CC3333";
                setStyle("-fx-text-fill:" + color + ";-fx-font-weight:bold;");
                setAlignment(Pos.CENTER);
            }
        });

        tabla.getColumns().addAll(cEst, cGrad, cTot, cAc, cDi, cAn);

        java.util.Map<String, int[]>      mapa     = new java.util.LinkedHashMap<>();
        java.util.Map<String, String[]>   datoEst  = new java.util.LinkedHashMap<>();
        for (Observacion o : obs) {
            String eid    = o.getEstudiante().getId();
            String enomb  = o.getEstudiante().getNombreCompleto();
            String egrado = o.getEstudiante().getGrado();
            mapa.computeIfAbsent(eid, k -> new int[4]);
            datoEst.put(eid, new String[]{enomb, egrado});
            mapa.get(eid)[0]++;
            if (o.getResumenTipo().equals("ACADEMICA"))     mapa.get(eid)[1]++;
            if (o.getResumenTipo().equals("DISCIPLINARIA")) mapa.get(eid)[2]++;
            if (o.getEstado() == EstadoObservacion.ANULADA) mapa.get(eid)[3]++;
        }
        ObservableList<ResumenFila> filas = FXCollections.observableArrayList();
        mapa.forEach((id, cnt) -> {
            String[] d = datoEst.get(id);
            filas.add(new ResumenFila(d[0], d[1], cnt[0], cnt[1], cnt[2], cnt[3]));
        });
        tabla.setItems(filas);

        panel.getChildren().addAll(tarjetas, new Separator(), lblTabla, tabla);
        return panel;
    }

    // ── Panel tabla filtrado por tipo ─────────────────────────────────────────
    private static Node buildPanelTabla(List<Observacion> todas, String tipo, String colorTipo) {
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(28, 40, 28, 40));

        List<Observacion> filtradas = todas.stream()
                .filter(o -> o.getResumenTipo().equals(tipo)
                        && o.getEstado() == EstadoObservacion.ACTIVA)
                .toList();

        long total = filtradas.size();
        long leve  = filtradas.stream().filter(o -> o.getSeveridad() == Severidad.LEVE).count();
        long media = filtradas.stream().filter(o -> o.getSeveridad() == Severidad.GRAVE).count();
        long grave = filtradas.stream().filter(o -> o.getSeveridad() == Severidad.GRAVISIMA).count();

        HBox tarjetas = new HBox(20);
        tarjetas.getChildren().addAll(
                buildTarjetaStat("Total", String.valueOf(total), colorTipo),
                buildTarjetaStat("Leve",  String.valueOf(leve),  "#22BB55"),
                buildTarjetaStat("Media", String.valueOf(media), "#FF8C00"),
                buildTarjetaStat("Grave", String.valueOf(grave), "#CC3333")
        );

        TextField buscar = new TextField();
        buscar.setPromptText(" Buscar por estudiante o descripción...");
        buscar.setPrefWidth(380); buscar.setPrefHeight(36);
        buscar.setStyle("-fx-background-color:#F5F5FF;-fx-background-radius:8;" +
                "-fx-border-color:#CCCCEE;-fx-border-radius:8;-fx-font-size:13px;-fx-padding:0 10 0 10;");

        TableView<ObsFilaReporte> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(tabla, Priority.ALWAYS);
        tabla.setStyle("-fx-background-color:white;-fx-border-color:#EEEEEE;-fx-font-size:13px;");

        TableColumn<ObsFilaReporte, String> cFecha = col("Fecha",       "fecha",       110);
        TableColumn<ObsFilaReporte, String> cEst   = col("Estudiante",  "estudiante",  220);
        TableColumn<ObsFilaReporte, String> cGrado = col("Grado",       "grado",        80);
        TableColumn<ObsFilaReporte, String> cDesc  = col("Descripción", "descripcion", 310);
        TableColumn<ObsFilaReporte, String> cDoc   = col("Docente",     "docente",     200);
        TableColumn<ObsFilaReporte, String> cDet   = col("Detalle",     "detalle",     180);
        TableColumn<ObsFilaReporte, String> cSev   = col("Severidad",   "severidad",   110);

        cSev.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                String c = switch (v) {
                    case "LEVE"  -> "#22BB55";
                    case "MEDIA" -> "#FF8C00";
                    case "GRAVE" -> "#CC3333";
                    default      -> "#888888";
                };
                Label b = new Label(v);
                b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                b.setTextFill(Color.WHITE);
                b.setPadding(new Insets(2, 8, 2, 8));
                b.setStyle("-fx-background-radius:8;-fx-background-color:" + c + ";");
                setGraphic(b); setAlignment(Pos.CENTER);
            }
        });

        tabla.getColumns().addAll(cFecha, cEst, cGrado, cDesc, cDoc, cDet, cSev);

        ObservableList<ObsFilaReporte> todos = FXCollections.observableArrayList();
        for (Observacion o : filtradas) {
            todos.add(new ObsFilaReporte(
                    o.getFecha().toString(),
                    o.getEstudiante().getNombreCompleto(),
                    o.getEstudiante().getGrado(),
                    o.getDescripcion(),
                    o.getDocente().getNombreCompleto(),
                    o.getDetalleEspecifico(),
                    o.getSeveridad().name()
            ));
        }
        tabla.setItems(todos);

        buscar.textProperty().addListener((ob, ov, nv) -> {
            String t = nv.toLowerCase();
            tabla.setItems(t.isBlank() ? todos :
                    todos.filtered(f -> f.getEstudiante().toLowerCase().contains(t) ||
                            f.getDescripcion().toLowerCase().contains(t)));
        });

        panel.getChildren().addAll(tarjetas, buscar, tabla);
        return panel;
    }

    // ── Panel Faltas Eliminadas (anuladas) ────────────────────────────────────
    private static Node buildPanelEliminadas(List<Observacion> todas) {
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(28, 40, 28, 40));

        List<Observacion> anuladas = todas.stream()
                .filter(o -> o.getEstado() == EstadoObservacion.ANULADA)
                .toList();

        long acad = anuladas.stream().filter(o -> o.getResumenTipo().equals("ACADEMICA")).count();
        long disc = anuladas.stream().filter(o -> o.getResumenTipo().equals("DISCIPLINARIA")).count();

        HBox tarjetas = new HBox(20);
        tarjetas.getChildren().addAll(
                buildTarjetaStat("Total Anuladas", String.valueOf(anuladas.size()), "#888888"),
                buildTarjetaStat("Académicas",      String.valueOf(acad),            "#1E90FF"),
                buildTarjetaStat("Disciplinarias",  String.valueOf(disc),            "#FF4500")
        );

        TextField buscar = new TextField();
        buscar.setPromptText("Buscar por estudiante o justificación...");
        buscar.setPrefWidth(380); buscar.setPrefHeight(36);
        buscar.setStyle("-fx-background-color:#F5F5FF;-fx-background-radius:8;" +
                "-fx-border-color:#CCCCEE;-fx-border-radius:8;-fx-font-size:13px;-fx-padding:0 10 0 10;");

        TableView<ObsAnuladaFila> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(tabla, Priority.ALWAYS);
        tabla.setStyle("-fx-background-color:white;-fx-border-color:#EEEEEE;-fx-font-size:13px;");

        TableColumn<ObsAnuladaFila, String> cFecha = col("Fecha",         "fecha",         110);
        TableColumn<ObsAnuladaFila, String> cTipo  = col("Tipo",          "tipo",          130);
        TableColumn<ObsAnuladaFila, String> cEst   = col("Estudiante",    "estudiante",    210);
        TableColumn<ObsAnuladaFila, String> cDesc  = col("Descripción",   "descripcion",   260);
        TableColumn<ObsAnuladaFila, String> cDoc   = col("Docente",       "docente",       180);
        TableColumn<ObsAnuladaFila, String> cAnPor = col("Anulada por",   "anuladaPor",    160);
        TableColumn<ObsAnuladaFila, String> cJust  = col("Justificación", "justificacion", 220);

        tabla.getColumns().addAll(cFecha, cTipo, cEst, cDesc, cDoc, cAnPor, cJust);

        ObservableList<ObsAnuladaFila> todos = FXCollections.observableArrayList();
        for (Observacion o : anuladas) {
            todos.add(new ObsAnuladaFila(
                    o.getFecha().toString(),
                    o.getResumenTipo(),
                    o.getEstudiante().getNombreCompleto(),
                    o.getDescripcion(),
                    o.getDocente().getNombreCompleto(),
                    o.getAnuladaPor() != null ? o.getAnuladaPor().getNombreCompleto() : "—",
                    o.getJustificacionAnulacion() != null ? o.getJustificacionAnulacion() : "—"
            ));
        }
        tabla.setItems(todos);

        buscar.textProperty().addListener((ob, ov, nv) -> {
            String t = nv.toLowerCase();
            tabla.setItems(t.isBlank() ? todos :
                    todos.filtered(f -> f.getEstudiante().toLowerCase().contains(t) ||
                            f.getJustificacion().toLowerCase().contains(t)));
        });

        panel.getChildren().addAll(tarjetas, buscar, tabla);
        return panel;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static VBox buildTarjetaStat(String titulo, String valor, String color) {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(14, 26, 14, 26));
        box.setStyle("-fx-background-color:" + color + ";-fx-background-radius:12;" +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.15),8,0,0,3);");
        Label lv = new Label(valor);
        lv.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lv.setTextFill(Color.WHITE);
        Label lt = new Label(titulo);
        lt.setFont(Font.font("Segoe UI", 13));
        lt.setTextFill(Color.web("#DDEEFF"));
        box.getChildren().addAll(lv, lt);
        return box;
    }

    private static void activarPestana(Label btn, String color) {
        btn.setStyle(
                "-fx-background-color:white;" +
                        "-fx-border-color:transparent transparent " + color + " transparent;" +
                        "-fx-border-width:0 0 3 0;"
        );
        btn.setTextFill(Color.web(color));
    }

    private static void desactivarPestana(Label btn) {
        btn.setStyle("-fx-background-color:white;-fx-border-color:transparent;");
        btn.setTextFill(Color.web("#555577"));
    }

    @SuppressWarnings("unchecked")
    private static <T> TableColumn<T, String> col(String t, String p, double w) {
        TableColumn<T, String> c = new TableColumn<>(t);
        c.setCellValueFactory(new PropertyValueFactory<>(p)); c.setPrefWidth(w); return c;
    }

    @SuppressWarnings("unchecked")
    private static <T> TableColumn<T, Integer> colInt(String t, String p, double w) {
        TableColumn<T, Integer> c = new TableColumn<>(t);
        c.setCellValueFactory(new PropertyValueFactory<>(p)); c.setPrefWidth(w);
        c.setStyle("-fx-alignment:CENTER;"); return c;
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
    public static class ResumenFila {
        private final javafx.beans.property.SimpleStringProperty  estudiante, grado;
        private final javafx.beans.property.SimpleIntegerProperty total, academicas, disciplinarias, anuladas;
        public ResumenFila(String est, String grado, int tot, int ac, int di, int an) {
            this.estudiante     = new javafx.beans.property.SimpleStringProperty(est);
            this.grado          = new javafx.beans.property.SimpleStringProperty(grado);
            this.total          = new javafx.beans.property.SimpleIntegerProperty(tot);
            this.academicas     = new javafx.beans.property.SimpleIntegerProperty(ac);
            this.disciplinarias = new javafx.beans.property.SimpleIntegerProperty(di);
            this.anuladas       = new javafx.beans.property.SimpleIntegerProperty(an);
        }
        public String getEstudiante()    { return estudiante.get(); }
        public String getGrado()         { return grado.get(); }
        public int    getTotal()         { return total.get(); }
        public int    getAcademicas()    { return academicas.get(); }
        public int    getDisciplinarias(){ return disciplinarias.get(); }
        public int    getAnuladas()      { return anuladas.get(); }
        public javafx.beans.property.SimpleStringProperty  estudianteProperty()     { return estudiante; }
        public javafx.beans.property.SimpleStringProperty  gradoProperty()          { return grado; }
        public javafx.beans.property.SimpleIntegerProperty totalProperty()          { return total; }
        public javafx.beans.property.SimpleIntegerProperty academicasProperty()     { return academicas; }
        public javafx.beans.property.SimpleIntegerProperty disciplinariasProperty() { return disciplinarias; }
        public javafx.beans.property.SimpleIntegerProperty anuladasProperty()       { return anuladas; }
    }

    public static class ObsFilaReporte {
        private final javafx.beans.property.SimpleStringProperty
                fecha, estudiante, grado, descripcion, docente, detalle, severidad;
        public ObsFilaReporte(String fecha, String est, String grado, String desc,
                              String doc, String det, String sev) {
            this.fecha       = new javafx.beans.property.SimpleStringProperty(fecha);
            this.estudiante  = new javafx.beans.property.SimpleStringProperty(est);
            this.grado       = new javafx.beans.property.SimpleStringProperty(grado);
            this.descripcion = new javafx.beans.property.SimpleStringProperty(desc);
            this.docente     = new javafx.beans.property.SimpleStringProperty(doc);
            this.detalle     = new javafx.beans.property.SimpleStringProperty(det);
            this.severidad   = new javafx.beans.property.SimpleStringProperty(sev);
        }
        public String getFecha()       { return fecha.get(); }
        public String getEstudiante()  { return estudiante.get(); }
        public String getGrado()       { return grado.get(); }
        public String getDescripcion() { return descripcion.get(); }
        public String getDocente()     { return docente.get(); }
        public String getDetalle()     { return detalle.get(); }
        public String getSeveridad()   { return severidad.get(); }
        public javafx.beans.property.SimpleStringProperty fechaProperty()       { return fecha; }
        public javafx.beans.property.SimpleStringProperty estudianteProperty()  { return estudiante; }
        public javafx.beans.property.SimpleStringProperty gradoProperty()       { return grado; }
        public javafx.beans.property.SimpleStringProperty descripcionProperty() { return descripcion; }
        public javafx.beans.property.SimpleStringProperty docenteProperty()     { return docente; }
        public javafx.beans.property.SimpleStringProperty detalleProperty()     { return detalle; }
        public javafx.beans.property.SimpleStringProperty severidadProperty()   { return severidad; }
    }

    public static class ObsAnuladaFila {
        private final javafx.beans.property.SimpleStringProperty
                fecha, tipo, estudiante, descripcion, docente, anuladaPor, justificacion;
        public ObsAnuladaFila(String fecha, String tipo, String est, String desc,
                              String doc, String anPor, String just) {
            this.fecha         = new javafx.beans.property.SimpleStringProperty(fecha);
            this.tipo          = new javafx.beans.property.SimpleStringProperty(tipo);
            this.estudiante    = new javafx.beans.property.SimpleStringProperty(est);
            this.descripcion   = new javafx.beans.property.SimpleStringProperty(desc);
            this.docente       = new javafx.beans.property.SimpleStringProperty(doc);
            this.anuladaPor    = new javafx.beans.property.SimpleStringProperty(anPor);
            this.justificacion = new javafx.beans.property.SimpleStringProperty(just);
        }
        public String getFecha()         { return fecha.get(); }
        public String getTipo()          { return tipo.get(); }
        public String getEstudiante()    { return estudiante.get(); }
        public String getDescripcion()   { return descripcion.get(); }
        public String getDocente()       { return docente.get(); }
        public String getAnuladaPor()    { return anuladaPor.get(); }
        public String getJustificacion() { return justificacion.get(); }
        public javafx.beans.property.SimpleStringProperty fechaProperty()         { return fecha; }
        public javafx.beans.property.SimpleStringProperty tipoProperty()          { return tipo; }
        public javafx.beans.property.SimpleStringProperty estudianteProperty()    { return estudiante; }
        public javafx.beans.property.SimpleStringProperty descripcionProperty()   { return descripcion; }
        public javafx.beans.property.SimpleStringProperty docenteProperty()       { return docente; }
        public javafx.beans.property.SimpleStringProperty anuladaPorProperty()    { return anuladaPor; }
        public javafx.beans.property.SimpleStringProperty justificacionProperty() { return justificacion; }
    }
}