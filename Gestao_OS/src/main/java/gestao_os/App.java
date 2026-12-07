package gestao_os;

import gestao_os.persistencia.JpaUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Ponto de entrada: carrega o layout FXML e inicializa o Hibernate. */
public class App extends Application {
    @Override public void start(Stage janela) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/principal.fxml"));
        Scene cena = new Scene(loader.load(), 1060, 720);
        cena.getStylesheets().add(App.class.getResource("/view/estilo.css").toExternalForm());
        janela.setTitle("Gestão de Ordens de Serviço - LP III");
        janela.setScene(cena);
        janela.setMinWidth(900); janela.setMinHeight(620);
        janela.show();
    }
    @Override public void stop() { JpaUtil.fechar(); }
    public static void main(String[] args) { launch(args); }
}
