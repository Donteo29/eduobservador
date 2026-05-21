package view.Coordinador;

import controller.ObservacionController;
import controller.UsuarioController;
import javafx.animation.*;
import javafx.collections.*;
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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Vista de Observaciones — EduObservador
 * Permite registrar nuevas observaciones a estudiantes y también
 * consultar/anular las observaciones existentes.
 */
public class ObservacionesView {

    private static final String GRIS_FONDO  = "#F0F0F0";
    private static final String AZUL_NAV    = "#0000CC";
    private static final String COLOR_OK    = "#22BB55";
    private static final String COLOR_ERROR = "#CC2222";
    private static final double W           = 1440;
    private static final double H           = 900;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ──────────────────────────────────────────────────────────────────────────
    public static void mostrar(Stage stage, Usuario usuario,
                               UsuarioController usuCtrl,
                               ObservacionController obsCtrl) {

        Coordinador coordinador = (Coordinador) usuario;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + GRIS_FONDO + ";");
        root.setTop(NavbarHelper.build("Observaciones", coordinador, stage, usuario, usuCtrl, obsCtrl));

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F0F0F0;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox cuerpo = new VBox(28);
        cuerpo.setPadding(new Insets(40, 60, 50, 60));

        // ════════════════════════════════════════════════════════════════════
        // SECCIÓN 1 — REGISTRAR NUEVA OBSERVACIÓN
        // ════════════════════════════════════════════════════════════════════
        Label tituloRegistro = new Label("Registrar Observación");
        tituloRegistro.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        tituloRegistro.setTextFill(Color.web("#111133"));

        Separator sep1 = new Separator();

        VBox tarjetaForm = new VBox(20);
        tarjetaForm.setPadding(new Insets(28, 36, 32, 36));
        tarjetaForm.setMaxWidth(Double.MAX_VALUE);
        tarjetaForm.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:16;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 14, 0, 0, 4);"
        );

        // ── Tipo de observación
        Label lblTipoSec = seccionLabel("Tipo de observación");
        ToggleGroup grupoTipo = new ToggleGroup();
        ToggleButton tbAcad = buildToggle("Académica",     "#1E90FF", grupoTipo);
        ToggleButton tbDisc = buildToggle("Disciplinaria", "#FF6A00", grupoTipo);
        tbAcad.setSelected(true);
        HBox selectorTipo = new HBox(12, tbAcad, tbDisc);
        selectorTipo.setAlignment(Pos.CENTER_LEFT);
        Separator sepTipo = new Separator();

        // ── Participantes
        Label lblDatos = seccionLabel("Participantes");
        HBox filaParticipantes = new HBox(20);
        VBox grupoEstId = campoConLabel("ID del Estudiante *", "Ej: 1023456789");
        VBox grupoDocId = campoConLabel("ID del Docente *",    "Ej: 9876543210");
        HBox.setHgrow(grupoEstId, Priority.ALWAYS);
        HBox.setHgrow(grupoDocId, Priority.ALWAYS);
        filaParticipantes.getChildren().addAll(grupoEstId, grupoDocId);
        TextField txtEstId = (TextField) grupoEstId.getChildren().get(1);
        TextField txtDocId = (TextField) grupoDocId.getChildren().get(1);
        Label     errEstId = (Label)     grupoEstId.getChildren().get(2);
        Label     errDocId = (Label)     grupoDocId.getChildren().get(2);

        // ── Descripción
        Label lblDescSec = seccionLabel("Descripción");
        Label lblDesc = fieldLabel("Descripción de la observación *");
        TextArea txtDesc = new TextArea();
        txtDesc.setPromptText("Describa detalladamente la situación observada...");
        txtDesc.setPrefRowCount(3);
        txtDesc.setWrapText(true);
        txtDesc.setStyle(
                "-fx-background-color:#F8F8FF;-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;"
        );
        txtDesc.focusedProperty().addListener((o, ov, focused) -> {
            String base = "-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;";
            txtDesc.setStyle(base + (focused
                    ? "-fx-background-color:#F0F0FF;-fx-border-color:#0000CC;-fx-border-width:1.5;"
                    : "-fx-background-color:#F8F8FF;-fx-border-color:#CCCCEE;-fx-border-width:1;"));
        });
        Label errDesc = errorLabel();
        VBox grupoDesc = new VBox(4, lblDesc, txtDesc, errDesc);

        // ── Detalles
        Label lblDetalles = seccionLabel("Detalles");
        HBox filaDetalles = new HBox(20);

        VBox grupoSev = new VBox(4);
        Label lblSev = fieldLabel("Severidad *");
        ComboBox<String> cmbSev = new ComboBox<>();
        cmbSev.getItems().addAll("LEVE", "GRAVE", "GRAVISIMA");
        cmbSev.setPromptText("Seleccionar...");
        cmbSev.setPrefHeight(40);
        cmbSev.setPrefWidth(200);
        cmbSev.setStyle("-fx-font-size:13px;");
        Label errSev = errorLabel();
        grupoSev.getChildren().addAll(lblSev, cmbSev, errSev);

        VBox grupoEspecifico = campoConLabel("Asignatura *", "Ej: Matemáticas");
        HBox.setHgrow(grupoEspecifico, Priority.ALWAYS);
        TextField txtEspecifico = (TextField) grupoEspecifico.getChildren().get(1);
        Label     lblEspecifico = (Label)     grupoEspecifico.getChildren().get(0);
        Label     errEspecifico = (Label)     grupoEspecifico.getChildren().get(2);

        filaDetalles.getChildren().addAll(grupoSev, grupoEspecifico);

        // Cambiar etiqueta del campo específico según tipo seleccionado
        grupoTipo.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) { grupoTipo.selectToggle(oldT); return; }
            String tipo = ((ToggleButton) newT).getText();
            if ("Académica".equals(tipo)) {
                lblEspecifico.setText("Asignatura *");
                txtEspecifico.setPromptText("Ej: Matemáticas");
            } else {
                lblEspecifico.setText("Artículo del manual *");
                txtEspecifico.setPromptText("Ej: Art. 15 - Comportamiento");
            }
        });

        // ── Mensaje y botones del formulario
        Label lblMsgForm = new Label();
        lblMsgForm.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblMsgForm.setWrapText(true);
        lblMsgForm.setVisible(false);
        lblMsgForm.setManaged(false);

        HBox botonesForm = new HBox(14);
        botonesForm.setAlignment(Pos.CENTER_RIGHT);

        Button btnLimpiarForm = new Button("Limpiar");
        btnLimpiarForm.setPrefHeight(42); btnLimpiarForm.setPrefWidth(120);
        btnLimpiarForm.setStyle(
                "-fx-background-color:#EEEEEE;-fx-text-fill:#444444;" +
                        "-fx-font-size:14px;-fx-background-radius:10;-fx-cursor:hand;"
        );
        btnLimpiarForm.setOnMouseEntered(e -> btnLimpiarForm.setOpacity(0.80));
        btnLimpiarForm.setOnMouseExited(e  -> btnLimpiarForm.setOpacity(1.00));

        Button btnRegistrarObs = new Button("Registrar Observación");
        btnRegistrarObs.setPrefHeight(42); btnRegistrarObs.setPrefWidth(200);
        btnRegistrarObs.setStyle(
                "-fx-background-color:" + AZUL_NAV + ";-fx-text-fill:white;" +
                        "-fx-font-weight:bold;-fx-font-size:14px;" +
                        "-fx-background-radius:10;-fx-cursor:hand;"
        );
        btnRegistrarObs.setOnMouseEntered(e -> btnRegistrarObs.setOpacity(0.85));
        btnRegistrarObs.setOnMouseExited(e  -> btnRegistrarObs.setOpacity(1.00));

        botonesForm.getChildren().addAll(btnLimpiarForm, btnRegistrarObs);

        tarjetaForm.getChildren().addAll(
                lblTipoSec, selectorTipo, sepTipo,
                lblDatos, filaParticipantes,
                lblDescSec, grupoDesc,
                lblDetalles, filaDetalles,
                lblMsgForm, botonesForm
        );

        // ════════════════════════════════════════════════════════════════════
        // SECCIÓN 2 — TABLA DE OBSERVACIONES REGISTRADAS + ANULAR
        // ════════════════════════════════════════════════════════════════════
        Label tituloTabla = new Label("Observaciones Registradas");
        tituloTabla.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        tituloTabla.setTextFill(Color.web("#111133"));

        Separator sep2 = new Separator();

        HBox barraTop = new HBox(14);
        barraTop.setAlignment(Pos.CENTER_LEFT);

        TextField buscador = new TextField();
        buscador.setPromptText("🔍  Buscar por ID, estudiante o docente...");
        buscador.setPrefWidth(360); buscador.setPrefHeight(38);
        buscador.setStyle(
                "-fx-background-color:white;-fx-background-radius:8;" +
                        "-fx-border-color:#CCCCEE;-fx-border-radius:8;" +
                        "-fx-font-size:14px;-fx-padding:0 12 0 12;"
        );

        ComboBox<String> filtroTipo = new ComboBox<>();
        filtroTipo.getItems().addAll("Todos", "ACADEMICA", "DISCIPLINARIA");
        filtroTipo.setValue("Todos"); filtroTipo.setPrefHeight(38);
        filtroTipo.setStyle("-fx-font-size:13px;");

        ComboBox<String> filtroSeveridad = new ComboBox<>();
        filtroSeveridad.getItems().addAll("Todas", "LEVE", "GRAVE", "GRAVISIMA");
        filtroSeveridad.setValue("Todas"); filtroSeveridad.setPrefHeight(38);
        filtroSeveridad.setStyle("-fx-font-size:13px;");

        ComboBox<String> filtroEstado = new ComboBox<>();
        filtroEstado.getItems().addAll("Todos", "ACTIVA", "ANULADA");
        filtroEstado.setValue("Todos"); filtroEstado.setPrefHeight(38);
        filtroEstado.setStyle("-fx-font-size:13px;");

        Label lblContador = new Label();
        lblContador.setFont(Font.font("Segoe UI", 13));
        lblContador.setTextFill(Color.web("#555577"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        barraTop.getChildren().addAll(buscador, filtroTipo, filtroSeveridad, filtroEstado, spacer, lblContador);

        // ── Tabla
        TableView<ObsFila> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tabla.setPrefHeight(400);
        tabla.setStyle(
                "-fx-background-color:white;-fx-background-radius:12;" +
                        "-fx-border-color:#DDDDEE;-fx-border-radius:12;"
        );

        TableColumn<ObsFila, String> colId      = col("ID", "id", 120);
        TableColumn<ObsFila, String> colFecha   = col("Fecha", "fecha", 110);
        TableColumn<ObsFila, String> colEst     = col("Estudiante", "estudiante", 220);
        TableColumn<ObsFila, String> colDocente = col("Docente", "docente", 200);
        TableColumn<ObsFila, String> colDesc    = col("Descripción", "descripcion", 300);
        TableColumn<ObsFila, String> colDetalle = col("Detalle", "detalle", 180);

        TableColumn<ObsFila, String> colTipoCol = new TableColumn<>("Tipo");
        colTipoCol.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTipoCol.setPrefWidth(130);
        colTipoCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = item.equals("ACADEMICA") ? "#1E90FF" : "#FF6A00";
                setGraphic(badge(item, color)); setAlignment(Pos.CENTER);
            }
        });

        TableColumn<ObsFila, String> colSev = new TableColumn<>("Severidad");
        colSev.setCellValueFactory(new PropertyValueFactory<>("severidad"));
        colSev.setPrefWidth(120);
        colSev.setCellFactory(tc -> new TableCell<>() {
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

        TableColumn<ObsFila, String> colEstadoCol = new TableColumn<>("Estado");
        colEstadoCol.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEstadoCol.setPrefWidth(110);
        colEstadoCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = item.equals("ACTIVA") ? "#22BB55" : "#888888";
                setGraphic(badge(item, color)); setAlignment(Pos.CENTER);
            }
        });

        TableColumn<ObsFila, Void> colAccion = new TableColumn<>("Acción");
        colAccion.setPrefWidth(110);
        colAccion.setCellFactory(tc -> new TableCell<>() {
            private final Button btnAnular = new Button("Anular");
            {
                btnAnular.setStyle(
                        "-fx-background-color:#CC2222;-fx-text-fill:white;" +
                                "-fx-font-size:12px;-fx-font-weight:bold;" +
                                "-fx-background-radius:6;-fx-cursor:hand;"
                );
                btnAnular.setOnMouseEntered(e -> btnAnular.setOpacity(0.80));
                btnAnular.setOnMouseExited(e  -> btnAnular.setOpacity(1.00));
                btnAnular.setOnAction(e -> {
                    ObsFila fila = getTableView().getItems().get(getIndex());
                    if ("ANULADA".equals(fila.getEstado())) {
                        mostrarInfo("Esta observación ya fue anulada.");
                        return;
                    }
                    mostrarDialogoAnular(fila, obsCtrl, coordinador, tabla);
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                ObsFila fila = getTableView().getItems().get(getIndex());
                btnAnular.setDisable("ANULADA".equals(fila.getEstado()));
                setGraphic(btnAnular);
                setAlignment(Pos.CENTER);
            }
        });

        tabla.getColumns().addAll(colId, colFecha, colEst, colDocente, colDesc,
                colTipoCol, colSev, colDetalle, colEstadoCol, colAccion);

        // ── Cargar datos
        ObservableList<ObsFila> todos = FXCollections.observableArrayList();
        Runnable recargarTabla = () -> {
            todos.clear();
            try {
                List<Observacion> lista = obsCtrl.listarObservaciones();
                for (Observacion o : lista) {
                    todos.add(new ObsFila(
                            o.getId(),
                            o.getFecha().format(FMT),
                            o.getEstudiante().getNombreCompleto(),
                            o.getDocente().getNombreCompleto(),
                            o.getDescripcion(),
                            o.getResumenTipo(),
                            o.getSeveridad().name(),
                            o.getDetalleEspecifico(),
                            o.getEstado().name()
                    ));
                }
            } catch (Exception e) {
                mostrarError("No se pudo cargar las observaciones:\n" + e.getMessage());
            }
            tabla.setItems(todos);
            lblContador.setText("Total: " + todos.size() + " observaciones");
        };
        recargarTabla.run();

        // ── Filtrado dinámico
        Runnable aplicarFiltro = () -> {
            String texto  = buscador.getText().toLowerCase();
            String tipo   = filtroTipo.getValue();
            String sev    = filtroSeveridad.getValue();
            String estado = filtroEstado.getValue();

            ObservableList<ObsFila> filtrada = FXCollections.observableArrayList();
            for (ObsFila f : todos) {
                boolean okTexto  = texto.isBlank() ||
                        f.getId().toLowerCase().contains(texto) ||
                        f.getEstudiante().toLowerCase().contains(texto) ||
                        f.getDocente().toLowerCase().contains(texto);
                boolean okTipo   = tipo.equals("Todos")   || f.getTipo().equals(tipo);
                boolean okSev    = sev.equals("Todas")    || f.getSeveridad().equals(sev);
                boolean okEstado = estado.equals("Todos") || f.getEstado().equals(estado);
                if (okTexto && okTipo && okSev && okEstado) filtrada.add(f);
            }
            tabla.setItems(filtrada);
            lblContador.setText("Mostrando: " + filtrada.size() + " / " + todos.size() + " observaciones");
        };

        buscador.textProperty().addListener((o, ov, nv) -> aplicarFiltro.run());
        filtroTipo.valueProperty().addListener((o, ov, nv) -> aplicarFiltro.run());
        filtroSeveridad.valueProperty().addListener((o, ov, nv) -> aplicarFiltro.run());
        filtroEstado.valueProperty().addListener((o, ov, nv) -> aplicarFiltro.run());

        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(ObsFila item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setStyle(""); return; }
                setStyle(getIndex() % 2 == 0
                        ? "-fx-background-color:#FAFAFF;"
                        : "-fx-background-color:#F0F0FA;");
            }
        });

        // ── Lógica botones del formulario
        btnLimpiarForm.setOnAction(e -> {
            txtEstId.clear(); txtDocId.clear();
            txtDesc.clear(); txtEspecifico.clear();
            cmbSev.setValue(null);
            limpiarErrores(errEstId, errDocId, errDesc, errSev, errEspecifico);
            lblMsgForm.setVisible(false); lblMsgForm.setManaged(false);
        });

        btnRegistrarObs.setOnAction(e -> {
            limpiarErrores(errEstId, errDocId, errDesc, errSev, errEspecifico);
            lblMsgForm.setVisible(false); lblMsgForm.setManaged(false);

            boolean hayError = false;
            if (!validarNoVacio(txtEstId, errEstId, "El ID del estudiante es obligatorio", 1)) hayError = true;
            if (!validarNoVacio(txtDocId, errDocId, "El ID del docente es obligatorio", 1)) hayError = true;
            if (!validarNoVacioArea(txtDesc, errDesc, "La descripción es obligatoria (mínimo 10 caracteres)", 10)) hayError = true;
            if (cmbSev.getValue() == null) {
                errSev.setText("Seleccione la severidad."); errSev.setVisible(true); errSev.setManaged(true);
                hayError = true;
            }
            if (!validarNoVacio(txtEspecifico, errEspecifico, "Este campo es obligatorio", 1)) hayError = true;

            if (hayError) {
                mostrarMensaje(lblMsgForm, "Por favor corrige los errores indicados.", false);
                return;
            }

            String tipoSel = ((ToggleButton) grupoTipo.getSelectedToggle()).getText();
            String idEst   = txtEstId.getText().trim();
            String idDoc   = txtDocId.getText().trim();

            try {
                Usuario uEst = usuCtrl.buscarUsuario(idEst);
                if (!(uEst instanceof Estudiante estudiante)) {
                    marcarCampoError(txtEstId, errEstId, "El ID no corresponde a un estudiante.");
                    return;
                }
                Usuario uDoc = usuCtrl.buscarUsuario(idDoc);
                if (!(uDoc instanceof Docente docente)) {
                    marcarCampoError(txtDocId, errDocId, "El ID no corresponde a un docente.");
                    return;
                }

                Severidad severidad = Severidad.valueOf(cmbSev.getValue());
                String idObs = "OBS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

                if ("Académica".equals(tipoSel)) {
                    obsCtrl.registrarObservacionAcademica(
                            idObs, LocalDate.now(), txtDesc.getText().trim(),
                            severidad, estudiante, docente, txtEspecifico.getText().trim());
                } else {
                    obsCtrl.registrarObservacionDisciplinaria(
                            idObs, LocalDate.now(), txtDesc.getText().trim(),
                            severidad, estudiante, docente, txtEspecifico.getText().trim());
                }

                mostrarMensaje(lblMsgForm,
                        "✔  Observación registrada correctamente (ID: " + idObs + ").", true);
                txtEstId.clear(); txtDocId.clear();
                txtDesc.clear(); txtEspecifico.clear();
                cmbSev.setValue(null);
                recargarTabla.run();
                aplicarFiltro.run();

            } catch (IllegalArgumentException ex) {
                mostrarMensaje(lblMsgForm, "Error: " + ex.getMessage(), false);
            } catch (Exception ex) {
                mostrarMensaje(lblMsgForm, "Error al registrar: " + ex.getMessage(), false);
            }
        });

        cuerpo.getChildren().addAll(
                tituloRegistro, sep1, tarjetaForm,
                tituloTabla, sep2, barraTop, tabla
        );

        scroll.setContent(cuerpo);
        root.setCenter(scroll);

        cuerpo.setOpacity(0); cuerpo.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(500), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("EduObservador — Observaciones");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    // ── Diálogo de anulación ──────────────────────────────────────────────────
    private static void mostrarDialogoAnular(ObsFila fila, ObservacionController obsCtrl,
                                             Coordinador coordinador, TableView<ObsFila> tabla) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Anular Observación");
        dialog.setResizable(false);

        VBox contenido = new VBox(16);
        contenido.setPadding(new Insets(30));
        contenido.setStyle("-fx-background-color:#FFFFFF;");
        contenido.setPrefWidth(480);

        Label lblTitulo = new Label("Anular Observación");
        lblTitulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        lblTitulo.setTextFill(Color.web("#111133"));

        Separator sep = new Separator();

        Label lblInfo = new Label("Observación: " + fila.getId() + " | " + fila.getEstudiante());
        lblInfo.setFont(Font.font("Segoe UI", 13));
        lblInfo.setTextFill(Color.web("#444466"));
        lblInfo.setWrapText(true);

        Label lblJust = new Label("Justificación *");
        lblJust.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblJust.setTextFill(Color.web("#111133"));

        TextArea txtJust = new TextArea();
        txtJust.setPromptText("Ingrese la razón de la anulación...");
        txtJust.setPrefRowCount(4);
        txtJust.setWrapText(true);
        txtJust.setStyle(
                "-fx-background-color:#F8F8FF;-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;"
        );

        Label lblError = new Label();
        lblError.setFont(Font.font("Segoe UI", 12));
        lblError.setTextFill(Color.web("#CC2222"));
        lblError.setVisible(false);

        HBox botones = new HBox(12);
        botones.setAlignment(Pos.CENTER_RIGHT);

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setPrefHeight(36); btnCancelar.setPrefWidth(110);
        btnCancelar.setStyle(
                "-fx-background-color:#EEEEEE;-fx-text-fill:#444444;" +
                        "-fx-font-size:13px;-fx-background-radius:8;-fx-cursor:hand;"
        );
        btnCancelar.setOnAction(e -> dialog.close());

        Button btnConfirmar = new Button("Confirmar anulación");
        btnConfirmar.setPrefHeight(36); btnConfirmar.setPrefWidth(170);
        btnConfirmar.setStyle(
                "-fx-background-color:#CC2222;-fx-text-fill:white;" +
                        "-fx-font-weight:bold;-fx-font-size:13px;" +
                        "-fx-background-radius:8;-fx-cursor:hand;"
        );
        btnConfirmar.setOnMouseEntered(e -> btnConfirmar.setOpacity(0.85));
        btnConfirmar.setOnMouseExited(e  -> btnConfirmar.setOpacity(1.00));
        btnConfirmar.setOnAction(e -> {
            String just = txtJust.getText().trim();
            if (just.length() < 10) {
                lblError.setText("La justificación debe tener al menos 10 caracteres.");
                lblError.setVisible(true);
                return;
            }
            try {
                obsCtrl.anularObservacion(fila.getId(), coordinador, just);
                fila.setEstado("ANULADA");
                tabla.refresh();
                dialog.close();
                mostrarInfo("La observación fue anulada correctamente.");
            } catch (Exception ex) {
                lblError.setText("Error: " + ex.getMessage());
                lblError.setVisible(true);
            }
        });

        botones.getChildren().addAll(btnCancelar, btnConfirmar);
        contenido.getChildren().addAll(lblTitulo, sep, lblInfo, lblJust, txtJust, lblError, botones);
        dialog.setScene(new Scene(contenido));
        dialog.showAndWait();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static Label seccionLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        lbl.setTextFill(Color.web("#0000CC"));
        return lbl;
    }

    private static Label fieldLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lbl.setTextFill(Color.web("#333355"));
        return lbl;
    }

    private static Label errorLabel() {
        Label l = new Label();
        l.setFont(Font.font("Segoe UI", 11));
        l.setTextFill(Color.web(COLOR_ERROR));
        l.setVisible(false); l.setManaged(false);
        return l;
    }

    private static VBox campoConLabel(String labelTexto, String placeholder) {
        Label lbl = fieldLabel(labelTexto);
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setPrefHeight(40);
        tf.setStyle(
                "-fx-background-color:#F8F8FF;-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;-fx-padding:0 12 0 12;"
        );
        tf.focusedProperty().addListener((o, ov, focused) -> {
            String base = "-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;-fx-padding:0 12 0 12;";
            tf.setStyle(base + (focused
                    ? "-fx-background-color:#F0F0FF;-fx-border-color:#0000CC;-fx-border-width:1.5;"
                    : "-fx-background-color:#F8F8FF;-fx-border-color:#CCCCEE;-fx-border-width:1;"));
        });
        Label err = errorLabel();
        return new VBox(4, lbl, tf, err);
    }

    private static ToggleButton buildToggle(String texto, String color, ToggleGroup grupo) {
        ToggleButton tb = new ToggleButton(texto);
        tb.setToggleGroup(grupo);
        tb.setPrefHeight(36); tb.setPrefWidth(140);
        tb.setCursor(javafx.scene.Cursor.HAND);
        String base = "-fx-background-radius:20;-fx-font-size:13px;-fx-font-weight:bold;";
        tb.selectedProperty().addListener((obs, ov, sel) ->
                tb.setStyle(base + (sel
                        ? "-fx-background-color:" + color + ";-fx-text-fill:white;"
                        : "-fx-background-color:#EEEEEE;-fx-text-fill:#555555;")));
        tb.setStyle(base + "-fx-background-color:#EEEEEE;-fx-text-fill:#555555;");
        return tb;
    }

    private static Label badge(String texto, String color) {
        Label badge = new Label(texto);
        badge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        badge.setTextFill(Color.WHITE);
        badge.setPadding(new Insets(3, 10, 3, 10));
        badge.setStyle("-fx-background-radius:10;-fx-background-color:" + color + ";");
        return badge;
    }

    private static <T> TableColumn<ObsFila, T> col(String titulo, String prop, double w) {
        TableColumn<ObsFila, T> c = new TableColumn<>(titulo);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }

    private static boolean validarNoVacio(TextField tf, Label err, String msg, int min) {
        String val = tf.getText() == null ? "" : tf.getText().trim();
        if (val.length() < min) { marcarCampoError(tf, err, msg); return false; }
        marcarCampoOk(tf, err); return true;
    }

    private static boolean validarNoVacioArea(TextArea ta, Label err, String msg, int min) {
        String val = ta.getText() == null ? "" : ta.getText().trim();
        if (val.length() < min) {
            err.setText(msg); err.setVisible(true); err.setManaged(true); return false;
        }
        err.setVisible(false); err.setManaged(false); return true;
    }

    private static void marcarCampoError(TextField tf, Label err, String msg) {
        tf.setStyle(
                "-fx-background-color:#FFF5F5;-fx-border-color:" + COLOR_ERROR + ";" +
                        "-fx-border-radius:8;-fx-background-radius:8;" +
                        "-fx-font-size:13px;-fx-padding:0 12 0 12;-fx-border-width:1.5;"
        );
        err.setText(msg); err.setVisible(true); err.setManaged(true);
    }

    private static void marcarCampoOk(TextField tf, Label err) {
        tf.setStyle(
                "-fx-background-color:#F5FFF8;-fx-border-color:" + COLOR_OK + ";" +
                        "-fx-border-radius:8;-fx-background-radius:8;" +
                        "-fx-font-size:13px;-fx-padding:0 12 0 12;-fx-border-width:1.5;"
        );
        err.setVisible(false); err.setManaged(false);
    }

    private static void limpiarErrores(Label... labels) {
        for (Label l : labels) { l.setVisible(false); l.setManaged(false); }
    }

    private static void mostrarMensaje(Label lbl, String texto, boolean exito) {
        lbl.setText(texto);
        lbl.setTextFill(Color.web(exito ? COLOR_OK : COLOR_ERROR));
        lbl.setVisible(true); lbl.setManaged(true);
    }

    private static void centrar(Stage s) {
        javafx.geometry.Rectangle2D p = Screen.getPrimary().getBounds();
        s.setX((p.getWidth() - W) / 2); s.setY((p.getHeight() - H) / 2);
    }

    private static void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    private static void mostrarInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Información"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    // ── DTO de fila ───────────────────────────────────────────────────────────
    public static class ObsFila {
        private final javafx.beans.property.SimpleStringProperty id, fecha, estudiante, docente,
                descripcion, tipo, severidad, detalle;
        private final javafx.beans.property.SimpleStringProperty estado;

        public ObsFila(String id, String fecha, String estudiante, String docente,
                       String descripcion, String tipo, String severidad,
                       String detalle, String estado) {
            this.id          = new javafx.beans.property.SimpleStringProperty(id);
            this.fecha       = new javafx.beans.property.SimpleStringProperty(fecha);
            this.estudiante  = new javafx.beans.property.SimpleStringProperty(estudiante);
            this.docente     = new javafx.beans.property.SimpleStringProperty(docente);
            this.descripcion = new javafx.beans.property.SimpleStringProperty(descripcion);
            this.tipo        = new javafx.beans.property.SimpleStringProperty(tipo);
            this.severidad   = new javafx.beans.property.SimpleStringProperty(severidad);
            this.detalle     = new javafx.beans.property.SimpleStringProperty(detalle);
            this.estado      = new javafx.beans.property.SimpleStringProperty(estado);
        }

        public String getId()          { return id.get(); }
        public String getFecha()       { return fecha.get(); }
        public String getEstudiante()  { return estudiante.get(); }
        public String getDocente()     { return docente.get(); }
        public String getDescripcion() { return descripcion.get(); }
        public String getTipo()        { return tipo.get(); }
        public String getSeveridad()   { return severidad.get(); }
        public String getDetalle()     { return detalle.get(); }
        public String getEstado()      { return estado.get(); }
        public void setEstado(String v){ estado.set(v); }

        public javafx.beans.property.SimpleStringProperty idProperty()          { return id; }
        public javafx.beans.property.SimpleStringProperty fechaProperty()       { return fecha; }
        public javafx.beans.property.SimpleStringProperty estudianteProperty()  { return estudiante; }
        public javafx.beans.property.SimpleStringProperty docenteProperty()     { return docente; }
        public javafx.beans.property.SimpleStringProperty descripcionProperty() { return descripcion; }
        public javafx.beans.property.SimpleStringProperty tipoProperty()        { return tipo; }
        public javafx.beans.property.SimpleStringProperty severidadProperty()   { return severidad; }
        public javafx.beans.property.SimpleStringProperty detalleProperty()     { return detalle; }
        public javafx.beans.property.SimpleStringProperty estadoProperty()      { return estado; }
    }
}
