package view;

import controller.ObservacionController;
import controller.UsuarioController;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import model.Coordinador;
import model.Usuario;
import view.Coordinador.*;

/**
 * Barra de navegación compartida para todos los roles de EduObservador.
 *
 * <p>Esta clase es una especie de "fábrica de navbars": todos los roles del sistema
 * (Coordinador, Docente, Estudiante) usan esta misma clase para construir su barra
 * superior, cada uno con sus propios colores, opciones de menú y nombre de usuario.</p>
 *
 * <p>Tiene dos variantes principales:
 * <ul>
 *   <li>{@link #buildGeneric} — versión flexible que sirve para cualquier rol</li>
 *   <li>{@link #build} — versión específica para el Coordinador (mantiene compatibilidad
 *       con todas las vistas que ya la usaban)</li>
 * </ul>
 * </p>
 *
 * @author EduObservador
 * @version 4.0
 */
public class NavbarHelper {

    /** Color de fondo de la navbar del Coordinador (azul institucional). */
    private static final String AZUL_NAV  = "#0000CC";

    /** Color de fondo de la navbar del Docente (verde). Público para que las vistas del Docente puedan usarlo. */
    public  static final String VERDE_NAV = "#1A7A1A";

    /**
     * Representa un ítem de navegación: un texto que aparece en la barra y
     * la acción que se ejecuta cuando el usuario hace clic en él.
     *
     * @param label  el texto que verá el usuario en la barra
     * @param accion lo que pasa cuando hace clic (normalmente abrir una vista)
     */
    public record NavItem(String label, Runnable accion) {}

    /**
     * Construye una barra de navegación genérica que sirve para cualquier rol.
     *
     * <p>La barra incluye:
     * <ul>
     *   <li>El logo y nombre de la aplicación a la izquierda</li>
     *   <li>Los ítems de navegación en el centro</li>
     *   <li>El avatar, nombre del usuario y menú de "Cerrar sesión" a la derecha</li>
     * </ul>
     * El ítem que coincide con {@code seccionActiva} aparece subrayado para que el
     * usuario sepa en qué pantalla está.</p>
     *
     * @param seccionActiva  etiqueta del ítem que debe aparecer subrayado (pantalla actual)
     * @param colorNavbar    color de fondo de la barra en formato hex (ej. {@code "#1A7A1A"})
     * @param rolLabel       texto opcional del rol que aparece junto al nombre de la app
     *                       (puede ser vacío {@code ""} si no se quiere mostrar)
     * @param items          lista de ítems de navegación con su texto y acción asociada
     * @param nombreUsuario  nombre completo que se muestra junto al avatar del perfil
     * @param fotoNombre     nombre del archivo de imagen para el avatar del usuario
     * @param stage          ventana principal (necesaria para "Cerrar sesión", que vuelve al login)
     * @return el HBox con la navbar completamente construida
     */
    public static HBox buildGeneric(String seccionActiva,
                                    String colorNavbar,
                                    String rolLabel,
                                    NavItem[] items,
                                    String nombreUsuario,
                                    String fotoNombre,
                                    Stage stage) {

        HBox nav = new HBox(0);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPrefHeight(56);
        nav.setStyle("-fx-background-color:" + colorNavbar + ";");
        nav.setPadding(new Insets(0, 24, 0, 16));

        // Logo + nombre app
        ImageView logo = loadImg("LogoEduObs.png", 36, 36, true);
        Label appName = new Label(" EduObservador");
        appName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        appName.setTextFill(Color.WHITE);

        if (!rolLabel.isBlank()) {
            Label lblRol = new Label("  " + rolLabel);
            lblRol.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
            lblRol.setTextFill(Color.web("#CCFFCC"));
            nav.getChildren().addAll(logo, appName, lblRol);
        } else {
            nav.getChildren().addAll(logo, appName);
        }

        Region spacerLeft = new Region();
        HBox.setHgrow(spacerLeft, Priority.ALWAYS);
        nav.getChildren().add(spacerLeft);

        // Ítems dinámicos
        for (NavItem item : items) {
            Label lbl = buildNavItem(item.label());
            if (item.label().equals(seccionActiva)) lbl.setUnderline(true);
            lbl.setOnMouseClicked(e -> item.accion().run());
            nav.getChildren().add(lbl);
        }

        Region spacerRight = new Region();
        spacerRight.setPrefWidth(32);
        nav.getChildren().add(spacerRight);

        // Avatar
        double fotoR = 18, bordeW = 2.5;
        Circle fondoBlanco = new Circle(fotoR + bordeW);
        fondoBlanco.setFill(Color.WHITE);

        ImageView fotoPerfil = loadImg(fotoNombre, fotoR * 2, fotoR * 2, false);
        Circle clipFoto = new Circle(fotoR, fotoR, fotoR);
        fotoPerfil.setClip(clipFoto);

        Circle bordePerfil = new Circle(fotoR + bordeW);
        bordePerfil.setFill(Color.TRANSPARENT);
        bordePerfil.setStroke(Color.WHITE);
        bordePerfil.setStrokeWidth(bordeW);

        StackPane fotoConBorde = new StackPane(fondoBlanco, fotoPerfil, bordePerfil);
        fotoConBorde.setPrefSize((fotoR + bordeW) * 2, (fotoR + bordeW) * 2);

        Label lblNombre = new Label(nombreUsuario);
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

        nav.getChildren().add(perfilBox);
        return nav;
    }

    /**
     * Construye la barra de navegación específica para el Coordinador.
     *
     * <p>Es un atajo que configura automáticamente los ítems del menú del Coordinador
     * (Inicio, Observaciones, Usuarios, Historial, Reportes, Registrar) y llama
     * internamente a {@link #buildGeneric}. Se mantiene para no tener que cambiar
     * las vistas del Coordinador que ya la usaban.</p>
     *
     * @param seccionActiva la sección que debe aparecer subrayada en la barra;
     *                      valores válidos: {@code "Inicio"}, {@code "Observaciones"},
     *                      {@code "Usuarios"}, {@code "Historial"}, {@code "Reportes"},
     *                      {@code "Registrar"}
     * @param coordinador   el coordinador autenticado (para mostrar su nombre)
     * @param stage         ventana principal
     * @param usuario       usuario autenticado (se pasa a las demás vistas al navegar)
     * @param usuCtrl       controlador de usuarios
     * @param obsCtrl       controlador de observaciones
     * @return el HBox con la navbar del Coordinador lista para usar
     */
    public static HBox build(String seccionActiva, Coordinador coordinador,
                             Stage stage, Usuario usuario,
                             UsuarioController usuCtrl, ObservacionController obsCtrl) {

        NavItem[] items = {
                new NavItem("Inicio",        () -> CoordinadorViewInicio.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                new NavItem("Observaciones", () -> ObservacionesView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                new NavItem("Usuarios",      () -> UsuariosView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                new NavItem("Historial",     () -> HistorialEstudianteView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                new NavItem("Reportes",      () -> ReportesView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
                new NavItem("Registrar",     () -> RegistrarUsuarioView.mostrar(stage, usuario, usuCtrl, obsCtrl)),
        };

        return buildGeneric(
                seccionActiva,
                AZUL_NAV,
                "",
                items,
                coordinador.getNombreCompleto(),
                "imagen profesora.png",
                stage
        );
    }

    /**
     * Crea una etiqueta estilizada para usar como ítem dentro de la barra de navegación.
     *
     * <p>Todos los ítems de la barra tienen el mismo aspecto: texto blanco en negrita,
     * con un efecto de semi-transparencia al pasar el ratón por encima para indicar
     * que es clickeable.</p>
     *
     * @param texto el texto que se mostrará en el ítem
     * @return la etiqueta con todos sus estilos y comportamientos de hover aplicados
     */
    private static Label buildNavItem(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        lbl.setTextFill(Color.WHITE);
        lbl.setPadding(new Insets(0, 18, 0, 18));
        lbl.setCursor(javafx.scene.Cursor.HAND);
        lbl.setOnMouseEntered(e -> lbl.setOpacity(0.75));
        lbl.setOnMouseExited(e  -> lbl.setOpacity(1.0));
        return lbl;
    }

    /**
     * Carga una imagen desde los recursos de la aplicación.
     *
     * <p>Tiene visibilidad de paquete ({@code package-private}) para que otras
     * vistas del mismo paquete puedan reutilizarla sin duplicar código.
     * Si el archivo no se encuentra, devuelve un ImageView vacío sin errores visibles.</p>
     *
     * @param name  nombre del archivo (ej. {@code "LogoEduObs.png"})
     * @param w     ancho deseado en píxeles
     * @param h     alto deseado en píxeles
     * @param ratio {@code true} para conservar las proporciones originales
     * @return el ImageView con la imagen, o vacío si no se encontró el recurso
     */
    static ImageView loadImg(String name, double w, double h, boolean ratio) {
        ImageView iv = new ImageView();
        try {
            var url = NavbarHelper.class.getResource("/" + name);
            if (url == null) url = NavbarHelper.class.getClassLoader().getResource(name);
            if (url != null) iv.setImage(new Image(url.toExternalForm()));
        } catch (Exception ignored) {}
        iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(ratio);
        return iv;
    }
}
