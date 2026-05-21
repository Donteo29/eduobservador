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
import model.Coordinador;
import model.Usuario;
import view.NavbarHelper;

import java.util.List;

/**
 * Vista de gestión de usuarios — EduObservador
 */
public class UsuariosView {

    private static final String AZUL_NAV   = "#0000CC";
    private static final String GRIS_FONDO = "#F0F0F0";
    private static final double W          = 1440;
    private static final double H          = 900;

    public static void mostrar(Stage stage, Usuario usuario,
                               UsuarioController usuCtrl,
                               ObservacionController obsCtrl) {

        Coordinador coordinador = (Coordinador) usuario;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + GRIS_FONDO + ";");

        // ── Navbar ────────────────────────────────────────────────────────────
        root.setTop(NavbarHelper.build("Usuarios", coordinador, stage, usuario, usuCtrl, obsCtrl));

        // ── Cuerpo ────────────────────────────────────────────────────────────
        VBox cuerpo = new VBox(20);
        cuerpo.setPadding(new Insets(40, 60, 40, 60));

        // Título + buscador
        Label titulo = new Label("Usuarios del Sistema");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titulo.setTextFill(Color.web("#111133"));

        Separator sep = new Separator();

        // Barra de búsqueda + filtro de rol
        HBox barraTop = new HBox(16);
        barraTop.setAlignment(Pos.CENTER_LEFT);

        TextField buscador = new TextField();
        buscador.setPromptText("🔍  Buscar por nombre o ID...");
        buscador.setPrefWidth(340);
        buscador.setPrefHeight(38);
        buscador.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:8;" +
                        "-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:8;" +
                        "-fx-font-size:14px;" +
                        "-fx-padding:0 12 0 12;"
        );

        ComboBox<String> filtroRol = new ComboBox<>();
        filtroRol.getItems().addAll("Todos", "COORDINADOR", "DOCENTE", "ESTUDIANTE");
        filtroRol.setValue("Todos");
        filtroRol.setPrefHeight(38);
        filtroRol.setStyle("-fx-font-size:13px;");

        ComboBox<String> filtroEstado = new ComboBox<>();
        filtroEstado.getItems().addAll("Todos", "Activo", "Inactivo");
        filtroEstado.setValue("Todos");
        filtroEstado.setPrefHeight(38);
        filtroEstado.setStyle("-fx-font-size:13px;");

        Label lblContador = new Label();
        lblContador.setFont(Font.font("Segoe UI", 13));
        lblContador.setTextFill(Color.web("#555577"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        barraTop.getChildren().addAll(buscador, filtroRol, filtroEstado, spacer, lblContador);

        // ── Tabla ─────────────────────────────────────────────────────────────
        TableView<UsuarioFila> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tabla.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:12;" +
                        "-fx-border-color:#DDDDEE;" +
                        "-fx-border-radius:12;"
        );
        VBox.setVgrow(tabla, Priority.ALWAYS);

        TableColumn<UsuarioFila, String> colId = col("ID / Documento", "id", 140);
        TableColumn<UsuarioFila, String> colNombre = col("Nombre Completo", "nombre", 260);
        TableColumn<UsuarioFila, String> colCorreo  = col("Correo", "correo", 260);
        TableColumn<UsuarioFila, String> colRol     = col("Rol", "rol", 130);
        TableColumn<UsuarioFila, String> colExtra   = col("Info Extra", "extra", 200);

        // Columna Estado con badge de color
        TableColumn<UsuarioFila, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEstado.setPrefWidth(110);
        colEstado.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label badge = new Label(item);
                badge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                badge.setTextFill(Color.WHITE);
                badge.setPadding(new Insets(3, 10, 3, 10));
                badge.setStyle(
                        "-fx-background-radius:10;" +
                                "-fx-background-color:" + (item.equals("Activo") ? "#22BB55" : "#CC3333") + ";"
                );
                setGraphic(badge);
                setAlignment(Pos.CENTER);
            }
        });

        // Columna Rol con badge de color
        colRol.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = switch (item) {
                    case "COORDINADOR" -> "#0000CC";
                    case "DOCENTE"     -> "#1E90FF";
                    case "ESTUDIANTE"  -> "#FF8C00";
                    default            -> "#888888";
                };
                Label badge = new Label(item);
                badge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                badge.setTextFill(Color.WHITE);
                badge.setPadding(new Insets(3, 10, 3, 10));
                badge.setStyle("-fx-background-radius:10;-fx-background-color:" + color + ";");
                setGraphic(badge);
                setAlignment(Pos.CENTER);
            }
        });



        // ── Cargar datos ──────────────────────────────────────────────────────
        ObservableList<UsuarioFila> todos = FXCollections.observableArrayList();
        try {
            List<Usuario> lista = usuCtrl.listarUsuarios();
            for (Usuario u : lista) {
                String extra = switch (u.getRol()) {
                    case "ESTUDIANTE" -> {
                        model.Estudiante e = (model.Estudiante) u;
                        yield "Grado: " + e.getGrado() + " | Cód: " + e.getCodigoEstudiantil();
                    }
                    case "DOCENTE" -> "Área: " + ((model.Docente) u).getArea();
                    case "COORDINADOR" -> "Dependencia: " + ((model.Coordinador) u).getDependencia();
                    default -> "";
                };
                todos.add(new UsuarioFila(
                        u.getId(), u.getNombreCompleto(), u.getCorreo(),
                        u.getRol(), extra, u.isActivo() ? "Activo" : "Inactivo"
                ));
            }
        } catch (Exception e) {
            mostrarError("No se pudo conectar a la base de datos:\n" + e.getMessage());
        }

        tabla.setItems(todos);
        lblContador.setText("Total: " + todos.size() + " usuarios");

        // Columna Acciones con botones Editar y Deshabilitar
        TableColumn<UsuarioFila, Void> colAcciones = new TableColumn<>("Acciones");
        colAcciones.setPrefWidth(200);
        colAcciones.setCellFactory(tc -> new TableCell<>() {
            private final Button btnEditar  = new Button("Editar");
            private final Button btnEstado  = new Button();
            private final HBox   box        = new HBox(8, btnEditar, btnEstado);

            {
                box.setAlignment(Pos.CENTER);

                btnEditar.setStyle(
                        "-fx-background-color:#1E90FF;-fx-text-fill:white;" +
                                "-fx-background-radius:6;-fx-font-size:11px;-fx-cursor:hand;"
                );
                btnEditar.setMinWidth(72);
                btnEstado.setMinWidth(105);

                btnEditar.setOnAction(e -> {
                    UsuarioFila fila = getTableView().getItems().get(getIndex());
                    mostrarDialogoEditar(fila, usuCtrl, todos, tabla);
                });

                btnEstado.setOnAction(e -> {
                    UsuarioFila fila = getTableView().getItems().get(getIndex());
                    if ("Inactivo".equals(fila.getEstado())) {
                        mostrarDialogoHabilitar(fila, usuCtrl, tabla);
                    } else {
                        mostrarDialogoDeshabilitar(fila, usuCtrl, tabla);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    UsuarioFila fila = getTableView().getItems().get(getIndex());
                    boolean inactivo = "Inactivo".equals(fila.getEstado());
                    if (inactivo) {
                        btnEstado.setText("Habilitar");
                        btnEstado.setStyle(
                                "-fx-background-color:#22AA55;-fx-text-fill:white;" +
                                        "-fx-background-radius:6;-fx-font-size:11px;-fx-cursor:hand;"
                        );
                    } else {
                        btnEstado.setText("Deshabilitar");
                        btnEstado.setStyle(
                                "-fx-background-color:#CC3333;-fx-text-fill:white;" +
                                        "-fx-background-radius:6;-fx-font-size:11px;-fx-cursor:hand;"
                        );
                    }
                    setGraphic(box);
                }
            }
        });

        tabla.getColumns().addAll(colId, colNombre, colCorreo, colRol, colExtra, colEstado, colAcciones);

        // ── Filtrado dinámico ─────────────────────────────────────────────────
        Runnable aplicarFiltro = () -> {
            String texto  = buscador.getText().toLowerCase();
            String rol    = filtroRol.getValue();
            String estado = filtroEstado.getValue();

            ObservableList<UsuarioFila> filtrada = FXCollections.observableArrayList();
            for (UsuarioFila f : todos) {
                boolean okTexto  = texto.isBlank() ||
                        f.getNombre().toLowerCase().contains(texto) ||
                        f.getId().toLowerCase().contains(texto);
                boolean okRol    = rol.equals("Todos")    || f.getRol().equals(rol);
                boolean okEstado = estado.equals("Todos") || f.getEstado().equals(estado);
                if (okTexto && okRol && okEstado) filtrada.add(f);
            }
            tabla.setItems(filtrada);
            lblContador.setText("Mostrando: " + filtrada.size() + " / " + todos.size() + " usuarios");
        };

        buscador.textProperty().addListener((o, ov, nv) -> aplicarFiltro.run());
        filtroRol.valueProperty().addListener((o, ov, nv) -> aplicarFiltro.run());
        filtroEstado.valueProperty().addListener((o, ov, nv) -> aplicarFiltro.run());

        // ── Estilo de filas alternadas ─────────────────────────────────────────
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(UsuarioFila item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else {
                    setStyle(getIndex() % 2 == 0
                            ? "-fx-background-color:#FAFAFF;"
                            : "-fx-background-color:#F0F0FA;");
                }
            }
        });

        cuerpo.getChildren().addAll(titulo, sep, barraTop, tabla);
        root.setCenter(cuerpo);

        // Animación entrada
        cuerpo.setOpacity(0); cuerpo.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(500), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        Scene scene = new Scene(root, W, H);
        stage.setScene(scene);
        stage.setTitle("EduObservador — Usuarios");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static <T> TableColumn<UsuarioFila, T> col(String titulo, String prop, double w) {
        TableColumn<UsuarioFila, T> c = new TableColumn<>(titulo);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }

    private static void centrar(Stage s) {
        javafx.geometry.Rectangle2D p = Screen.getPrimary().getBounds();
        s.setX((p.getWidth() - W) / 2); s.setY((p.getHeight() - H) / 2);
    }

    private static void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    // ── Helpers adicionales ──────────────────────────────────────────────────

    private static void mostrarInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Información"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    /**
     * Ventana modal de confirmación para reactivar un usuario deshabilitado.
     */
    private static void mostrarDialogoHabilitar(UsuarioFila fila,
                                                UsuarioController usuCtrl,
                                                TableView<UsuarioFila> tabla) {
        Stage dialog = new Stage();
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialog.setTitle("Habilitar usuario");
        dialog.setResizable(false);

        Label icono = new Label("✅");
        icono.setFont(Font.font("Segoe UI", FontWeight.BOLD, 42));

        Label lblTitulo = new Label("¿Reactivar usuario?");
        lblTitulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        lblTitulo.setTextFill(Color.web("#222244"));

        Label lblNombre = new Label(fila.getNombre());
        lblNombre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblNombre.setTextFill(Color.web("#0000CC"));

        Label lblId = new Label("ID: " + fila.getId() + "  ·  " + fila.getRol());
        lblId.setFont(Font.font("Segoe UI", 12));
        lblId.setTextFill(Color.web("#888899"));

        Label lblInfo = new Label("El usuario podrá volver a iniciar sesion\nen el sistema con sus credenciales.");
        lblInfo.setFont(Font.font("Segoe UI", 13));
        lblInfo.setTextFill(Color.web("#555566"));
        lblInfo.setWrapText(true);
        lblInfo.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        VBox textos = new VBox(6, lblTitulo, lblNombre, lblId);
        textos.setAlignment(Pos.CENTER);

        VBox card = new VBox(14, icono, textos, lblInfo);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(32, 40, 24, 40));
        card.setStyle(
                "-fx-background-color:white;" +
                        "-fx-border-color:#CCEECC;" +
                        "-fx-border-width:0 0 1 0;"
        );

        Button btnConfirmar = new Button("  Sí, reactivar");
        Button btnCancelar  = new Button("Cancelar");

        btnConfirmar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        btnConfirmar.setStyle(
                "-fx-background-color:#22AA55;-fx-text-fill:white;" +
                        "-fx-background-radius:8;-fx-cursor:hand;-fx-padding:8 22 8 22;"
        );
        btnCancelar.setFont(Font.font("Segoe UI", 13));
        btnCancelar.setStyle(
                "-fx-background-color:#EEEEEE;-fx-text-fill:#444444;" +
                        "-fx-background-radius:8;-fx-cursor:hand;-fx-padding:8 18 8 18;"
        );

        HBox botonesBox = new HBox(12, btnConfirmar, btnCancelar);
        botonesBox.setAlignment(Pos.CENTER);
        botonesBox.setPadding(new Insets(20, 32, 24, 32));
        botonesBox.setStyle("-fx-background-color:#F5F5FA;");

        btnCancelar.setOnAction(ev -> dialog.close());
        btnConfirmar.setOnAction(ev -> {
            try {
                usuCtrl.habilitarUsuario(fila.getId());
                fila.estadoProperty().set("Activo");
                tabla.refresh();
                dialog.close();
            } catch (Exception ex) {
                mostrarError("No se pudo reactivar: " + ex.getMessage());
            }
        });

        VBox root = new VBox(card, botonesBox);
        root.setStyle("-fx-background-color:#F5F5FA;");
        dialog.setScene(new Scene(root, 420, 340));
        dialog.showAndWait();
    }

    /**
     * Ventana modal de confirmación estilizada para deshabilitar un usuario.
     */
    private static void mostrarDialogoDeshabilitar(UsuarioFila fila,
                                                   UsuarioController usuCtrl,
                                                   TableView<UsuarioFila> tabla) {
        Stage dialog = new Stage();
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialog.setTitle("Deshabilitar usuario");
        dialog.setResizable(false);

        // ── Ícono de advertencia ──────────────────────────────────────────────
        Label icono = new Label("⚠");
        icono.setFont(Font.font("Segoe UI", FontWeight.BOLD, 42));
        icono.setTextFill(Color.web("#CC3333"));

        // ── Textos ────────────────────────────────────────────────────────────
        Label lblTitulo = new Label("¿Deshabilitar usuario?");
        lblTitulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        lblTitulo.setTextFill(Color.web("#222244"));

        Label lblNombre = new Label(fila.getNombre());
        lblNombre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblNombre.setTextFill(Color.web("#0000CC"));

        Label lblId = new Label("ID: " + fila.getId() + "  ·  " + fila.getRol());
        lblId.setFont(Font.font("Segoe UI", 12));
        lblId.setTextFill(Color.web("#888899"));

        Label lblInfo = new Label("El usuario no podrá iniciar sesión.\nSu información se conservará en el sistema.");
        lblInfo.setFont(Font.font("Segoe UI", 13));
        lblInfo.setTextFill(Color.web("#555566"));
        lblInfo.setWrapText(true);
        lblInfo.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        VBox textos = new VBox(6, lblTitulo, lblNombre, lblId);
        textos.setAlignment(Pos.CENTER);

        // ── Tarjeta central ───────────────────────────────────────────────────
        VBox card = new VBox(14, icono, textos, lblInfo);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(32, 40, 24, 40));
        card.setStyle(
                "-fx-background-color:white;" +
                        "-fx-background-radius:0;" +
                        "-fx-border-color:#FFDDDD;" +
                        "-fx-border-width:0 0 1 0;"
        );

        // ── Botones ───────────────────────────────────────────────────────────
        Button btnConfirmar = new Button("  Sí, deshabilitar");
        Button btnCancelar  = new Button("Cancelar");

        btnConfirmar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        btnConfirmar.setStyle(
                "-fx-background-color:#CC3333;-fx-text-fill:white;" +
                        "-fx-background-radius:8;-fx-cursor:hand;-fx-padding:8 22 8 22;"
        );
        btnCancelar.setFont(Font.font("Segoe UI", 13));
        btnCancelar.setStyle(
                "-fx-background-color:#EEEEEE;-fx-text-fill:#444444;" +
                        "-fx-background-radius:8;-fx-cursor:hand;-fx-padding:8 18 8 18;"
        );

        HBox botonesBox = new HBox(12, btnConfirmar, btnCancelar);
        botonesBox.setAlignment(Pos.CENTER);
        botonesBox.setPadding(new Insets(20, 32, 24, 32));
        botonesBox.setStyle("-fx-background-color:#F5F5FA;");

        btnCancelar.setOnAction(ev -> dialog.close());
        btnConfirmar.setOnAction(ev -> {
            try {
                usuCtrl.deshabilitarUsuario(fila.getId());
                fila.estadoProperty().set("Inactivo");
                tabla.refresh();
                dialog.close();
            } catch (Exception ex) {
                mostrarError("No se pudo deshabilitar: " + ex.getMessage());
            }
        });

        VBox root = new VBox(card, botonesBox);
        root.setStyle("-fx-background-color:#F5F5FA;");

        dialog.setScene(new Scene(root, 420, 340));
        dialog.showAndWait();
    }

    /**
     * Diálogo modal rediseñado para editar los datos de un usuario.
     * Muestra todos los campos editables según el rol, con estilos visuales
     * coherentes con la aplicación.
     */
    private static void mostrarDialogoEditar(UsuarioFila fila,
                                             UsuarioController usuCtrl,
                                             javafx.collections.ObservableList<UsuarioFila> todos,
                                             TableView<UsuarioFila> tabla) {

        // ── Ventana ──────────────────────────────────────────────────────────
        Stage dialog = new Stage();
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialog.setTitle("Editar usuario");
        dialog.setResizable(false);

        // ── Encabezado ───────────────────────────────────────────────────────
        String rolColor = switch (fila.getRol()) {
            case "COORDINADOR" -> "#0000CC";
            case "DOCENTE"     -> "#1E90FF";
            case "ESTUDIANTE"  -> "#FF8C00";
            default            -> "#555555";
        };

        VBox header = new VBox(4);
        header.setPadding(new Insets(22, 28, 18, 28));
        header.setStyle("-fx-background-color:" + rolColor + ";");

        Label lblTitulo = new Label("✏  Editar Usuario");
        lblTitulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        lblTitulo.setTextFill(Color.WHITE);

        Label lblSub = new Label(fila.getNombre() + "  ·  " + fila.getId());
        lblSub.setFont(Font.font("Segoe UI", 13));
        lblSub.setTextFill(Color.web("#DDEEFF"));

        Label badgeRol = new Label(fila.getRol());
        badgeRol.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        badgeRol.setTextFill(Color.WHITE);
        badgeRol.setPadding(new Insets(2, 10, 2, 10));
        badgeRol.setStyle("-fx-background-color:rgba(255,255,255,0.25);-fx-background-radius:8;");

        header.getChildren().addAll(lblTitulo, lblSub, badgeRol);

        // ── Formulario ───────────────────────────────────────────────────────
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(14);
        grid.setPadding(new Insets(28, 32, 10, 32));

        String fieldStyle =
                "-fx-background-color:white;" +
                        "-fx-border-color:#CCCCEE;" +
                        "-fx-border-radius:6;" +
                        "-fx-background-radius:6;" +
                        "-fx-font-size:13px;" +
                        "-fx-padding:6 10 6 10;";
        String labelStyle = "-fx-font-size:12px;-fx-text-fill:#444466;-fx-font-weight:bold;";

        // Separador visual de sección
        java.util.function.Supplier<Label> secLabel = () -> {
            Label s = new Label("Datos generales");
            s.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            s.setTextFill(Color.web("#9999BB"));
            return s;
        };

        // Campos comunes
        Label lNombre = new Label("Nombre completo"); lNombre.setStyle(labelStyle);
        TextField tfNombre = new TextField(fila.getNombre());
        tfNombre.setStyle(fieldStyle); tfNombre.setPrefWidth(310);

        Label lCorreo = new Label("Correo electrónico"); lCorreo.setStyle(labelStyle);
        TextField tfCorreo = new TextField(fila.getCorreo());
        tfCorreo.setStyle(fieldStyle); tfCorreo.setPrefWidth(310);

        Label lContrasena = new Label("Nueva contraseña"); lContrasena.setStyle(labelStyle);
        Label lContrasenaHint = new Label("(dejar en blanco para no cambiar)");
        lContrasenaHint.setFont(Font.font("Segoe UI", 10));
        lContrasenaHint.setTextFill(Color.web("#AAAACC"));
        PasswordField tfContrasena = new PasswordField();
        tfContrasena.setPromptText("••••••••");
        tfContrasena.setStyle(fieldStyle); tfContrasena.setPrefWidth(310);
        VBox contrasenaBox = new VBox(2, tfContrasena, lContrasenaHint);

        Label secGen = secLabel.get();
        grid.add(secGen,       0, 0, 2, 1);
        grid.add(lNombre,      0, 1); grid.add(tfNombre,    1, 1);
        grid.add(lCorreo,      0, 2); grid.add(tfCorreo,    1, 2);
        grid.add(lContrasena,  0, 3); grid.add(contrasenaBox, 1, 3);

        // Campos específicos según rol
        TextField tfCampo1 = new TextField();
        TextField tfCampo2 = new TextField();
        tfCampo1.setStyle(fieldStyle); tfCampo1.setPrefWidth(310);
        tfCampo2.setStyle(fieldStyle); tfCampo2.setPrefWidth(310);

        String extra = fila.getExtra();
        switch (fila.getRol()) {
            case "ESTUDIANTE" -> {
                String grado = "", cod = "";
                if (extra.contains("Grado: ") && extra.contains(" | Cód: ")) {
                    grado = extra.replace("Grado: ", "").split("\\| Cód: ")[0].trim();
                    cod   = extra.split("\\| Cód: ")[1].trim();
                }
                tfCampo1.setText(grado);
                tfCampo2.setText(cod);

                Label secEst = new Label("Datos académicos");
                secEst.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                secEst.setTextFill(Color.web("#9999BB"));
                Label lGrado = new Label("Grado"); lGrado.setStyle(labelStyle);
                Label lCod   = new Label("Código estudiantil"); lCod.setStyle(labelStyle);

                grid.add(secEst, 0, 4, 2, 1);
                grid.add(lGrado, 0, 5); grid.add(tfCampo1, 1, 5);
                grid.add(lCod,   0, 6); grid.add(tfCampo2, 1, 6);
            }
            case "DOCENTE" -> {
                String area = extra.replace("Área: ", "").trim();
                tfCampo1.setText(area);

                Label secDoc = new Label("Datos académicos");
                secDoc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                secDoc.setTextFill(Color.web("#9999BB"));
                Label lArea = new Label("Área de enseñanza"); lArea.setStyle(labelStyle);

                grid.add(secDoc, 0, 4, 2, 1);
                grid.add(lArea, 0, 5); grid.add(tfCampo1, 1, 5);
            }
            case "COORDINADOR" -> {
                String dep = extra.replace("Dependencia: ", "").trim();
                tfCampo1.setText(dep);

                Label secCoo = new Label("Datos institucionales");
                secCoo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                secCoo.setTextFill(Color.web("#9999BB"));
                Label lDep = new Label("Dependencia"); lDep.setStyle(labelStyle);

                grid.add(secCoo, 0, 4, 2, 1);
                grid.add(lDep,   0, 5); grid.add(tfCampo1, 1, 5);
            }
        }

        // ── Botones ──────────────────────────────────────────────────────────
        Button btnGuardar  = new Button("  Guardar cambios");
        Button btnCancelar = new Button("Cancelar");

        btnGuardar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        btnGuardar.setStyle(
                "-fx-background-color:" + rolColor + ";" +
                        "-fx-text-fill:white;-fx-background-radius:8;" +
                        "-fx-cursor:hand;-fx-padding:8 22 8 22;"
        );
        btnCancelar.setFont(Font.font("Segoe UI", 13));
        btnCancelar.setStyle(
                "-fx-background-color:#EEEEEE;-fx-text-fill:#444444;" +
                        "-fx-background-radius:8;-fx-cursor:hand;-fx-padding:8 18 8 18;"
        );

        HBox botonesBox = new HBox(12, btnGuardar, btnCancelar);
        botonesBox.setAlignment(Pos.CENTER_RIGHT);
        botonesBox.setPadding(new Insets(16, 32, 24, 32));

        // ── Layout final ─────────────────────────────────────────────────────
        VBox root = new VBox(header, grid, botonesBox);
        root.setStyle("-fx-background-color:#F5F5FA;");

        Scene scene = new Scene(root);
        dialog.setScene(scene);

        // ── Acciones ─────────────────────────────────────────────────────────
        btnCancelar.setOnAction(e -> dialog.close());

        btnGuardar.setOnAction(e -> {
            try {
                String c1  = tfCampo1.getText().isBlank()    ? null : tfCampo1.getText().trim();
                String c2  = tfCampo2.getText().isBlank()    ? null : tfCampo2.getText().trim();
                String pwd = tfContrasena.getText().isBlank() ? null : tfContrasena.getText().trim();
                usuCtrl.editarUsuario(fila.getId(), tfNombre.getText(), tfCorreo.getText(), c1, c2, pwd);

                fila.nombreProperty().set(tfNombre.getText().isBlank() ? fila.getNombre() : tfNombre.getText().trim());
                fila.correoProperty().set(tfCorreo.getText().isBlank() ? fila.getCorreo() : tfCorreo.getText().trim());

                String nuevoExtra = switch (fila.getRol()) {
                    case "ESTUDIANTE"  -> "Grado: " + (c1 != null ? c1 : "") + " | Cód: " + (c2 != null ? c2 : "");
                    case "DOCENTE"     -> "Área: "  + (c1 != null ? c1 : "");
                    case "COORDINADOR" -> "Dependencia: " + (c1 != null ? c1 : "");
                    default            -> fila.getExtra();
                };
                fila.extraProperty().set(nuevoExtra);
                tabla.refresh();
                dialog.close();
            } catch (Exception ex) {
                mostrarError("No se pudo guardar los cambios: " + ex.getMessage());
            }
        });

        dialog.showAndWait();
    }

    // ── DTO de fila ───────────────────────────────────────────────────────────
    public static class UsuarioFila {
        private final javafx.beans.property.SimpleStringProperty id, nombre, correo, rol, extra, estado;
        public UsuarioFila(String id, String nombre, String correo,
                           String rol, String extra, String estado) {
            this.id     = new javafx.beans.property.SimpleStringProperty(id);
            this.nombre = new javafx.beans.property.SimpleStringProperty(nombre);
            this.correo = new javafx.beans.property.SimpleStringProperty(correo);
            this.rol    = new javafx.beans.property.SimpleStringProperty(rol);
            this.extra  = new javafx.beans.property.SimpleStringProperty(extra);
            this.estado = new javafx.beans.property.SimpleStringProperty(estado);
        }
        public String getId()     { return id.get(); }
        public String getNombre() { return nombre.get(); }
        public String getCorreo() { return correo.get(); }
        public String getRol()    { return rol.get(); }
        public String getExtra()  { return extra.get(); }
        public String getEstado() { return estado.get(); }

        public javafx.beans.property.SimpleStringProperty idProperty()     { return id; }
        public javafx.beans.property.SimpleStringProperty nombreProperty() { return nombre; }
        public javafx.beans.property.SimpleStringProperty correoProperty() { return correo; }
        public javafx.beans.property.SimpleStringProperty rolProperty()    { return rol; }
        public javafx.beans.property.SimpleStringProperty extraProperty()  { return extra; }
        public javafx.beans.property.SimpleStringProperty estadoProperty() { return estado; }
    }
}