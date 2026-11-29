package br.unicamp.bibliotech.ui;

import br.unicamp.bibliotech.exception.AutenticacaoException;
import br.unicamp.bibliotech.exception.PersistenciaException;
import br.unicamp.bibliotech.model.Aluno;
import br.unicamp.bibliotech.model.Biblioteca;
import br.unicamp.bibliotech.model.Usuario;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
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

        Button btnCriarAluno = new Button("Criar conta de Aluno");
        btnCriarAluno.setOnAction(e -> abrirDialogoCadastroAluno(biblioteca, txtEmail));

        HBox botoes = new HBox(10, btnEntrar, btnCriarAluno);
        botoes.setAlignment(Pos.CENTER);

        Label lblDica = new Label("Padrão: admin@bibliotech.com / 1234  |  joao@bibliotech.com / 1234");
        lblDica.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c757d;");

        root = new VBox(12, lblTitulo, lblSubtitulo, form, botoes, lblMensagem, lblDica);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));
    }

    private void abrirDialogoCadastroAluno(Biblioteca biblioteca, TextField txtEmailLogin) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Criar Conta de Aluno");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField txtNome = new TextField();
        TextField txtRa = new TextField();
        TextField txtCurso = new TextField();
        TextField txtEmail = new TextField();
        PasswordField txtSenha = new PasswordField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Nome:"), 0, 0);
        grid.add(txtNome, 1, 0);
        grid.add(new Label("RA:"), 0, 1);
        grid.add(txtRa, 1, 1);
        grid.add(new Label("Curso:"), 0, 2);
        grid.add(txtCurso, 1, 2);
        grid.add(new Label("E-mail:"), 0, 3);
        grid.add(txtEmail, 1, 3);
        grid.add(new Label("Senha:"), 0, 4);
        grid.add(txtSenha, 1, 4);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                Aluno aluno = new Aluno(txtNome.getText(), txtEmail.getText(),
                        txtSenha.getText(), txtRa.getText(), txtCurso.getText());
                biblioteca.cadastrarUsuario(aluno);
                txtEmailLogin.setText(aluno.getEmail());
                UiHelpers.mostrarInfo("Conta criada",
                        "Aluno cadastrado com sucesso! Agora você pode entrar com seu e-mail e senha.");
            } catch (IllegalArgumentException | PersistenciaException ex) {
                UiHelpers.mostrarErro("Não foi possível criar conta", ex.getMessage());
            }
        }
    }

    public Parent getRoot() {
        return root;
    }
}
