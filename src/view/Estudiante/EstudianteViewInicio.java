package view.Estudiante;

import controller.ObservacionController;
import controller.UsuarioController;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import view.LoginView;
import model.Estudiante;
import model.Usuario;

/**
 * Pantalla de inicio del Estudiante en EduObservador.
 *
 * <p>Es la vista principal que ve el estudiante después de iniciar sesión.
 * Muestra un saludo personalizado, una tarjeta con sus datos de perfil
 * (grado, código y correo) y únicamente el módulo de "Mi Hoja de Vida",
 * que es lo único a lo que tiene acceso.</p>
 *
 * <p>Esta restricción es intencional: según el RF7, el estudiante solo puede
 * consultar sus propias observaciones y no puede ver información de otros
 * estudiantes ni registrar nada.</p>
 *
 * <p>Solo puede acceder un usuario con rol {@code ESTUDIANTE}. Si se intenta
 * abrir con otro rol, se muestra un error y la vista no se carga.</p>
 *
 * @author EduObservador
 * @version 4.0
 */
public class EstudianteViewInicio {

    private static final String GRIS_FONDO     = "#F0F0F0";
    private static final String COLOR_HOJAVIDA = "#7B2FBE";   // morado distintivo del rol
    private static final String COLOR_VOLVER   = "#888888";
    private static final double W = 1950, H = 1090;

    /**
     * Construye y muestra la pantalla de inicio del Estudiante.
     *
     * <p>Arma la interfaz completa: barra de navegación morada, saludo con el
     * nombre del estudiante, tarjeta con sus datos de perfil, y los botones de
     * módulos disponibles. Incluye una animación de entrada suave. La ventana
     * se centra en pantalla y no se puede redimensionar.</p>
     *
     * <p>Si el {@code usuario} no es una instancia de {@link Estudiante},
     * se muestra un mensaje de error y el método termina sin mostrar nada.</p>
     *
     * @param stage    ventana donde se mostrará la vista
     * @param usuario  usuario autenticado (debe ser un Estudiante)
     * @param usuCtrl  controlador de usuarios, para pasarlo a las subvistas
     * @param obsCtrl  controlador de observaciones, para consultar la hoja de vida
     */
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
        root.setTop(buildNavbar(estudiante, stage, obsCtrl, usuCtrl, usuario));

        VBox cuerpo = new VBox(30);
        cuerpo.setAlignment(Pos.TOP_LEFT);
        cuerpo.setPadding(new Insets(40, 60, 40, 60));

        Label lblBienvenida = new Label("Bienvenid@, " + estudiante.getNombreCompleto());
        lblBienvenida.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lblBienvenida.setTextFill(Color.web("#111133"));

        HBox perfilCard = buildPerfilCard(estudiante);

        Separator sep = new Separator();
        sep.setMaxWidth(Double.MAX_VALUE);

        Label lblSubtitulo = new Label("Módulos disponibles");
        lblSubtitulo.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 17));
        lblSubtitulo.setTextFill(Color.web("#333355"));

        GridPane grid = buildGrid(stage, usuario, usuCtrl, obsCtrl);

        cuerpo.getChildren().addAll(lblBienvenida, perfilCard, sep, lblSubtitulo, grid);
        root.setCenter(cuerpo);

        cuerpo.setOpacity(0); cuerpo.setTranslateY(20);
        FadeTransition ft = new FadeTransition(Duration.millis(600), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(600), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("EduObservador — Estudiante");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    /**
     * Construye la barra de navegación personalizada para el Estudiante.
     *
     * <p>A diferencia de los otros roles, esta barra se construye directamente
     * aquí (no usa {@link view.NavbarHelper#buildGeneric}) porque tiene un diseño
     * más simple. Incluye solo dos opciones: Inicio y Mi Hoja de Vida, además del
     * avatar con menú de cierre de sesión.</p>
     *
     * @param estudiante el estudiante autenticado (para mostrar su nombre)
     * @param stage      ventana principal
     * @param obsCtrl    controlador de observaciones
     * @param usuCtrl    controlador de usuarios
     * @param usuario    usuario autenticado (para pasarlo a las subvistas)
     * @return el HBox con la barra de navegación lista
     */
    private static HBox buildNavbar(Estudiante estudiante, Stage stage,
                                    ObservacionController obsCtrl,
                                    UsuarioController usuCtrl, Usuario usuario) {
        String MORADO_NAV = "#6A1AAA";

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

        Label navInicio = navItem("Inicio", true);
        Label navHoja   = navItem("Mi Hoja de Vida", false);

        navInicio.setOnMouseClicked(e -> EstudianteViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl));
        navHoja.setOnMouseClicked(e   -> EstudianteHojaVidaView.mostrar(stage, usuario, usuCtrl, obsCtrl));

        Region spacerRight = new Region();
        spacerRight.setPrefWidth(24);

        // Avatar circular con borde blanco
        double fotoR = 18, bordeW = 2.5;
        Circle fondoBlanco = new Circle(fotoR + bordeW); fondoBlanco.setFill(Color.WHITE);
        ImageView fotoPerfil = loadImg("usuario.png", fotoR * 2, fotoR * 2, false);
        Circle clipFoto = new Circle(fotoR, fotoR, fotoR);
        fotoPerfil.setClip(clipFoto);
        Circle borde = new Circle(fotoR + bordeW);
        borde.setFill(Color.TRANSPARENT); borde.setStroke(Color.WHITE); borde.setStrokeWidth(bordeW);
        StackPane fotoConBorde = new StackPane(fondoBlanco, fotoPerfil, borde);
        fotoConBorde.setPrefSize((fotoR + bordeW) * 2, (fotoR + bordeW) * 2);

        Label lblNombre = new Label(estudiante.getNombreCompleto());
        lblNombre.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblNombre.setTextFill(Color.WHITE);

        ImageView flecha = loadImg("flecha al lado de la foto.png", 16, 16, true);

        HBox perfilBox = new HBox(8, fotoConBorde, lblNombre, flecha);
        perfilBox.setAlignment(Pos.CENTER);
        perfilBox.setCursor(javafx.scene.Cursor.HAND);

        ContextMenu menuPerfil = new ContextMenu();
        MenuItem itemCerrar = new MenuItem("Cerrar sesión");
        itemCerrar.setOnAction(e -> LoginView.mostrar(stage));
        menuPerfil.getItems().add(itemCerrar);
        perfilBox.setOnMouseClicked(e -> menuPerfil.show(perfilBox, Side.BOTTOM, 0, 0));

        nav.getChildren().addAll(logo, appName, spacerLeft, navInicio, navHoja, spacerRight, perfilBox);
        return nav;
    }

    /**
     * Crea una etiqueta estilizada para usar como ítem en la barra de navegación del Estudiante.
     *
     * @param texto  texto que se mostrará
     * @param activo {@code true} si esta es la sección actual (se subraya para indicarlo)
     * @return la etiqueta con estilos y efecto de hover aplicados
     */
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

    /**
     * Construye la tarjeta que muestra los datos del perfil del estudiante.
     *
     * <p>Muestra un ícono de graduado y, al lado, el nombre completo,
     * documento, grado, código estudiantil y correo. Es una tarjeta
     * informativa, no editable.</p>
     *
     * @param est el estudiante cuyos datos se van a mostrar
     * @return el HBox con la tarjeta de perfil lista para añadir al layout
     */
    private static HBox buildPerfilCard(Estudiante est) {
        HBox card = new HBox(20);
        card.setPadding(new Insets(16, 24, 16, 24));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(600);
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

        Label lblId = new Label("Documento: " + est.getId()
                + "   |   Grado: " + est.getGrado()
                + "   |   Código: " + est.getCodigoEstudiantil());
        lblId.setFont(Font.font("Segoe UI", 13));
        lblId.setTextFill(Color.web("#555577"));

        Label lblCorreo = new Label("Correo: " + est.getCorreo());
        lblCorreo.setFont(Font.font("Segoe UI", 13));
        lblCorreo.setTextFill(Color.web("#555577"));

        datos.getChildren().addAll(lblNombre, lblId, lblCorreo);
        card.getChildren().addAll(icono, datos);
        return card;
    }

    /**
     * Construye la cuadrícula con los módulos disponibles para el Estudiante.
     *
     * <p>Solo aparecen dos botones: "Mi Hoja de Vida" y "Cerrar sesión",
     * reflejando que el estudiante tiene acceso limitado al sistema.
     * Los botones aparecen con una animación de entrada escalonada.</p>
     *
     * @param stage    ventana principal
     * @param usuario  usuario autenticado
     * @param usuCtrl  controlador de usuarios
     * @param obsCtrl  controlador de observaciones
     * @return el GridPane con los dos botones configurados
     */
    private static GridPane buildGrid(Stage stage, Usuario usuario,
                                      UsuarioController usuCtrl, ObservacionController obsCtrl) {
        GridPane grid = new GridPane();
        grid.setHgap(40); grid.setVgap(40);
        grid.setAlignment(Pos.TOP_LEFT);
        double BW = 300, BH = 170;

        StackPane btnHoja   = buildBoton("Mi Hoja\nde Vida", "Historial.png",  COLOR_HOJAVIDA, BW, BH);
        StackPane btnVolver = buildBoton("Cerrar sesión",    "volver.png",      COLOR_VOLVER,   BW, BH);

        btnHoja.setOnMouseClicked(e   -> EstudianteHojaVidaView.mostrar(stage, usuario, usuCtrl, obsCtrl));
        btnVolver.setOnMouseClicked(e -> LoginView.mostrar(stage));

        grid.add(btnHoja,   0, 0);
        grid.add(btnVolver, 1, 0);

        Node[] nodos = {btnHoja, btnVolver};
        for (int i = 0; i < nodos.length; i++) {
            nodos[i].setOpacity(0); nodos[i].setTranslateY(30);
            int idx = i;
            PauseTransition delay = new PauseTransition(Duration.millis(80L * idx + 200));
            delay.setOnFinished(ev -> {
                FadeTransition f = new FadeTransition(Duration.millis(400), nodos[idx]); f.setToValue(1);
                TranslateTransition t = new TranslateTransition(Duration.millis(400), nodos[idx]); t.setToY(0);
                new ParallelTransition(f, t).play();
            });
            delay.play();
        }
        return grid;
    }

    /**
     * Crea un botón visual con ícono, texto y efectos de interacción.
     *
     * @param texto     etiqueta del botón (puede tener {@code \n} para saltos de línea)
     * @param iconName  nombre del recurso de imagen del ícono
     * @param color     color de fondo en formato hex
     * @param w         ancho del botón en píxeles
     * @param h         alto del botón en píxeles
     * @return el StackPane que representa visualmente el botón
     */
    private static StackPane buildBoton(String texto, String iconName,
                                        String color, double w, double h) {
        Rectangle bg = new Rectangle(w, h);
        bg.setArcWidth(80); bg.setArcHeight(80);
        bg.setFill(Color.web(color));
        bg.setEffect(new DropShadow(14, 0, 4, Color.color(0, 0, 0, 0.22)));

        ImageView icon = loadImg(iconName, 68, 68, true);

        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        lbl.setTextFill(Color.WHITE);
        lbl.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        lbl.setWrapText(true); lbl.setAlignment(Pos.CENTER);

        VBox contenido = new VBox(10, icon, lbl);
        contenido.setAlignment(Pos.CENTER);
        contenido.setMaxSize(w - 20, h - 20);

        StackPane sp = new StackPane(bg, contenido);
        sp.setPrefSize(w, h); sp.setCursor(javafx.scene.Cursor.HAND);

        sp.setOnMouseEntered(e  -> anim(sp, 1.05, 150));
        sp.setOnMouseExited(e   -> anim(sp, 1.00, 150));
        sp.setOnMousePressed(e  -> anim(sp, 0.97,  80));
        sp.setOnMouseReleased(e -> anim(sp, 1.05,  80));
        return sp;
    }

    /**
     * Aplica una animación de escala a un nodo.
     *
     * @param n     el nodo a animar
     * @param scale factor de escala destino
     * @param ms    duración en milisegundos
     */
    private static void anim(Node n, double scale, int ms) {
        ScaleTransition s = new ScaleTransition(Duration.millis(ms), n);
        s.setToX(scale); s.setToY(scale); s.play();
    }

    /**
     * Carga una imagen desde los recursos de la aplicación.
     *
     * <p>Si no encuentra el archivo, devuelve un ImageView vacío sin interrumpir
     * la ejecución del programa.</p>
     *
     * @param name  nombre del archivo
     * @param w     ancho en píxeles
     * @param h     alto en píxeles
     * @param ratio {@code true} para preservar las proporciones originales
     * @return el ImageView con la imagen cargada, o vacío si no se encontró
     */
    private static ImageView loadImg(String name, double w, double h, boolean ratio) {
        ImageView iv = new ImageView();
        try {
            var url = EstudianteViewInicio.class.getResource("/" + name);
            if (url == null) url = EstudianteViewInicio.class.getClassLoader().getResource(name);
            if (url != null) iv.setImage(new Image(url.toExternalForm()));
        } catch (Exception ignored) {}
        iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(ratio);
        return iv;
    }

    /**
     * Centra la ventana en el monitor principal.
     *
     * @param s la ventana que se quiere centrar en pantalla
     */
    private static void centrar(Stage s) {
        Rectangle2D p = Screen.getPrimary().getBounds();
        s.setX((p.getWidth() - W) / 2); s.setY((p.getHeight() - H) / 2);
    }
}
