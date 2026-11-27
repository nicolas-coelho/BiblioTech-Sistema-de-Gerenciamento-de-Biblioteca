package br.unicamp.bibliotech.ui;

import br.unicamp.bibliotech.exception.PersistenciaException;
import br.unicamp.bibliotech.model.Biblioteca;
import br.unicamp.bibliotech.model.Bibliotecario;
import br.unicamp.bibliotech.model.Leitor;
import br.unicamp.bibliotech.model.Usuario;
import br.unicamp.bibliotech.persistence.PersistenciaXML;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Aplicação JavaFX principal responsável por gerenciar as telas do sistema.
 */
public class BibliotecaApp extends Application {
    private Stage palcoPrincipal;
    private Biblioteca biblioteca;

    public static void launchApp(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.palcoPrincipal = primaryStage;
        this.palcoPrincipal.setTitle("BiblioTech — Sistema de Gerenciamento de Biblioteca");

        PersistenciaXML persistencia = new PersistenciaXML();
        this.biblioteca = new Biblioteca(persistencia);

        try {
            if (persistencia.existemArquivos()) {
                biblioteca.carregarDados();
            } else {
                biblioteca.carregarDadosIniciais();
            }
        } catch (PersistenciaException e) {
            UiHelpers.mostrarErro("Erro ao carregar dados XML", e.getMessage());
            try {
                biblioteca.carregarDadosIniciais();
            } catch (PersistenciaException ex) {
                UiHelpers.mostrarErro("Erro de persistência", ex.getMessage());
            }
        }

        mostrarTelaLogin();
        palcoPrincipal.show();
    }

    public void mostrarTelaLogin() {
        TelaLogin telaLogin = new TelaLogin(biblioteca, this::abrirTelaPerfil);
        Scene cena = new Scene(telaLogin.getRoot(), 480, 340);
        palcoPrincipal.setScene(cena);
        palcoPrincipal.centerOnScreen();
    }

    private void abrirTelaPerfil(Usuario usuario) {
        if (usuario instanceof Leitor leitor) {
            TelaLeitor telaLeitor = new TelaLeitor(biblioteca, leitor, this::mostrarTelaLogin);
            Scene cena = new Scene(telaLeitor.getRoot(), 920, 580);
            palcoPrincipal.setScene(cena);
            palcoPrincipal.centerOnScreen();
        } else if (usuario instanceof Bibliotecario bibliotecario) {
            TelaBibliotecario telaBibliotecario =
                    new TelaBibliotecario(biblioteca, bibliotecario, this::mostrarTelaLogin);
            Scene cena = new Scene(telaBibliotecario.getRoot(), 1020, 640);
            palcoPrincipal.setScene(cena);
            palcoPrincipal.centerOnScreen();
        }
    }
}
