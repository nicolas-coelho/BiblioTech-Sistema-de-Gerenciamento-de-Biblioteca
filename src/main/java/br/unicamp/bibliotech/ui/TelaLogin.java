package br.unicamp.bibliotech.ui;

import br.unicamp.bibliotech.exception.AutenticacaoException;
import br.unicamp.bibliotech.model.Biblioteca;
import br.unicamp.bibliotech.model.Usuario;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Tela de login do sistema.
 */
public class TelaLogin {
    private final VBox root;

    public TelaLogin(Biblioteca biblioteca, Consumer<Usuario> aoAutenticar) {
        Label lblTitulo = new Label("BiblioTech");
        lblTitulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label lblSubtitulo = new Label("Sistema de Gerenciamento de Biblioteca");
        lblSubtitulo.setStyle("-fx-text-fill: #4c566a;");

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("seu@email.com");
        txtEmail.setPrefWidth(240);

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Senha");
        txtSenha.setPrefWidth(240);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("E-mail:"), 0, 0);
        form.add(txtEmail, 1, 0);
        form.add(new Label("Senha:"), 0, 1);
        form.add(txtSenha, 1, 1);

        Label lblMensagem = new Label();
        lblMensagem.setStyle("-fx-text-fill: #bf616a;");

        Button btnEntrar = new Button("Entrar");
        btnEntrar.setDefaultButton(true);
        btnEntrar.setPrefWidth(120);
        btnEntrar.setOnAction(e -> {
            try {
                Usuario usuario = biblioteca.autenticar(txtEmail.getText(), txtSenha.getText());
                lblMensagem.setText("");
                aoAutenticar.accept(usuario);
            } catch (AutenticacaoException ex) {
                lblMensagem.setText(ex.getMessage());
            }
        });

        Label lblDica = new Label("Padrão: admin@bibliotech.com / 1234  |  joao@bibliotech.com / 1234");
        lblDica.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c757d;");

        root = new VBox(14, lblTitulo, lblSubtitulo, form, btnEntrar, lblMensagem, lblDica);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));
    }

    public Parent getRoot() {
        return root;
    }
}
