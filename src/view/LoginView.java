package view;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import view.Coordinador.CoordinadorViewInicio;

/**
 * Pantalla de inicio de sesión de EduObservador.
 *
 * <p>Es lo primero que ve el usuario al abrir la aplicación. Muestra un
 * formulario con campos de usuario y contraseña, un toggle de "Recuérdame"
 * y el botón para ingresar. Además tiene un fondo animado con efecto parallax
 * para darle un poco de vida a la bienvenida.</p>
 *
 * <p>Cuando el usuario hace clic en "Ingresar", esta clase consulta la base de
 * datos, verifica las credenciales y abre el menú que corresponde según el rol
 * (Coordinador, Docente o Estudiante).</p>
 *
 * @author EduObservador
 * @version 4.0
 */
public class LoginView extends Application {

    private static final String AZUL_CAMPO  = "#5B7BFF";
    private static final String AZUL_BOTON  = "#2B4EFF";
    private static final String AZUL_TOGGLE = "#4A5FE8";
    private static final String COLOR_CARD  = "#FAFBFF";

    private static final double W      = 1600;
    private static final double H      = 900;
    private static final double CARD_W = 920;
    private static final double CARD_H = 480;
    private static final double IMG_W  = 500;

    /** Permite lanzar la vista de login de forma independiente (modo standalone). */
    public static void main(String[] args) { launch(args); }

    /**
     * Punto de entrada de JavaFX cuando se usa esta clase como aplicación principal.
     * Simplemente delega en {@link #mostrar(Stage)}.
     *
     * @param primaryStage ventana principal que provee JavaFX
     */
    @Override
    public void start(Stage primaryStage) { mostrar(primaryStage); }

    /**
     * Construye y muestra la pantalla de login en la ventana indicada.
     *
     * <p>Arma toda la interfaz: el fondo con animación parallax, la tarjeta
     * central con imagen decorativa a la izquierda y el formulario a la derecha,
     * y una animación de entrada suave al cargar.</p>
     *
     * <p>La ventana se centra en pantalla y se bloquea para que no se pueda
     * mover ni redimensionar, manteniendo el diseño intacto.</p>
     *
     * @param stage la ventana donde se va a mostrar el login
     */
    public static void mostrar(Stage stage) {

        // ── Raíz ──────────────────────────────────────────────────────────────
        StackPane root = new StackPane();
        root.setPrefSize(W, H);
        root.setStyle("-fx-background-color:#C8DCFF;");
        root.setClip(new Rectangle(W, H));

        // Fondo sobredimensionado con parallax
        double bgW = W * 1.45, bgH = H * 1.45;
        ImageView imgFondo = loadImg("fondo.png", bgW, bgH, false);
        imgFondo.setTranslateY(40);
        TranslateTransition parallax = new TranslateTransition(Duration.seconds(9), imgFondo);
        parallax.setFromX(-25); parallax.setToX(25);
        parallax.setAutoReverse(true);
        parallax.setCycleCount(Animation.INDEFINITE);
        parallax.setInterpolator(Interpolator.EASE_BOTH);
        parallax.play();
        root.getChildren().add(imgFondo);

        // ── Tarjeta ───────────────────────────────────────────────────────────
        HBox card = new HBox(0);
        card.setPrefSize(CARD_W, CARD_H);
        card.setMaxSize(CARD_W, CARD_H);
        card.setStyle(
                "-fx-background-color:" + COLOR_CARD + ";"
                        + "-fx-background-radius:22;"
                        + "-fx-effect:dropshadow(gaussian,rgba(0,40,180,0.32),40,0,0,12);"
        );

        // Imagen izquierda
        StackPane imgSide = new StackPane();
        imgSide.setPrefSize(IMG_W, CARD_H);
        imgSide.setMinSize(IMG_W, CARD_H);
        imgSide.setMaxSize(IMG_W, CARD_H);
        ImageView imgCard = loadImg("fondo.png", IMG_W, CARD_H, false);
        Rectangle clipL = new Rectangle(IMG_W, CARD_H);
        clipL.setArcWidth(22); clipL.setArcHeight(22);
        imgCard.setClip(clipL);
        Rectangle coverRight = new Rectangle(20, CARD_H);
        coverRight.setFill(Color.web(COLOR_CARD));
        imgSide.getChildren().addAll(imgCard, coverRight);
        StackPane.setAlignment(coverRight, Pos.CENTER_RIGHT);

        // Formulario derecho
        double formW = CARD_W - IMG_W;
        VBox form = new VBox(16);
        form.setPrefSize(formW, CARD_H);
        form.setMinSize(formW, CARD_H);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(36, 36, 36, 36));
        form.setStyle("-fx-background-color:" + COLOR_CARD + ";-fx-background-radius:0 22 22 0;");

        Label titulo = new Label("Login");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titulo.setTextFill(Color.web("#111133"));
        VBox.setMargin(titulo, new Insets(0, 0, 4, 0));

        TextField     tfUser = new TextField();
        PasswordField pfPass = new PasswordField();
        HBox campoUser = buildField(tfUser, "usuario.png", "Usuario",    30);
        HBox campoPass = buildField(pfPass, "candado.png", "Contraseña", 30);

        // Fila Recuérdame + Recuperar
        Node toggleNode = buildToggleAnimado();
        Label lblRec = new Label("Recuérdame");
        lblRec.setFont(Font.font("Segoe UI", 12));
        lblRec.setTextFill(Color.web("#555577"));
        lblRec.setPadding(new Insets(0, 0, 0, 8));

        Hyperlink lnkRec = new Hyperlink("Recuperar Contraseña");
        lnkRec.setFont(Font.font("Segoe UI", 12));
        lnkRec.setTextFill(Color.web("#555577"));
        lnkRec.setBorder(Border.EMPTY);
        lnkRec.setPadding(Insets.EMPTY);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        HBox filaOpc = new HBox();
        filaOpc.setAlignment(Pos.CENTER_LEFT);
        filaOpc.getChildren().addAll(toggleNode, lblRec, sp, lnkRec);

        Button btnIngresar = buildBoton();
        btnIngresar.setOnAction(e ->
                doLogin(tfUser.getText().trim(), pfPass.getText().trim(), stage));
        pfPass.setOnAction(e -> btnIngresar.fire());
        tfUser.setOnAction(e -> pfPass.requestFocus());

        form.getChildren().addAll(titulo, campoUser, campoPass, filaOpc, btnIngresar);
        card.getChildren().addAll(imgSide, form);

        // Animación entrada
        card.setOpacity(0); card.setTranslateY(24);
        FadeTransition ft = new FadeTransition(Duration.millis(700), card);
        ft.setToValue(1); ft.setInterpolator(Interpolator.EASE_OUT);
        TranslateTransition tt = new TranslateTransition(Duration.millis(700), card);
        tt.setToY(0); tt.setInterpolator(Interpolator.EASE_OUT);
        new ParallelTransition(ft, tt).play();

        StackPane.setAlignment(card, Pos.CENTER);
        root.getChildren().add(card);

        // ── Stage ─────────────────────────────────────────────────────────────
        stage.setScene(new Scene(root, W, H));
        stage.setTitle("");
        stage.setResizable(false);

        Rectangle2D pantalla = Screen.getPrimary().getBounds();
        double fixedX = (pantalla.getWidth()  - W) / 2;
        double fixedY = (pantalla.getHeight() - H) / 2;

        stage.show();

        stage.setX(fixedX);
        stage.setY(fixedY);

        stage.xProperty().addListener((obs, ov, nv) -> {
            if (Math.abs(nv.doubleValue() - fixedX) > 1) stage.setX(fixedX);
        });
        stage.yProperty().addListener((obs, ov, nv) -> {
            if (Math.abs(nv.doubleValue() - fixedY) > 1) stage.setY(fixedY);
        });
    }

    /**
     * Crea el interruptor animado de "Recuérdame".
     *
     * <p>Es un toggle visual (bolita deslizante sobre un fondo redondeado)
     * que cambia de posición y de color cuando el usuario hace clic.
     * De momento es solo visual: no guarda ningún estado de sesión.</p>
     *
     * @return el nodo JavaFX listo para añadir al formulario
     */
    private static Node buildToggleAnimado() {
        double trackW = 46, trackH = 24, ballD = 18;
        double ballOff = (trackH - ballD) / 2;
        double xOff    = ballOff;
        double xOn     = trackW - ballD - ballOff;

        Rectangle track = new Rectangle(trackW, trackH);
        track.setArcWidth(trackH); track.setArcHeight(trackH);
        track.setFill(Color.web(AZUL_TOGGLE));

        Circle ball = new Circle(ballD / 2, Color.WHITE);
        ball.setEffect(new javafx.scene.effect.DropShadow(4, 0, 1, Color.color(0, 0, 0, 0.25)));

        ball.setTranslateX(xOn - trackW / 2 + ballD / 2);

        StackPane toggle = new StackPane(track, ball);
        toggle.setPrefSize(trackW, trackH);
        toggle.setMaxSize(trackW, trackH);
        toggle.setMinSize(trackW, trackH);
        toggle.setCursor(javafx.scene.Cursor.HAND);

        boolean[] isOn = {true};

        toggle.setOnMouseClicked(e -> {
            isOn[0] = !isOn[0];

            TranslateTransition anim = new TranslateTransition(Duration.millis(200), ball);
            anim.setToX(isOn[0]
                    ? xOn  - trackW / 2 + ballD / 2
                    : xOff - trackW / 2 + ballD / 2);
            anim.setInterpolator(Interpolator.EASE_BOTH);
            anim.play();

            String colorDestino = isOn[0] ? AZUL_TOGGLE : "#BBBBCC";
            track.setFill(Color.web(colorDestino));
        });

        return toggle;
    }

    /**
     * Construye un campo de texto con ícono decorativo a la izquierda.
     *
     * <p>Sirve tanto para el campo de usuario como para el de contraseña.
     * El ícono y el campo comparten el mismo fondo azul redondeado para
     * que parezcan una sola unidad visual.</p>
     *
     * @param ctrl     el control de texto que irá dentro (TextField o PasswordField)
     * @param icon     nombre del archivo de imagen que se usará como ícono
     * @param hint     texto de placeholder que aparece cuando el campo está vacío
     * @param iconSize tamaño en píxeles del ícono
     * @return el contenedor HBox con el ícono y el campo listos para usar
     */
    private static HBox buildField(TextInputControl ctrl, String icon,
                                   String hint, double iconSize) {
        HBox hb = new HBox(0);
        hb.setAlignment(Pos.CENTER_LEFT);
        hb.setPrefHeight(46);
        hb.setMaxWidth(Double.MAX_VALUE);
        hb.setStyle("-fx-background-color:" + AZUL_CAMPO + ";-fx-background-radius:23;");

        ImageView iv = loadImg(icon, iconSize, iconSize, true);
        HBox iconBox = new HBox(iv);
        iconBox.setAlignment(Pos.CENTER);
        iconBox.setPrefWidth(54); iconBox.setPrefHeight(46);

        ctrl.setPromptText(hint);
        ctrl.setPrefHeight(46);
        ctrl.setMaxWidth(Double.MAX_VALUE);
        ctrl.setStyle(
                "-fx-background-color:transparent;"
                        + "-fx-text-fill:white;"
                        + "-fx-prompt-text-fill:rgba(255,255,255,0.82);"
                        + "-fx-font-size:14px;"
                        + "-fx-font-family:'Segoe UI';"
                        + "-fx-padding:0 14 0 0;"
        );
        HBox.setHgrow(ctrl, Priority.ALWAYS);
        hb.getChildren().addAll(iconBox, ctrl);
        return hb;
    }

    /**
     * Crea el botón "Ingresar" con sus efectos de hover y clic.
     *
     * <p>El botón se oscurece un poco cuando el ratón pasa por encima
     * y se encoge ligeramente al presionarlo, dando sensación de que
     * realmente se aprieta algo.</p>
     *
     * @return el botón configurado, sin listener de acción (se añade fuera)
     */
    private static Button buildBoton() {
        Button b = new Button("Ingresar");
        b.setPrefWidth(Double.MAX_VALUE);
        b.setPrefHeight(46);
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        b.setTextFill(Color.WHITE);
        b.setStyle("-fx-background-color:" + AZUL_BOTON
                + ";-fx-background-radius:23;-fx-cursor:hand;");
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle().replace(AZUL_BOTON, "#1A3AEE")));
        b.setOnMouseExited(e  -> b.setStyle(b.getStyle().replace("#1A3AEE", AZUL_BOTON)));
        b.setOnMousePressed(e  -> scaleNode(b, 0.97));
        b.setOnMouseReleased(e -> scaleNode(b, 1.00));
        return b;
    }

    /**
     * Carga una imagen desde los recursos de la aplicación.
     *
     * <p>Primero busca el archivo con ruta absoluta desde la raíz de recursos
     * ({@code /nombre}), y si no lo encuentra, intenta cargarlo desde el
     * classpath directamente. Si en ningún caso lo encuentra, devuelve un
     * ImageView vacío sin lanzar ningún error visible al usuario.</p>
     *
     * @param name  nombre del archivo de imagen (ej. {@code "candado.png"})
     * @param w     ancho deseado en píxeles
     * @param h     alto deseado en píxeles
     * @param ratio {@code true} para mantener proporciones originales al escalar
     * @return el ImageView con la imagen cargada, o vacío si no se encontró
     */
    private static ImageView loadImg(String name, double w, double h, boolean ratio) {
        ImageView iv = new ImageView();
        try {
            var url = LoginView.class.getResource("/" + name);
            if (url == null) url = LoginView.class.getClassLoader().getResource(name);
            if (url != null) iv.setImage(new Image(url.toExternalForm()));
        } catch (Exception ignored) {}
        iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(ratio);
        return iv;
    }

    /**
     * Aplica una animación de escala a cualquier nodo de la interfaz.
     *
     * <p>Se usa para dar retroalimentación visual al presionar botones:
     * el nodo se encoge o crece suavemente en el tiempo indicado.</p>
     *
     * @param n el nodo que se va a animar
     * @param v el factor de escala destino (p.ej. {@code 0.97} para encoger levemente)
     */
    private static void scaleNode(Node n, double v) {
        ScaleTransition s = new ScaleTransition(Duration.millis(80), n);
        s.setToX(v); s.setToY(v); s.play();
    }

    /**
     * Verifica las credenciales del usuario contra la base de datos y,
     * si son correctas, abre el menú principal que le corresponde según su rol.
     *
     * <p>Primero valida que ningún campo esté vacío. Luego consulta la base de
     * datos PostgreSQL. Si el usuario no existe o la contraseña no coincide,
     * muestra un mensaje de error. Si todo está bien, construye toda la capa
     * MVC (repositorios, servicios y controladores) y abre la vista del rol.</p>
     *
     * @param user  identificador de usuario ingresado en el formulario
     * @param pass  contraseña ingresada en el formulario
     * @param stage la ventana actual, que se reutiliza para mostrar el menú principal
     */
    private static void doLogin(String user, String pass, Stage stage) {
        if (user.isEmpty() || pass.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Campos vacíos",
                    "Ingresa tu usuario y contraseña.");
            return;
        }

        repository.PostgreSQLUsuarioRepository usuarioRepo =
                new repository.PostgreSQLUsuarioRepository();
        model.Usuario usuario = usuarioRepo.buscarPorIdYContrasena(user, pass);

        if (usuario == null) {
            showAlert(Alert.AlertType.ERROR, "Acceso denegado",
                    "Usuario o contraseña incorrectos.");
            return;
        }

        // Cablear toda la capa MVC con PostgreSQL
        repository.PostgreSQLObservacionRepository obsRepo =
                new repository.PostgreSQLObservacionRepository(usuarioRepo);

        service.UsuarioService usuarioService =
                new service.UsuarioService(usuarioRepo);
        service.ObservacionService obsService =
                new service.ObservacionService(obsRepo);

        controller.UsuarioController usuCtrl =
                new controller.UsuarioController(usuarioService);
        controller.ObservacionController obsCtrl =
                new controller.ObservacionController(obsService);

        abrirMenuPrincipal(usuario, usuCtrl, obsCtrl, stage);
    }

    /**
     * Redirige al usuario hacia la vista principal de su rol.
     *
     * <p>Dependiendo de si el usuario es Coordinador, Docente o Estudiante,
     * abre la pantalla de inicio correspondiente. Si el rol no se reconoce,
     * muestra una advertencia en lugar de romper silenciosamente.</p>
     *
     * @param usuario  el usuario autenticado con su rol ya asignado
     * @param usuCtrl  controlador de usuarios para pasar a la nueva vista
     * @param obsCtrl  controlador de observaciones para pasar a la nueva vista
     * @param stage    la ventana donde se abrirá el menú principal
     */
    private static void abrirMenuPrincipal(model.Usuario usuario,
                                           controller.UsuarioController usuCtrl,
                                           controller.ObservacionController obsCtrl,
                                           Stage stage) {
        switch (usuario.getRol()) {
            case "COORDINADOR":
                CoordinadorViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl);
                break;
            case "DOCENTE":
                view.Docente.DocenteViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl);
                break;
            case "ESTUDIANTE":
                view.Estudiante.EstudianteViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl);
                break;
            default:
                showAlert(Alert.AlertType.WARNING, "Rol desconocido",
                        "No se reconoce el rol: " + usuario.getRol());
        }
    }

    /**
     * Muestra un diálogo de alerta con el tipo, título y mensaje indicados.
     *
     * <p>Se usa para informar al usuario sobre errores, advertencias o cualquier
     * situación que requiera su atención antes de continuar.</p>
     *
     * @param t      tipo de alerta ({@code ERROR}, {@code WARNING}, {@code INFORMATION})
     * @param titulo texto que aparece en la barra de título del diálogo
     * @param msg    mensaje principal que verá el usuario
     */
    private static void showAlert(Alert.AlertType t, String titulo, String msg) {
        Alert a = new Alert(t);
        a.setTitle(titulo); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
