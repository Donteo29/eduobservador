package view.Docente;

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
import model.Docente;
import model.Usuario;
import view.NavbarHelper;

/**
 * Vista principal del Docente — EduObservador
 * Módulos disponibles:
 *   • Registrar Observación (RF2, RF3, RF4, RF5)
 *   • Historial de Estudiante (RF6)
 */
public class DocenteViewInicio {

    private static final String GRIS_FONDO       = "#F0F0F0";
    private static final String COLOR_OBS        = "#1A5C1A";   // verde oscuro
    private static final String COLOR_HISTORIAL  = "#1E90FF";   // azul
    private static final String COLOR_VOLVER     = "#888888";   // gris
    private static final double W = 1440, H = 900;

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
        root.setTop(NavbarHelper.buildGeneric("Inicio", NavbarHelper.VERDE_NAV, "",
                new NavbarHelper.NavItem[]{
                        new NavbarHelper.NavItem("Inicio",                 () -> DocenteViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                        new NavbarHelper.NavItem("Registrar Observación",  () -> DocenteObservacionesView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                        new NavbarHelper.NavItem("Historial Estudiante",   () -> DocenteHistorialView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                },
                docente.getNombreCompleto(), "", stage));

        VBox cuerpo = new VBox(30);
        cuerpo.setAlignment(Pos.TOP_LEFT);
        cuerpo.setPadding(new Insets(40, 60, 40, 60));

        // Saludo + subtítulo
        Label lblBienvenida = new Label("Bienvenid@, " + docente.getNombreCompleto());
        lblBienvenida.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lblBienvenida.setTextFill(Color.web("#111133"));

        Label lblArea = new Label("Área: " + docente.getArea() + "   |   ID: " + docente.getId());
        lblArea.setFont(Font.font("Segoe UI", 14));
        lblArea.setTextFill(Color.web("#555577"));

        Separator sep = new Separator();
        sep.setMaxWidth(Double.MAX_VALUE);


        // Grid de botones
        GridPane grid = buildGrid(stage, usuario, usuCtrl, obsCtrl);

        cuerpo.getChildren().addAll(lblBienvenida, lblArea, sep, grid);
        root.setCenter(cuerpo);

        // Animación entrada
        cuerpo.setOpacity(0); cuerpo.setTranslateY(20);
        FadeTransition ft = new FadeTransition(Duration.millis(600), cuerpo); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(600), cuerpo); tt.setToY(0);
        new ParallelTransition(ft, tt).play();

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("EduObservador — Docente");
        stage.setResizable(false);
        stage.show();
        centrar(stage);
    }

    private static GridPane buildGrid(Stage stage, Usuario usuario,
                                      UsuarioController usuCtrl, ObservacionController obsCtrl) {
        GridPane grid = new GridPane();
        grid.setHgap(40); grid.setVgap(40);
        grid.setAlignment(Pos.TOP_LEFT);
        double BW = 300, BH = 170;

        StackPane btnObs     = buildBoton("Registrar\nObservación", "Observaciones.png", COLOR_OBS,       BW, BH);
        StackPane btnHist    = buildBoton("Historial de\nEstudiante",  "Historial.png",    COLOR_HISTORIAL, BW, BH);
        StackPane btnVolver  = buildBoton("Cerrar sesión",            "volver.png",        COLOR_VOLVER,    BW, BH);

        btnObs.setOnMouseClicked(e    -> DocenteObservacionesView.mostrar(stage, usuario, usuCtrl, obsCtrl));
        btnHist.setOnMouseClicked(e   -> DocenteHistorialView.mostrar(stage, usuario, usuCtrl, obsCtrl));
        btnVolver.setOnMouseClicked(e -> LoginView.mostrar(stage));

        grid.add(btnObs,    0, 0);
        grid.add(btnHist,   1, 0);
        grid.add(btnVolver, 2, 0);

        // Animación escalonada de aparición
        Node[] nodos = {btnObs, btnHist, btnVolver};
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

    private static void anim(Node n, double scale, int ms) {
        ScaleTransition s = new ScaleTransition(Duration.millis(ms), n);
        s.setToX(scale); s.setToY(scale); s.play();
    }

    private static ImageView loadImg(String name, double w, double h, boolean ratio) {
        ImageView iv = new ImageView();
        try {
            var url = DocenteViewInicio.class.getResource("/" + name);
            if (url == null) url = DocenteViewInicio.class.getClassLoader().getResource(name);
            if (url != null) iv.setImage(new Image(url.toExternalForm()));
        } catch (Exception ignored) {}
        iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(ratio);
        return iv;
    }

    private static void centrar(Stage s) {
        Rectangle2D p = Screen.getPrimary().getBounds();
        s.setX((p.getWidth() - W) / 2); s.setY((p.getHeight() - H) / 2);
    }
}
