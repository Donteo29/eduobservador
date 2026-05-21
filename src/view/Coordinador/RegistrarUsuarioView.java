package view.Coordinador;

import controller.ObservacionController;
import controller.UsuarioController;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import model.Coordinador;
import model.Usuario;
import view.NavbarHelper;

import java.util.regex.Pattern;

/**
 * Vista de Registrar Usuario — EduObservador
 * Permite al coordinador crear nuevos usuarios (Estudiante, Docente o Coordinador).
 * Incluye validaciones de correo, campos obligatorios y feedback visual en tiempo real.
 */
public class RegistrarUsuarioView {

    private static final String GRIS_FONDO  = "#F0F0F0";
    private static final String AZUL_NAV    = "#0000CC";
    private static final String COLOR_OK    = "#22BB55";
    private static final String COLOR_ERROR = "#CC2222";
    private static final double W           = 1440;
    private static final double H           = 900;

    // Regex de correo estándar
    private static final Pattern EMAIL_REGEX =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // ──────────────────────────────────────────────────────────────────────────
    public static void mostrar(Stage stage, Usuario usuario,
                               UsuarioController usuCtrl,
                               ObservacionController obsCtrl) {

        Coordinador coordinador = (Coordinador) usuario;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + GRIS_FONDO + ";");
        root.setTop(NavbarHelper.build("Registrar", coordinador, stage, usuario, usuCtrl, obsCtrl));

        // ── Cuerpo centrado ───────────────────────────────────────────────────
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F0F0F0;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox cuerpo = new VBox(28);
        cuerpo.setPadding(new Insets(40, 60, 50, 60));

        Label titulo = new Label("Registrar Nuevo Usuario");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titulo.setTextFill(Color.web("#111133"));

        Separator sep = new Separator();

        // ── Tarjeta del formulario ────────────────────────────────────────────
        VBox tarjeta = new VBox(22);
        tarjeta.setPadding(new Insets(32, 40, 36, 40));
        tarjeta.setMaxWidth(760);
        tarjeta.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:16;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 14, 0, 0, 4);"
        );

        // ── Selector de rol ───────────────────────────────────────────────────
        Label lblRol = seccionLabel("Tipo de usuario");

        ToggleGroup grupoRol = new ToggleGroup();
        ToggleButton tbEst   = buildToggleRol("Estudiante",   "#FF8C00", grupoRol);
        ToggleButton tbDoc   = buildToggleRol("Docente",      "#1E90FF", grupoRol);
        ToggleButton tbCoord = buildToggleRol("Coordinador",  "#0000CC", grupoRol);
        tbEst.setSelected(true);

        HBox selectorRol = new HBox(12, tbEst, tbDoc, tbCoord);
        selectorRol.setAlignment(Pos.CENTER_LEFT);

        Separator sepRol = new Separator();

        // ── Campos comunes ────────────────────────────────────────────────────
        Label lblCamposComunes = seccionLabel("Información general");

        // Fila: ID y Nombre
        HBox filaIdNombre = new HBox(20);
        VBox grupoId     = campoConLabel("ID / Número de documento *", "Ej: 1023456789");
        VBox grupoNombre = campoConLabel("Nombre completo *", "Ej: Ana María Torres");
        HBox.setHgrow(grupoId,     Priority.ALWAYS);
        HBox.setHgrow(grupoNombre, Priority.ALWAYS);
        filaIdNombre.getChildren().addAll(grupoId, grupoNombre);

        TextField txtId     = (TextField) ((VBox) grupoId).getChildren().get(1);
        TextField txtNombre = (TextField) ((VBox) grupoNombre).getChildren().get(1);
        Label     errId     = (Label)     ((VBox) grupoId).getChildren().get(2);
        Label     errNombre = (Label)     ((VBox) grupoNombre).getChildren().get(2);

        // Correo
        VBox grupoCorreo  = campoConLabel("Correo electrónico *", "Ej: usuario@colegio.edu.co");
        TextField txtCorreo = (TextField) ((VBox) grupoCorreo).getChildren().get(1);
        Label     errCorreo = (Label)     ((VBox) grupoCorreo).getChildren().get(2);

        // Contraseña
        VBox grupoContrasena = campoClave("Contraseña *", "Mínimo 6 caracteres");
        PasswordField txtContrasena = (PasswordField) grupoContrasena.getChildren().get(1);
        Label         errContrasena = (Label)         grupoContrasena.getChildren().get(2);

        // ── Panel dinámico según rol ──────────────────────────────────────────
        Label lblCamposRol = seccionLabel("Información del rol");

        // Estudiante: Grado + Código estudiantil
        VBox panelEst = new VBox(14);
        HBox filaEstRow = new HBox(20);
        VBox grupoGrado  = campoConLabel("Grado *",            "Ej: 10A");
        VBox grupoCodigo = campoConLabel("Código estudiantil *","Ej: 2024-001");
        HBox.setHgrow(grupoGrado,  Priority.ALWAYS);
        HBox.setHgrow(grupoCodigo, Priority.ALWAYS);
        filaEstRow.getChildren().addAll(grupoGrado, grupoCodigo);
        panelEst.getChildren().add(filaEstRow);
        TextField txtGrado  = (TextField) ((VBox) grupoGrado).getChildren().get(1);
        TextField txtCodigo = (TextField) ((VBox) grupoCodigo).getChildren().get(1);
        Label     errGrado  = (Label)     ((VBox) grupoGrado).getChildren().get(2);
        Label     errCodigo = (Label)     ((VBox) grupoCodigo).getChildren().get(2);

        // Docente: Área
        VBox panelDoc  = new VBox(14);
        VBox grupoArea = campoConLabel("Área de enseñanza *", "Ej: Matemáticas");
        panelDoc.getChildren().add(grupoArea);
        TextField txtArea = (TextField) ((VBox) grupoArea).getChildren().get(1);
        Label     errArea = (Label)     ((VBox) grupoArea).getChildren().get(2);
        panelDoc.setVisible(false); panelDoc.setManaged(false);

        // Coordinador: Dependencia
        VBox panelCoord   = new VBox(14);
        VBox grupoDep     = campoConLabel("Dependencia *", "Ej: Rectoría, Coordinación Académica");
        panelCoord.getChildren().add(grupoDep);
        TextField txtDep = (TextField) ((VBox) grupoDep).getChildren().get(1);
        Label     errDep = (Label)     ((VBox) grupoDep).getChildren().get(2);
        panelCoord.setVisible(false); panelCoord.setManaged(false);

        // Cambio de panel al cambiar rol
        grupoRol.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) { grupoRol.selectToggle(oldT); return; }
            String rol = ((ToggleButton) newT).getText();
            panelEst.setVisible("Estudiante".equals(rol));   panelEst.setManaged("Estudiante".equals(rol));
            panelDoc.setVisible("Docente".equals(rol));      panelDoc.setManaged("Docente".equals(rol));
            panelCoord.setVisible("Coordinador".equals(rol));panelCoord.setManaged("Coordinador".equals(rol));
            limpiarErrores(errId, errNombre, errCorreo, errGrado, errCodigo, errArea, errDep);
        });

        // ── Validaciones en tiempo real ───────────────────────────────────────
        txtId.focusedProperty().addListener((o, ov, focused) -> {
            if (!focused) validarNoVacio(txtId, errId, "El documento es obligatorio (mínimo 5 caracteres)", 5);
        });
        txtNombre.focusedProperty().addListener((o, ov, focused) -> {
            if (!focused) validarNoVacio(txtNombre, errNombre, "El nombre es obligatorio (mínimo 4 caracteres)", 4);
        });
        txtCorreo.focusedProperty().addListener((o, ov, focused) -> {
            if (!focused) validarCorreo(txtCorreo, errCorreo);
        });
        txtGrado.focusedProperty().addListener((o, ov, focused) -> {
            if (!focused) validarNoVacio(txtGrado, errGrado, "El grado es obligatorio", 1);
        });
        txtCodigo.focusedProperty().addListener((o, ov, focused) -> {
            if (!focused) validarNoVacio(txtCodigo, errCodigo, "El código estudiantil es obligatorio", 3);
        });
        txtArea.focusedProperty().addListener((o, ov, focused) -> {
            if (!focused) validarNoVacio(txtArea, errArea, "El área es obligatoria", 2);
        });
        txtDep.focusedProperty().addListener((o, ov, focused) -> {
            if (!focused) validarNoVacio(txtDep, errDep, "La dependencia es obligatoria", 2);
        });
        txtContrasena.focusedProperty().addListener((o, ov, focused) -> {
            if (!focused) validarClave(txtContrasena, errContrasena);
        });

        // ── Botones ───────────────────────────────────────────────────────────
        Label lblMsgGlobal = new Label();
        lblMsgGlobal.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblMsgGlobal.setVisible(false);
        lblMsgGlobal.setWrapText(true);

        HBox botones = new HBox(16);
        botones.setAlignment(Pos.CENTER_RIGHT);

        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.setPrefHeight(42);
        btnLimpiar.setPrefWidth(120);
        btnLimpiar.setStyle(
                "-fx-background-color:#EEEEEE;" +
                        "-fx-text-fill:#444444;" +
                        "-fx-font-size:14px;" +
                        "-fx-background-radius:10;" +
                        "-fx-cursor:hand;"
        );
        btnLimpiar.setOnMouseEntered(e -> btnLimpiar.setOpacity(0.80));
        btnLimpiar.setOnMouseExited(e  -> btnLimpiar.setOpacity(1.00));
        btnLimpiar.setOnAction(e -> {
            limpiarCampos(txtId, txtNombre, txtCorreo, txtGrado, txtCodigo, txtArea, txtDep);
            txtContrasena.clear();
            limpiarErrores(errId, errNombre, errCorreo, errGrado, errCodigo, errArea, errDep, errContrasena);
            lblMsgGlobal.setVisible(false);
        });

        Button btnRegistrar = new Button("Registrar Usuario");
        btnRegistrar.setPrefHeight(42);
        btnRegistrar.setPrefWidth(180);
        btnRegistrar.setStyle(
                "-fx-background-color:" + AZUL_NAV + ";" +
                        "-fx-text-fill:white;" +
                        "-fx-font-weight:bold;" +
                        "-fx-font-size:14px;" +
                        "-fx-background-radius:10;" +
                        "-fx-cursor:hand;"
        );
        btnRegistrar.setOnMouseEntered(e -> btnRegistrar.setOpacity(0.85));
        btnRegistrar.setOnMouseExited(e  -> btnRegistrar.setOpacity(1.00));

        btnRegistrar.setOnAction(e -> {
            limpiarErrores(errId, errNombre, errCorreo, errGrado, errCodigo, errArea, errDep);
            lblMsgGlobal.setVisible(false);

            String rolSeleccionado = ((ToggleButton) grupoRol.getSelectedToggle()).getText();
            boolean hayError = false;

            // Validar comunes
            if (!validarNoVacio(txtId, errId, "El documento es obligatorio (mínimo 5 caracteres)", 5)) hayError = true;
            if (!validarNoVacio(txtNombre, errNombre, "El nombre es obligatorio (mínimo 4 caracteres)", 4)) hayError = true;
            if (!validarCorreo(txtCorreo, errCorreo)) hayError = true;

            // Validar campos del rol
            if ("Estudiante".equals(rolSeleccionado)) {
                if (!validarNoVacio(txtGrado, errGrado, "El grado es obligatorio", 1)) hayError = true;
                if (!validarNoVacio(txtCodigo, errCodigo, "El código estudiantil es obligatorio", 3)) hayError = true;
            } else if ("Docente".equals(rolSeleccionado)) {
                if (!validarNoVacio(txtArea, errArea, "El área es obligatoria", 2)) hayError = true;
            } else if ("Coordinador".equals(rolSeleccionado)) {
                if (!validarNoVacio(txtDep, errDep, "La dependencia es obligatoria", 2)) hayError = true;
            }

            if (!validarClave(txtContrasena, errContrasena)) hayError = true;

            if (hayError) {
                mostrarMensaje(lblMsgGlobal, "Por favor corrige los errores indicados antes de continuar.", false);
                return;
            }

            // Intentar guardar en BD
            try {
                String id     = txtId.getText().trim();
                String nombre = txtNombre.getText().trim();
                String correo = txtCorreo.getText().trim();

                String clave = txtContrasena.getText().trim();
                switch (rolSeleccionado) {
                    case "Estudiante" ->
                            usuCtrl.registrarEstudiante(id, nombre, correo,
                                    txtGrado.getText().trim(), txtCodigo.getText().trim(), clave);
                    case "Docente" ->
                            usuCtrl.registrarDocente(id, nombre, correo, txtArea.getText().trim(), clave);
                    case "Coordinador" ->
                            usuCtrl.registrarCoordinador(id, nombre, correo, txtDep.getText().trim(), clave);
                }

                mostrarMensaje(lblMsgGlobal,
                        "✔  Usuario " + nombre + " registrado correctamente como " + rolSeleccionado + ".", true);
                limpiarCampos(txtId, txtNombre, txtCorreo, txtGrado, txtCodigo, txtArea, txtDep);
                txtContrasena.clear();

            } catch (Exception ex) {
                // Si el ID ya existe el repositorio lanza RuntimeException
                String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
                if (msg.toLowerCase().contains("duplicate") || msg.toLowerCase().contains("conflict") ||
                        msg.toLowerCase().contains("unique") || msg.toLowerCase().contains("ya existe")) {
                    marcarError(txtId, errId, "Ya existe un usuario con este ID/documento.");
                    mostrarMensaje(lblMsgGlobal, "El ID ingresado ya está registrado en el sistema.", false);
                } else {
                    mostrarMensaje(lblMsgGlobal, "Error al guardar: " + msg, false);
                }
            }
        });

        botones.getChildren().addAll(btnLimpiar, btnRegistrar);

        tarjeta.getChildren().addAll(
                lblRol, selectorRol, sepRol,
                lblCamposComunes, filaIdNombre, grupoCorreo,
                lblCamposRol, panelEst, panelDoc, panelCoord,
                grupoContrasena,
                lblMsgGlobal, botones
        );

        cuerpo.getChildren().addAll(titulo, sep, tarjeta);
        scroll.setContent(cuerpo);
        root.setCenter(scroll);

        // ── Animación entrada ─────────────────────────────────────────────────
        cuerpo.setOpacity(0); cuerpo.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(500), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("EduObservador — Registrar Usuario");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────

    /** Crea un bloque label + textfield + label de error. */
    private static VBox campoConLabel(String labelTexto, String placeholder) {
        Label lbl = new Label(labelTexto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lbl.setTextFill(Color.web("#333355"));

        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setPrefHeight(40);
        tf.setStyle(
                "-fx-background-color:#F8F8FF;" +
                        "-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:8;" +
                        "-fx-background-radius:8;" +
                        "-fx-font-size:13px;" +
                        "-fx-padding:0 12 0 12;"
        );
        tf.focusedProperty().addListener((o, ov, focused) -> {
            String base = "-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;-fx-padding:0 12 0 12;";
            tf.setStyle(base + (focused
                    ? "-fx-background-color:#F0F0FF;-fx-border-color:#0000CC;-fx-border-width:1.5;"
                    : "-fx-background-color:#F8F8FF;-fx-border-color:#CCCCEE;-fx-border-width:1;"));
        });

        Label errLbl = new Label();
        errLbl.setFont(Font.font("Segoe UI", 11));
        errLbl.setTextFill(Color.web(COLOR_ERROR));
        errLbl.setVisible(false);
        errLbl.setManaged(false);

        VBox box = new VBox(4, lbl, tf, errLbl);
        return box;
    }

    private static Label seccionLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        lbl.setTextFill(Color.web("#0000CC"));
        return lbl;
    }

    private static ToggleButton buildToggleRol(String texto, String color, ToggleGroup grupo) {
        ToggleButton tb = new ToggleButton(texto);
        tb.setToggleGroup(grupo);
        tb.setPrefHeight(36);
        tb.setPrefWidth(130);
        tb.setCursor(javafx.scene.Cursor.HAND);

        String baseStyle =
                "-fx-background-radius:20;" +
                        "-fx-font-size:13px;" +
                        "-fx-font-weight:bold;";

        tb.selectedProperty().addListener((obs, ov, selected) ->
                tb.setStyle(baseStyle + (selected
                        ? "-fx-background-color:" + color + ";-fx-text-fill:white;"
                        : "-fx-background-color:#EEEEEE;-fx-text-fill:#555555;"))
        );
        tb.setStyle(baseStyle + "-fx-background-color:#EEEEEE;-fx-text-fill:#555555;");
        return tb;
    }

    // ── Validaciones ──────────────────────────────────────────────────────────

    private static boolean validarNoVacio(TextField tf, Label errLbl, String msg, int minLen) {
        String val = tf.getText() == null ? "" : tf.getText().trim();
        if (val.length() < minLen) {
            marcarError(tf, errLbl, msg);
            return false;
        }
        marcarOk(tf, errLbl);
        return true;
    }

    private static boolean validarCorreo(TextField tf, Label errLbl) {
        String val = tf.getText() == null ? "" : tf.getText().trim();
        if (val.isBlank()) {
            marcarError(tf, errLbl, "El correo es obligatorio.");
            return false;
        }
        if (!EMAIL_REGEX.matcher(val).matches()) {
            marcarError(tf, errLbl, "Formato de correo inválido. Ej: nombre@dominio.com");
            return false;
        }
        marcarOk(tf, errLbl);
        return true;
    }

    private static void marcarError(TextField tf, Label errLbl, String msg) {
        tf.setStyle(
                "-fx-background-color:#FFF5F5;" +
                        "-fx-border-color:" + COLOR_ERROR + ";" +
                        "-fx-border-radius:8;-fx-background-radius:8;" +
                        "-fx-font-size:13px;-fx-padding:0 12 0 12;" +
                        "-fx-border-width:1.5;"
        );
        errLbl.setText(msg);
        errLbl.setVisible(true);
        errLbl.setManaged(true);
    }

    private static void marcarOk(TextField tf, Label errLbl) {
        tf.setStyle(
                "-fx-background-color:#F5FFF8;" +
                        "-fx-border-color:" + COLOR_OK + ";" +
                        "-fx-border-radius:8;-fx-background-radius:8;" +
                        "-fx-font-size:13px;-fx-padding:0 12 0 12;" +
                        "-fx-border-width:1.5;"
        );
        errLbl.setVisible(false);
        errLbl.setManaged(false);
    }

    private static void limpiarErrores(Label... labels) {
        for (Label l : labels) { l.setVisible(false); l.setManaged(false); }
    }

    private static void limpiarCampos(TextField... fields) {
        for (TextField tf : fields) {
            tf.clear();
            tf.setStyle(
                    "-fx-background-color:#F8F8FF;" +
                            "-fx-border-color:#CCCCEE;" +
                            "-fx-border-radius:8;-fx-background-radius:8;" +
                            "-fx-font-size:13px;-fx-padding:0 12 0 12;"
            );
        }
    }

    private static void mostrarMensaje(Label lbl, String texto, boolean exito) {
        lbl.setText(texto);
        lbl.setTextFill(Color.web(exito ? COLOR_OK : COLOR_ERROR));
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    /** Crea un bloque label + PasswordField + label de error. */
    private static VBox campoClave(String labelTexto, String placeholder) {
        Label lbl = new Label(labelTexto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lbl.setTextFill(Color.web("#333355"));

        PasswordField pf = new PasswordField();
        pf.setPromptText(placeholder);
        pf.setPrefHeight(40);
        pf.setStyle(
                "-fx-background-color:#F8F8FF;" +
                        "-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:8;" +
                        "-fx-background-radius:8;" +
                        "-fx-font-size:13px;" +
                        "-fx-padding:0 12 0 12;"
        );
        pf.focusedProperty().addListener((o, ov, focused) -> {
            String base = "-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;-fx-padding:0 12 0 12;";
            pf.setStyle(base + (focused
                    ? "-fx-background-color:#F0F0FF;-fx-border-color:#0000CC;-fx-border-width:1.5;"
                    : "-fx-background-color:#F8F8FF;-fx-border-color:#CCCCEE;-fx-border-width:1;"));
        });

        Label errLbl = new Label();
        errLbl.setFont(Font.font("Segoe UI", 11));
        errLbl.setTextFill(Color.web(COLOR_ERROR));
        errLbl.setVisible(false);
        errLbl.setManaged(false);

        return new VBox(4, lbl, pf, errLbl);
    }

    private static boolean validarClave(PasswordField pf, Label errLbl) {
        String val = pf.getText() == null ? "" : pf.getText();
        if (val.length() < 6) {
            pf.setStyle(
                    "-fx-background-color:#FFF5F5;" +
                            "-fx-border-color:" + COLOR_ERROR + ";" +
                            "-fx-border-radius:8;-fx-background-radius:8;" +
                            "-fx-font-size:13px;-fx-padding:0 12 0 12;-fx-border-width:1.5;"
            );
            errLbl.setText("La contraseña debe tener al menos 6 caracteres.");
            errLbl.setVisible(true);
            errLbl.setManaged(true);
            return false;
        }
        pf.setStyle(
                "-fx-background-color:#F5FFF8;" +
                        "-fx-border-color:" + COLOR_OK + ";" +
                        "-fx-border-radius:8;-fx-background-radius:8;" +
                        "-fx-font-size:13px;-fx-padding:0 12 0 12;-fx-border-width:1.5;"
        );
        errLbl.setVisible(false);
        errLbl.setManaged(false);
        return true;
    }

    private static void centrar(Stage s) {
        javafx.geometry.Rectangle2D p = Screen.getPrimary().getBounds();
        s.setX((p.getWidth() - W) / 2); s.setY((p.getHeight() - H) / 2);
    }
}