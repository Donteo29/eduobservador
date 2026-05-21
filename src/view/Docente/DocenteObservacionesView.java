package view.Docente;

import controller.ObservacionController;
import controller.UsuarioController;
import javafx.animation.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import model.*;
import view.NavbarHelper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Vista de Registro de Observaciones para Docente — EduObservador
 * RF2 – Registrar observación (con docente autenticado como autor)
 * RF3 – Clasificar tipo: Académica | Disciplinaria
 * RF4 – Asignar severidad: Leve | Grave | Gravísima
 * RF5 – Información específica: Asignatura o Artículo del manual
 */
public class DocenteObservacionesView {

    private static final String GRIS_FONDO  = "#F0F0F0";
    private static final String VERDE_NAV   = "#1A7A1A";
    private static final String COLOR_OK    = "#22BB55";
    private static final String COLOR_ERROR = "#CC2222";
    private static final double W           = 1440;
    private static final double H           = 900;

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
        root.setTop(NavbarHelper.buildGeneric("Registrar Observación", NavbarHelper.VERDE_NAV, "Docente",
                new NavbarHelper.NavItem[]{
                        new NavbarHelper.NavItem("Inicio",                 () -> DocenteViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                        new NavbarHelper.NavItem("Registrar Observación",  () -> DocenteObservacionesView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                        new NavbarHelper.NavItem("Historial Estudiante",   () -> DocenteHistorialView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                },
                docente.getNombreCompleto(), "usuario.png", stage));

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F0F0F0;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox cuerpo = new VBox(28);
        cuerpo.setPadding(new Insets(40, 60, 50, 60));

        Label titulo = new Label("Registrar Observación");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titulo.setTextFill(Color.web("#111133"));

        // Info del docente autor
        Label lblAutor = new Label("Docente: " + docente.getNombreCompleto() + "   |   Área: " + docente.getArea());
        lblAutor.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblAutor.setTextFill(Color.web("#1A7A1A"));
        lblAutor.setPadding(new Insets(2, 10, 2, 10));
        lblAutor.setStyle(
                "-fx-background-color:#E8F5E8;" +
                        "-fx-background-radius:6;" +
                        "-fx-border-color:#A8D5A8;" +
                        "-fx-border-radius:6;"
        );

        Separator sep = new Separator();

        // ── Tarjeta del formulario ────────────────────────────────────────────
        VBox tarjeta = new VBox(22);
        tarjeta.setPadding(new Insets(32, 40, 36, 40));
        tarjeta.setMaxWidth(820);
        tarjeta.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:16;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 14, 0, 0, 4);"
        );

        // ── RF3: Selector de tipo ─────────────────────────────────────────────
        Label lblTipoSec = seccionLabel("Tipo de observación  (RF3)", VERDE_NAV);

        ToggleGroup grupoTipo = new ToggleGroup();
        ToggleButton tbAcad = buildToggle("Académica",     "#1E90FF", grupoTipo);
        ToggleButton tbDisc = buildToggle("Disciplinaria", "#FF6A00", grupoTipo);
        tbAcad.setSelected(true);

        HBox selectorTipo = new HBox(12, tbAcad, tbDisc);
        selectorTipo.setAlignment(Pos.CENTER_LEFT);

        Separator sepTipo = new Separator();

        // ── Búsqueda de estudiante ────────────────────────────────────────────
        Label lblEstSec = seccionLabel("Estudiante observado", VERDE_NAV);

        HBox filaEst = new HBox(12);
        filaEst.setAlignment(Pos.CENTER_LEFT);

        TextField txtBuscarEst = new TextField();
        txtBuscarEst.setPromptText("Buscar por ID o nombre del estudiante...");
        txtBuscarEst.setPrefHeight(40);
        estiloCampo(txtBuscarEst);
        HBox.setHgrow(txtBuscarEst, Priority.ALWAYS);

        Button btnBuscarEst = new Button("Buscar");
        aplicarEstiloBoton(btnBuscarEst, VERDE_NAV);
        btnBuscarEst.setPrefWidth(100);

        filaEst.getChildren().addAll(txtBuscarEst, btnBuscarEst);

        ComboBox<String> cmbEstudiantes = new ComboBox<>();
        cmbEstudiantes.setPromptText("Seleccionar estudiante...");
        cmbEstudiantes.setPrefHeight(40);
        cmbEstudiantes.setMaxWidth(Double.MAX_VALUE);
        cmbEstudiantes.setStyle("-fx-font-size:13px;");
        cmbEstudiantes.setVisible(false);
        cmbEstudiantes.setManaged(false);

        Label lblEstInfo = infoLabel("Ningún estudiante seleccionado");

        final Estudiante[] estudianteSeleccionado = {null};
        final List<Usuario>[] resultadosEst = new List[]{new ArrayList<>()};

        btnBuscarEst.setOnAction(e -> {
            String texto = txtBuscarEst.getText().trim().toLowerCase();
            if (texto.isBlank()) return;
            try {
                List<Usuario> todos = usuCtrl.listarUsuarios();
                ObservableList<String> opciones = FXCollections.observableArrayList();
                resultadosEst[0] = new ArrayList<>();
                for (Usuario u : todos) {
                    if (u instanceof Estudiante est &&
                            (est.getId().toLowerCase().contains(texto) ||
                                    est.getNombreCompleto().toLowerCase().contains(texto))) {
                        opciones.add(est.getId() + " — " + est.getNombreCompleto() + " (" + est.getGrado() + ")");
                        resultadosEst[0].add(est);
                    }
                }
                if (opciones.isEmpty()) {
                    lblEstInfo.setText("No se encontraron estudiantes con ese criterio.");
                    lblEstInfo.setTextFill(Color.web(COLOR_ERROR));
                    cmbEstudiantes.setVisible(false); cmbEstudiantes.setManaged(false);
                } else {
                    cmbEstudiantes.setItems(opciones);
                    cmbEstudiantes.setValue(null);
                    cmbEstudiantes.setVisible(true); cmbEstudiantes.setManaged(true);
                    lblEstInfo.setText("Selecciona un estudiante de la lista:");
                    lblEstInfo.setTextFill(Color.web("#555577"));
                }
            } catch (Exception ex) {
                lblEstInfo.setText("Error al buscar: " + ex.getMessage());
                lblEstInfo.setTextFill(Color.web(COLOR_ERROR));
            }
        });

        cmbEstudiantes.valueProperty().addListener((obs, ov, nv) -> {
            if (nv == null) return;
            int idx = cmbEstudiantes.getItems().indexOf(nv);
            if (idx >= 0 && idx < resultadosEst[0].size()) {
                estudianteSeleccionado[0] = (Estudiante) resultadosEst[0].get(idx);
                lblEstInfo.setText("✔  " + estudianteSeleccionado[0].getNombreCompleto()
                        + "  |  Grado: " + estudianteSeleccionado[0].getGrado()
                        + "  |  Código: " + estudianteSeleccionado[0].getCodigoEstudiantil());
                lblEstInfo.setTextFill(Color.web(COLOR_OK));
            }
        });

        Separator sepEst = new Separator();

        // ── RF2, RF4: Fecha, Severidad ────────────────────────────────────────
        Label lblDetalleSec = seccionLabel("Detalle de la observación  (RF4, RF5)", VERDE_NAV);

        VBox grupoFecha = new VBox(4);
        Label lblFecha = campoLabel("Fecha *");
        DatePicker dpFecha = new DatePicker(LocalDate.now());
        dpFecha.setPrefHeight(40);
        dpFecha.setMaxWidth(Double.MAX_VALUE);
        dpFecha.setStyle("-fx-font-size:13px;");
        grupoFecha.getChildren().addAll(lblFecha, dpFecha);

        VBox grupoSev = new VBox(4);
        Label lblSev = campoLabel("Severidad *  (RF4)");
        ComboBox<String> cmbSev = new ComboBox<>();
        cmbSev.getItems().addAll("LEVE", "GRAVE", "GRAVISIMA");
        cmbSev.setValue("LEVE");
        cmbSev.setPrefHeight(40);
        cmbSev.setMaxWidth(Double.MAX_VALUE);
        cmbSev.setStyle("-fx-font-size:13px;");
        grupoSev.getChildren().addAll(lblSev, cmbSev);

        HBox filaFechaSev = new HBox(20, grupoFecha, grupoSev);
        HBox.setHgrow(grupoFecha, Priority.ALWAYS);
        HBox.setHgrow(grupoSev,   Priority.ALWAYS);

        // Descripción
        VBox grupoDesc = new VBox(4);
        Label lblDesc = campoLabel("Descripción *");
        TextArea txtDesc = new TextArea();
        txtDesc.setPromptText("Describe la situación observada con detalle...");
        txtDesc.setPrefRowCount(4);
        txtDesc.setWrapText(true);
        txtDesc.setStyle(
                "-fx-background-color:#F8F8FF;" +
                        "-fx-border-color:#CCCCEE;-fx-border-radius:8;" +
                        "-fx-background-radius:8;-fx-font-size:13px;"
        );
        Label errDesc = errLabel();
        grupoDesc.getChildren().addAll(lblDesc, txtDesc, errDesc);

        // ── RF5: panel académica ──────────────────────────────────────────────
        VBox panelAcad = new VBox(4);
        Label lblAsig = campoLabel("Asignatura *  (RF5 – Observación Académica)");
        TextField txtAsig = new TextField();
        // Pre-rellenar con el área del docente como sugerencia
        txtAsig.setPromptText("Ej: " + docente.getArea() + " (edita si es necesario)");
        txtAsig.setText(docente.getArea());
        txtAsig.setPrefHeight(40);
        estiloCampo(txtAsig);
        Label errAsig = errLabel();
        panelAcad.getChildren().addAll(lblAsig, txtAsig, errAsig);

        // ── RF5: panel disciplinaria ──────────────────────────────────────────
        VBox panelDisc = new VBox(4);
        Label lblArt = campoLabel("Artículo del Manual de Convivencia *  (RF5 – Observación Disciplinaria)");
        TextField txtArt = new TextField();
        txtArt.setPromptText("Ej: Artículo 15 - Conducta irrespetuosa hacia compañeros");
        txtArt.setPrefHeight(40);
        estiloCampo(txtArt);
        Label errArt = errLabel();
        panelDisc.getChildren().addAll(lblArt, txtArt, errArt);
        panelDisc.setVisible(false);
        panelDisc.setManaged(false);

        grupoTipo.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) { grupoTipo.selectToggle(oldT); return; }
            boolean esAcad = ((ToggleButton) newT).getText().equals("Académica");
            panelAcad.setVisible(esAcad);  panelAcad.setManaged(esAcad);
            panelDisc.setVisible(!esAcad); panelDisc.setManaged(!esAcad);
            // Si cambia a académica, pre-rellenar con área del docente
            if (esAcad && txtAsig.getText().isBlank()) txtAsig.setText(docente.getArea());
        });

        // ── Mensaje + botones ─────────────────────────────────────────────────
        Label lblMsg = new Label();
        lblMsg.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblMsg.setVisible(false);
        lblMsg.setWrapText(true);

        HBox botones = new HBox(16);
        botones.setAlignment(Pos.CENTER_RIGHT);

        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.setPrefHeight(42); btnLimpiar.setPrefWidth(120);
        btnLimpiar.setStyle(
                "-fx-background-color:#EEEEEE;-fx-text-fill:#444444;" +
                        "-fx-font-size:14px;-fx-background-radius:10;-fx-cursor:hand;"
        );
        btnLimpiar.setOnAction(e -> {
            txtBuscarEst.clear();
            cmbEstudiantes.setVisible(false); cmbEstudiantes.setManaged(false);
            estudianteSeleccionado[0] = null;
            lblEstInfo.setText("Ningún estudiante seleccionado"); lblEstInfo.setTextFill(Color.web("#888899"));
            dpFecha.setValue(LocalDate.now()); cmbSev.setValue("LEVE");
            txtDesc.clear(); txtArt.clear();
            txtAsig.setText(docente.getArea());
            ocultarError(errDesc); ocultarError(errAsig); ocultarError(errArt);
            lblMsg.setVisible(false);
            tbAcad.setSelected(true);
        });

        Button btnRegistrar = new Button("Registrar Observación");
        btnRegistrar.setPrefHeight(42); btnRegistrar.setPrefWidth(220);
        btnRegistrar.setStyle(
                "-fx-background-color:" + VERDE_NAV + ";-fx-text-fill:white;" +
                        "-fx-font-weight:bold;-fx-font-size:14px;" +
                        "-fx-background-radius:10;-fx-cursor:hand;"
        );
        btnRegistrar.setOnMouseEntered(e -> btnRegistrar.setOpacity(0.85));
        btnRegistrar.setOnMouseExited(e  -> btnRegistrar.setOpacity(1.00));

        btnRegistrar.setOnAction(e -> {
            ocultarError(errDesc); ocultarError(errAsig); ocultarError(errArt);
            lblMsg.setVisible(false);
            boolean hayError = false;

            if (estudianteSeleccionado[0] == null) {
                setMsg(lblMsg, "⚠  Debes buscar y seleccionar un estudiante.", false); hayError = true;
            }
            if (dpFecha.getValue() == null) {
                setMsg(lblMsg, "⚠  La fecha es obligatoria.", false); hayError = true;
            }
            if (txtDesc.getText().trim().length() < 10) {
                mostrarError(errDesc, "La descripción debe tener al menos 10 caracteres."); hayError = true;
            }

            boolean esAcademica = ((ToggleButton) grupoTipo.getSelectedToggle()).getText().equals("Académica");
            if (esAcademica && txtAsig.getText().trim().isBlank()) {
                mostrarError(errAsig, "La asignatura es obligatoria."); hayError = true;
            }
            if (!esAcademica && txtArt.getText().trim().isBlank()) {
                mostrarError(errArt, "El artículo del manual es obligatorio."); hayError = true;
            }

            if (hayError) return;

            try {
                String idObs = "OBS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                Severidad sev = Severidad.valueOf(cmbSev.getValue());

                if (esAcademica) {
                    // RF2: el docente autenticado es el autor automáticamente
                    obsCtrl.registrarObservacionAcademica(
                            idObs, dpFecha.getValue(), txtDesc.getText().trim(), sev,
                            estudianteSeleccionado[0], docente, txtAsig.getText().trim());
                } else {
                    obsCtrl.registrarObservacionDisciplinaria(
                            idObs, dpFecha.getValue(), txtDesc.getText().trim(), sev,
                            estudianteSeleccionado[0], docente, txtArt.getText().trim());
                }

                setMsg(lblMsg, "✔  Observación registrada correctamente. ID: " + idObs, true);

                // Limpiar tras éxito
                txtBuscarEst.clear();
                cmbEstudiantes.setVisible(false); cmbEstudiantes.setManaged(false);
                estudianteSeleccionado[0] = null;
                lblEstInfo.setText("Ningún estudiante seleccionado"); lblEstInfo.setTextFill(Color.web("#888899"));
                dpFecha.setValue(LocalDate.now()); cmbSev.setValue("LEVE");
                txtDesc.clear(); txtArt.clear();
                txtAsig.setText(docente.getArea());

            } catch (Exception ex) {
                setMsg(lblMsg, "Error al registrar: " + ex.getMessage(), false);
            }
        });

        botones.getChildren().addAll(btnLimpiar, btnRegistrar);

        tarjeta.getChildren().addAll(
                lblTipoSec, selectorTipo, sepTipo,
                lblEstSec, filaEst, cmbEstudiantes, lblEstInfo, sepEst,
                lblDetalleSec, filaFechaSev, grupoDesc, panelAcad, panelDisc,
                lblMsg, botones
        );

        cuerpo.getChildren().addAll(titulo, lblAutor, sep, tarjeta);
        scroll.setContent(cuerpo);
        root.setCenter(scroll);

        // Animación entrada
        cuerpo.setOpacity(0); cuerpo.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(500), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("EduObservador — Registrar Observación");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────
    private static Label seccionLabel(String texto, String color) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        lbl.setTextFill(Color.web(color));
        return lbl;
    }

    private static Label campoLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lbl.setTextFill(Color.web("#333355"));
        return lbl;
    }

    private static Label infoLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", 13));
        lbl.setTextFill(Color.web("#888899"));
        return lbl;
    }

    private static Label errLabel() {
        Label l = new Label();
        l.setFont(Font.font("Segoe UI", 11));
        l.setTextFill(Color.web(COLOR_ERROR));
        l.setVisible(false); l.setManaged(false);
        return l;
    }

    private static ToggleButton buildToggle(String texto, String color, ToggleGroup grupo) {
        ToggleButton tb = new ToggleButton(texto);
        tb.setToggleGroup(grupo);
        tb.setPrefHeight(36); tb.setPrefWidth(160);
        tb.setCursor(javafx.scene.Cursor.HAND);
        String base = "-fx-background-radius:20;-fx-font-size:13px;-fx-font-weight:bold;";
        tb.selectedProperty().addListener((obs, ov, sel) ->
                tb.setStyle(base + (sel
                        ? "-fx-background-color:" + color + ";-fx-text-fill:white;"
                        : "-fx-background-color:#EEEEEE;-fx-text-fill:#555555;"))
        );
        tb.setStyle(base + "-fx-background-color:#EEEEEE;-fx-text-fill:#555555;");
        return tb;
    }

    private static void aplicarEstiloBoton(Button btn, String color) {
        btn.setPrefHeight(40);
        btn.setStyle(
                "-fx-background-color:" + color + ";-fx-text-fill:white;" +
                        "-fx-font-weight:bold;-fx-font-size:13px;" +
                        "-fx-background-radius:8;-fx-cursor:hand;"
        );
    }

    private static void estiloCampo(TextField tf) {
        tf.setStyle(
                "-fx-background-color:#F8F8FF;" +
                        "-fx-border-color:#CCCCEE;-fx-border-radius:8;" +
                        "-fx-background-radius:8;-fx-font-size:13px;-fx-padding:0 12 0 12;"
        );
        tf.focusedProperty().addListener((o, ov, focused) -> {
            String base = "-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;-fx-padding:0 12 0 12;";
            tf.setStyle(base + (focused
                    ? "-fx-background-color:#F0F0FF;-fx-border-color:#1A7A1A;-fx-border-width:1.5;"
                    : "-fx-background-color:#F8F8FF;-fx-border-color:#CCCCEE;-fx-border-width:1;"));
        });
    }

    private static void mostrarError(Label lbl, String msg) {
        lbl.setText(msg); lbl.setVisible(true); lbl.setManaged(true);
    }

    private static void ocultarError(Label lbl) {
        lbl.setVisible(false); lbl.setManaged(false);
    }

    private static void setMsg(Label lbl, String texto, boolean ok) {
        lbl.setText(texto);
        lbl.setTextFill(Color.web(ok ? COLOR_OK : COLOR_ERROR));
        lbl.setVisible(true);
    }

    private static void centrar(Stage s) {
        javafx.geometry.Rectangle2D p = Screen.getPrimary().getBounds();
        s.setX((p.getWidth() - W) / 2); s.setY((p.getHeight() - H) / 2);
    }
}
