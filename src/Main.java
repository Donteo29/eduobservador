import javafx.application.Application;
import javafx.stage.Stage;
import view.LoginView;

/**
 * Punto de entrada de EduObservador.
 *
 * <p>Esta clase arranca la aplicación JavaFX y lo primero que hace
 * es mostrar la pantalla de login, desde donde cada usuario accede
 * a su área según su rol (Coordinador, Docente o Estudiante).</p>
 *
 * @author Equipo EduObservador
 */
public class Main extends Application {

    /**
     * Método que Java llama al ejecutar el programa.
     * Solo le dice a JavaFX que inicie todo.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) { launch(args); }

    /**
     * JavaFX llama este método una vez que la ventana principal ({@code Stage})
     * está lista. Aquí simplemente abrimos la pantalla de login.
     *
     * @param primaryStage la ventana principal de la aplicación
     */
    @Override
    public void start(Stage primaryStage) {
        LoginView.mostrar(primaryStage);
    }
}
