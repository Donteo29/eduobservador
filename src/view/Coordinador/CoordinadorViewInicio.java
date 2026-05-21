package view.Coordinador;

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
import model.Coordinador;
import model.Usuario;
import view.*;

/**
 * Pantalla de inicio del Coordinador en EduObservador.
 *
 * <p>Es el menú principal que ve el Coordinador después de iniciar sesión.
 * Muestra un saludo personalizado y una cuadrícula de botones grandes
 * que llevan a cada módulo del sistema: Observaciones, Reportes, Registrar
 * Usuario, Historial de Estudiante, Usuarios y Volver.</p>
 *
 * <p>Solo puede acceder a esta vista un usuario con rol {@code COORDINADOR}.
 * Si se intenta abrir con otro tipo de usuario, se muestra un error y no
 * se carga nada.</p>
 *
 * @author EduObservador
 * @version 4.0
 */
public class CoordinadorViewInicio {

    private static final String GRIS_FONDO          = "#F0F0F0";
    private static final String COLOR_OBSERVACIONES  = "#1A1A7E";
    private static final String COLOR_REPORTES       = "#1E90FF";
    private static final String COLOR_REGISTRAR      = "#00CED1";
    private static final String COLOR_HISTORIAL      = "#32CD32";
    private static final String COLOR_USUARIOS       = "#FF4500";
    private static final String COLOR_VOLVER         = "#FFD700";
    private static final double W = 1440, H = 900;

    /**
     * Muestra la pantalla de inicio del Coordinador en la ventana indicada.
     *
     * <p>Construye el layout completo: barra de navegación arriba, saludo y
     * cuadrícula de módulos en el centro. Incluye una animación de entrada
     * suave al cargar la vista. La ventana queda centrada en pantalla y
     * sin posibilidad de redimensionarse.</p>
     *
     * <p>Si el {@code usuario} no es una instancia de {@link Coordinador},
     * se muestra un mensaje de error y el método termina sin abrir nada.</p>
     *
     * @param stage    ventana donde se mostrará la vista
     * @param usuario  usuario autenticado (debe ser un Coordinador)
     * @param usuCtrl  controlador de usuarios, para pasarlo a las vistas a las que se navega
     * @param obsCtrl  controlador de observaciones, ídem
     */
    public static void mostrar(Stage stage, Usuario usuario,
                               UsuarioController usuCtrl,
                               ObservacionController obsCtrl) {

        if (!(usuario instanceof Coordinador)) {
            new Alert(Alert.AlertType.ERROR, "Solo los coordinadores pueden acceder.").showAndWait();
            return;
        }
        Coordinador coordinador = (Coordinador) usuario;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + GRIS_FONDO + ";");
        root.setTop(NavbarHelper.build("Inicio", coordinador, stage, usuario, usuCtrl, obsCtrl));

        VBox cuerpo = new VBox(30);
        cuerpo.setAlignment(Pos.TOP_LEFT);
        cuerpo.setPadding(new Insets(40, 60, 40, 60));

        Label lblBienvenida = new Label("Bienvenid@, " + coordinador.getNombreCompleto());
        lblBienvenida.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        lblBienvenida.setTextFill(Color.web("#111133"));

        Separator sep = new Separator();
        sep.setMaxWidth(Double.MAX_VALUE);

        GridPane grid = buildGrid(stage, usuario, usuCtrl, obsCtrl);
        cuerpo.getChildren().addAll(lblBienvenida, sep, grid);
        root.setCenter(cuerpo);

        cuerpo.setOpacity(0); cuerpo.setTranslateY(20);
        FadeTransition ft = new FadeTransition(Duration.millis(600), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(600), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("EduObservador — Coordinador");
        stage.setResizable(false);
        stage.show();

        javafx.geometry.Rectangle2D p = Screen.getPrimary().getBounds();
        stage.setX((p.getWidth() - W) / 2);
        stage.setY((p.getHeight() - H) / 2);
    }

    /**
     * Construye la cuadrícula de botones de acceso a los módulos.
     *
     * <p>Cada botón tiene su propio color, ícono y texto. Al hacer clic en uno
     * navega a la vista correspondiente. Los botones aparecen con una animación
     * escalonada (uno tras otro) para que la entrada se vea más dinámica.</p>
     *
     * @param stage    ventana principal (se pasa a las vistas de destino)
     * @param usuario  usuario autenticado
     * @param usuCtrl  controlador de usuarios
     * @param obsCtrl  controlador de observaciones
     * @return el GridPane con los 6 botones de navegación ya configurados
     */
    private static GridPane buildGrid(Stage stage, Usuario usuario,
                                      UsuarioController usuCtrl, ObservacionController obsCtrl) {
        GridPane grid = new GridPane();
        grid.setHgap(40); grid.setVgap(40); grid.setAlignment(Pos.CENTER);
        double W = 280, H = 160;

        StackPane btnObs      = buildBoton("Observaciones",       "Observaciones.png",   COLOR_OBSERVACIONES, W, H);
        StackPane btnRep      = buildBoton("Reportes",            "reportes.png",         COLOR_REPORTES,      W, H);
        StackPane btnReg      = buildBoton("Registrar\nUsuario",  "RegistrarUsuario.png", COLOR_REGISTRAR,     W, H);
        StackPane btnHist     = buildBoton("Historial de\nEstudiante","Historial.png",    COLOR_HISTORIAL,     W, H);
        StackPane btnUsu      = buildBoton("Usuarios",            "Usuarios.png",         COLOR_USUARIOS,      W, H);
        StackPane btnVolver   = buildBoton("Volver",              "volver.png",           COLOR_VOLVER,        W, H);

        btnObs.setOnMouseClicked(e    -> ObservacionesView.mostrar(stage, usuario, usuCtrl, obsCtrl));
        btnRep.setOnMouseClicked(e    -> ReportesView.mostrar(stage, usuario, usuCtrl, obsCtrl));
        btnReg.setOnMouseClicked(e    -> RegistrarUsuarioView.mostrar(stage, usuario, usuCtrl, obsCtrl));
        btnHist.setOnMouseClicked(e   -> HistorialEstudianteView.mostrar(stage, usuario, usuCtrl, obsCtrl));
        btnUsu.setOnMouseClicked(e    -> UsuariosView.mostrar(stage, usuario, usuCtrl, obsCtrl));
        btnVolver.setOnMouseClicked(e -> LoginView.mostrar(stage));

        grid.add(btnObs,    0, 0); grid.add(btnRep,    1, 0); grid.add(btnReg,    2, 0);
        grid.add(btnHist,   0, 1); grid.add(btnUsu,    1, 1); grid.add(btnVolver, 2, 1);

        Node[] nodos = {btnObs, btnRep, btnReg, btnHist, btnUsu, btnVolver};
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
     * Crea un botón visual con ícono, texto, color de fondo y efectos de interacción.
     *
     * <p>Cada botón es en realidad un {@link StackPane} con un rectángulo redondeado
     * de fondo, una imagen y una etiqueta encima. Al pasar el ratón por encima se
     * agranda un poco, y al hacer clic se encoge, imitando el comportamiento de un
     * botón físico.</p>
     *
     * @param texto     texto que aparece debajo del ícono (puede tener saltos de línea con {@code \n})
     * @param iconName  nombre del archivo de imagen que se usará como ícono
     * @param color     color de fondo del botón en formato hex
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
     * Aplica una animación de escala a un nodo en el tiempo indicado.
     *
     * <p>Se usa para los efectos de hover y clic en los botones del menú.</p>
     *
     * @param n     el nodo al que se le aplica la animación
     * @param scale factor de escala destino (mayor que 1 agranda, menor que 1 encoge)
     * @param ms    duración de la animación en milisegundos
     */
    private static void anim(Node n, double scale, int ms) {
        ScaleTransition s = new ScaleTransition(Duration.millis(ms), n);
        s.setToX(scale); s.setToY(scale); s.play();
    }

    /**
     * Carga una imagen desde los recursos de la aplicación.
     *
     * <p>Si el archivo no se encuentra (por nombre incorrecto o recurso faltante),
     * devuelve un ImageView vacío sin lanzar errores visibles al usuario.</p>
     *
     * @param name  nombre del archivo de imagen
     * @param w     ancho en píxeles
     * @param h     alto en píxeles
     * @param ratio {@code true} para mantener las proporciones originales
     * @return el ImageView con la imagen cargada, o vacío si no se encontró
     */
    private static ImageView loadImg(String name, double w, double h, boolean ratio) {
        ImageView iv = new ImageView();
        try {
            var url = CoordinadorViewInicio.class.getResource("/" + name);
            if (url == null) url = CoordinadorViewInicio.class.getClassLoader().getResource(name);
            if (url != null) iv.setImage(new Image(url.toExternalForm()));
        } catch (Exception ignored) {}
        iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(ratio);
        return iv;
    }

    /**
     * Muestra un aviso de que el módulo indicado todavía está en desarrollo.
     *
     * <p>Este método se puede llamar provisionalmente en los botones de módulos
     * que aún no tienen su vista implementada.</p>
     *
     * @param modulo nombre del módulo que se mostrará en el mensaje informativo
     */
    private static void mostrarProximamente(String modulo) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(modulo); a.setHeaderText(null);
        a.setContentText("El módulo \"" + modulo + "\" está en desarrollo.");
        a.showAndWait();
    }
}
