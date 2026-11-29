package br.unicamp.bibliotech.ui;

import br.unicamp.bibliotech.exception.PersistenciaException;
import br.unicamp.bibliotech.model.Aluno;
import br.unicamp.bibliotech.model.Biblioteca;
import br.unicamp.bibliotech.model.Bibliotecario;
import br.unicamp.bibliotech.model.Emprestimo;
import br.unicamp.bibliotech.model.Item;
import br.unicamp.bibliotech.model.Leitor;
import br.unicamp.bibliotech.model.Livro;
import br.unicamp.bibliotech.model.Revista;
import br.unicamp.bibliotech.model.Usuario;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Interface do perfil Bibliotecário: gestão de acervo, usuários, circulação, atrasos e histórico.
 */
public class TelaBibliotecario {
    private final Biblioteca biblioteca;
    private final Bibliotecario bibliotecario;
    private final BorderPane root;

    private TableView<Item> tabelaAcervo;
    private TableView<Usuario> tabelaUsuarios;
    private TableView<Emprestimo> tabelaEmprestimosAtivos;
    private TableView<Emprestimo> tabelaAtrasos;
    private TableView<Emprestimo> tabelaHistorico;

    private ComboBox<Leitor> comboLeitorEmprestimo;
    private ComboBox<Item> comboItemEmprestimo;
    private ComboBox<String> comboFiltroHistorico;

    private String ultimoTermoBusca = "";

    public TelaBibliotecario(Biblioteca biblioteca, Bibliotecario bibliotecario, Runnable aoSair) {
        this.biblioteca = biblioteca;
        this.bibliotecario = bibliotecario;

        TabPane abas = new TabPane();
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        abas.getTabs().add(criarAbaAcervo());
        abas.getTabs().add(criarAbaUsuarios());
        abas.getTabs().add(criarAbaCirculacao());
        abas.getTabs().add(criarAbaAtrasos());
        abas.getTabs().add(criarAbaHistorico());

        root = new BorderPane();
        root.setTop(UiHelpers.criarBarraSuperior(
                "Bibliotecário: " + bibliotecario.getNome() + " (" + bibliotecario.getMatricula() + ")",
                aoSair));
        root.setCenter(abas);

        atualizarTudo();
    }

    public Parent getRoot() {
        return root;
    }

    private Tab criarAbaAcervo() {
        TextField txtBusca = new TextField();
        txtBusca.setPromptText("Pesquisar item no acervo...");
        HBox.setHgrow(txtBusca, Priority.ALWAYS);

        Button btnBuscar = new Button("Pesquisar");
        Button btnLimpar = new Button("Listar Todos");
        btnBuscar.setOnAction(e -> {
            ultimoTermoBusca = txtBusca.getText();
            atualizarAcervo();
        });
        txtBusca.setOnAction(e -> {
            ultimoTermoBusca = txtBusca.getText();
            atualizarAcervo();
        });
        btnLimpar.setOnAction(e -> {
            txtBusca.clear();
            ultimoTermoBusca = "";
            atualizarAcervo();
        });

        HBox barraBusca = new HBox(8, txtBusca, btnBuscar, btnLimpar);

        tabelaAcervo = UiHelpers.criarTabelaAcervo();
        VBox.setVgrow(tabelaAcervo, Priority.ALWAYS);

        Button btnCadastrar = new Button("Cadastrar Item");
        Button btnEditar = new Button("Editar Selecionado");
        Button btnRemover = new Button("Remover Selecionado");

        btnCadastrar.setOnAction(e -> abrirDialogoCadastroItem());
        btnEditar.setOnAction(e -> abrirDialogoEdicaoItem());
        btnRemover.setOnAction(e -> removerItemSelecionado());

        HBox barraAcoes = new HBox(8, btnCadastrar, btnEditar, btnRemover);
        VBox conteudo = new VBox(10, barraBusca, tabelaAcervo, barraAcoes);
        conteudo.setPadding(new Insets(12));
        return new Tab("Acervo", conteudo);
    }

    private Tab criarAbaUsuarios() {
        tabelaUsuarios = new TableView<>();
        tabelaUsuarios.setPlaceholder(new Label("Nenhum usuário cadastrado."));
        tabelaUsuarios.getColumns().add(UiHelpers.coluna("Matrícula", 110, Usuario::getMatricula));
        tabelaUsuarios.getColumns().add(UiHelpers.coluna("Perfil", 120, Usuario::getPerfil));
        tabelaUsuarios.getColumns().add(UiHelpers.coluna("Nome", 210, Usuario::getNome));
        tabelaUsuarios.getColumns().add(UiHelpers.coluna("Curso", 170,
                usuario -> usuario instanceof Aluno aluno ? aluno.getCurso() : "-"));
        tabelaUsuarios.getColumns().add(UiHelpers.coluna("E-mail", 240, Usuario::getEmail));
        VBox.setVgrow(tabelaUsuarios, Priority.ALWAYS);

        Button btnCadastrar = new Button("Cadastrar Usuário");
        Button btnEditar = new Button("Editar Selecionado");
        Button btnRemover = new Button("Remover Selecionado");

        btnCadastrar.setOnAction(e -> abrirDialogoCadastroUsuario());
        btnEditar.setOnAction(e -> abrirDialogoEdicaoUsuario());
        btnRemover.setOnAction(e -> removerUsuarioSelecionado());

        HBox barraAcoes = new HBox(8, btnCadastrar, btnEditar, btnRemover);
        VBox conteudo = new VBox(10, tabelaUsuarios, barraAcoes);
        conteudo.setPadding(new Insets(12));
        return new Tab("Usuários", conteudo);
    }

    private Tab criarAbaCirculacao() {
        comboLeitorEmprestimo = new ComboBox<>();
        comboLeitorEmprestimo.setPromptText("Selecione o leitor");
        comboLeitorEmprestimo.setPrefWidth(260);

        comboItemEmprestimo = new ComboBox<>();
        comboItemEmprestimo.setPromptText("Selecione o item");
        comboItemEmprestimo.setPrefWidth(320);

        Button btnEmprestar = new Button("Registrar Empréstimo");
        btnEmprestar.setOnAction(e -> registrarEmprestimo());

        HBox barraNovoEmprestimo = new HBox(10,
                new Label("Leitor:"), comboLeitorEmprestimo,
                new Label("Item:"), comboItemEmprestimo,
                btnEmprestar);
        barraNovoEmprestimo.setPadding(new Insets(4, 0, 4, 0));

        tabelaEmprestimosAtivos = new TableView<>();
        tabelaEmprestimosAtivos.setPlaceholder(new Label("Nenhum empréstimo ativo."));
        tabelaEmprestimosAtivos.getColumns().add(UiHelpers.coluna("ID", 55, Emprestimo::getId));
        tabelaEmprestimosAtivos.getColumns().add(UiHelpers.coluna("Leitor", 180, emp -> emp.getLeitor().getNome()));
        tabelaEmprestimosAtivos.getColumns().add(UiHelpers.coluna("Item", 240, emp -> emp.getItem().getTitulo()));
        tabelaEmprestimosAtivos.getColumns().add(UiHelpers.coluna("Empréstimo", 105,
                emp -> emp.getDataEmprestimo().format(UiHelpers.FORMATO_DATA)));
        tabelaEmprestimosAtivos.getColumns().add(UiHelpers.coluna("Prevista", 105,
                emp -> emp.getDataPrevistaDevolucao().format(UiHelpers.FORMATO_DATA)));
        tabelaEmprestimosAtivos.getColumns().add(UiHelpers.coluna("Situação", 120,
                emp -> emp.estaAtrasado() ? "Atrasado (" + emp.calcularDiasAtraso() + " d)" : "Em dia"));
        VBox.setVgrow(tabelaEmprestimosAtivos, Priority.ALWAYS);

        Button btnDevolver = new Button("Registrar Devolução");
        btnDevolver.setOnAction(e -> registrarDevolucaoSelecionada());

        VBox conteudo = new VBox(10, barraNovoEmprestimo, tabelaEmprestimosAtivos, btnDevolver);
        conteudo.setPadding(new Insets(12));
        return new Tab("Empréstimos e Devoluções", conteudo);
    }

    private Tab criarAbaAtrasos() {
        tabelaAtrasos = new TableView<>();
        tabelaAtrasos.setPlaceholder(new Label("Não há empréstimos em atraso."));
        tabelaAtrasos.getColumns().add(UiHelpers.coluna("ID", 55, Emprestimo::getId));
        tabelaAtrasos.getColumns().add(UiHelpers.coluna("Leitor", 190, emp -> emp.getLeitor().getNome()));
        tabelaAtrasos.getColumns().add(UiHelpers.coluna("Item", 240, emp -> emp.getItem().getTitulo()));
        tabelaAtrasos.getColumns().add(UiHelpers.coluna("Data Prevista", 110,
                emp -> emp.getDataPrevistaDevolucao().format(UiHelpers.FORMATO_DATA)));
        tabelaAtrasos.getColumns().add(UiHelpers.coluna("Dias de Atraso", 110, Emprestimo::calcularDiasAtraso));
        tabelaAtrasos.getColumns().add(UiHelpers.coluna("Multa Prevista", 115,
                emp -> String.format("R$ %.2f", emp.calcularMulta())));
        VBox.setVgrow(tabelaAtrasos, Priority.ALWAYS);

        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.setOnAction(e -> atualizarAtrasos());

        VBox conteudo = new VBox(10, btnAtualizar, tabelaAtrasos);
        conteudo.setPadding(new Insets(12));
        return new Tab("Atrasos", conteudo);
    }

    private Tab criarAbaHistorico() {
        comboFiltroHistorico = new ComboBox<>();
        comboFiltroHistorico.setPrefWidth(280);
        comboFiltroHistorico.setOnAction(e -> atualizarHistorico());

        HBox barraFiltro = new HBox(10, new Label("Filtrar por leitor:"), comboFiltroHistorico);

        tabelaHistorico = UiHelpers.criarTabelaHistorico(true);
        VBox.setVgrow(tabelaHistorico, Priority.ALWAYS);

        VBox conteudo = new VBox(10, barraFiltro, tabelaHistorico);
        conteudo.setPadding(new Insets(12));
        return new Tab("Histórico", conteudo);
    }

    private void abrirDialogoCadastroItem() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cadastrar Item");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> comboTipo = new ComboBox<>(FXCollections.observableArrayList("Livro", "Revista"));
        comboTipo.setValue("Livro");
        TextField txtCodigo = new TextField();
        TextField txtTitulo = new TextField();
        TextField txtEditora = new TextField();
        TextField txtAno = new TextField();
        TextField txtQuantidade = new TextField();
        Label lblEspecifico = new Label("Autor:");
        TextField txtEspecifico = new TextField();

        comboTipo.setOnAction(e -> lblEspecifico.setText(
                "Livro".equals(comboTipo.getValue()) ? "Autor:" : "Nº da Edição:"));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Tipo:"), 0, 0);
        grid.add(comboTipo, 1, 0);
        grid.add(new Label("Código:"), 0, 1);
        grid.add(txtCodigo, 1, 1);
        grid.add(new Label("Título:"), 0, 2);
        grid.add(txtTitulo, 1, 2);
        grid.add(new Label("Editora:"), 0, 3);
        grid.add(txtEditora, 1, 3);
        grid.add(new Label("Ano:"), 0, 4);
        grid.add(txtAno, 1, 4);
        grid.add(new Label("Quantidade:"), 0, 5);
        grid.add(txtQuantidade, 1, 5);
        grid.add(lblEspecifico, 0, 6);
        grid.add(txtEspecifico, 1, 6);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                int ano = Integer.parseInt(txtAno.getText().trim());
                int quantidade = Integer.parseInt(txtQuantidade.getText().trim());
                Item novoItem;
                if ("Livro".equals(comboTipo.getValue())) {
                    novoItem = new Livro(txtCodigo.getText(), txtTitulo.getText(),
                            txtEditora.getText(), ano, quantidade, txtEspecifico.getText());
                } else {
                    int edicao = Integer.parseInt(txtEspecifico.getText().trim());
                    novoItem = new Revista(txtCodigo.getText(), txtTitulo.getText(),
                            txtEditora.getText(), ano, quantidade, edicao);
                }
                bibliotecario.cadastrarItem(biblioteca, novoItem);
                atualizarTudo();
            } catch (NumberFormatException ex) {
                UiHelpers.mostrarErro("Dados inválidos", "Ano, quantidade e edição devem ser números inteiros.");
            } catch (IllegalArgumentException | PersistenciaException ex) {
                UiHelpers.mostrarErro("Não foi possível cadastrar item", ex.getMessage());
            }
        }
    }

    private void abrirDialogoEdicaoItem() {
        Item selecionado = tabelaAcervo.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiHelpers.mostrarAviso("Seleção necessária", "Selecione um item na tabela para editar.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Editar Item — " + selecionado.getCodigo());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField txtTitulo = new TextField(selecionado.getTitulo());
        TextField txtEditora = new TextField(selecionado.getEditora());
        TextField txtAno = new TextField(String.valueOf(selecionado.getAno()));
        TextField txtQuantidade = new TextField(String.valueOf(selecionado.getQuantidadeTotal()));
        Label lblEspecifico = new Label(selecionado instanceof Livro ? "Autor:" : "Nº da Edição:");
        TextField txtEspecifico = new TextField(
                selecionado instanceof Livro livro
                        ? livro.getAutor()
                        : String.valueOf(((Revista) selecionado).getNumeroEdicao()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Título:"), 0, 0);
        grid.add(txtTitulo, 1, 0);
        grid.add(new Label("Editora:"), 0, 1);
        grid.add(txtEditora, 1, 1);
        grid.add(new Label("Ano:"), 0, 2);
        grid.add(txtAno, 1, 2);
        grid.add(new Label("Quantidade Total:"), 0, 3);
        grid.add(txtQuantidade, 1, 3);
        grid.add(lblEspecifico, 0, 4);
        grid.add(txtEspecifico, 1, 4);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                int ano = Integer.parseInt(txtAno.getText().trim());
                int quantidade = Integer.parseInt(txtQuantidade.getText().trim());
                bibliotecario.editarItem(biblioteca, selecionado.getCodigo(), txtTitulo.getText(),
                        txtEditora.getText(), ano, quantidade, txtEspecifico.getText());
                atualizarTudo();
            } catch (NumberFormatException ex) {
                UiHelpers.mostrarErro("Dados inválidos", "Ano e quantidade devem ser números inteiros.");
            } catch (IllegalArgumentException | PersistenciaException ex) {
                UiHelpers.mostrarErro("Não foi possível editar item", ex.getMessage());
            }
        }
    }

    private void removerItemSelecionado() {
        Item selecionado = tabelaAcervo.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiHelpers.mostrarAviso("Seleção necessária", "Selecione um item para remover.");
            return;
        }
        try {
            bibliotecario.removerItem(biblioteca, selecionado.getCodigo());
            atualizarTudo();
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException ex) {
            UiHelpers.mostrarErro("Não foi possível remover item", ex.getMessage());
        }
    }

    private void abrirDialogoCadastroUsuario() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cadastrar Usuário");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> comboPerfil = new ComboBox<>(
                FXCollections.observableArrayList("Aluno", "Leitor", "Bibliotecário"));
        comboPerfil.setValue("Aluno");
        TextField txtMatricula = new TextField();
        TextField txtNome = new TextField();
        TextField txtCurso = new TextField();
        TextField txtEmail = new TextField();
        PasswordField txtSenha = new PasswordField();

        Label lblMatricula = new Label("RA:");
        Label lblCurso = new Label("Curso:");

        Runnable atualizarCamposPerfil = () -> {
            String perfil = comboPerfil.getValue();
            boolean ehAluno = "Aluno".equals(perfil);
            if (ehAluno) {
                lblMatricula.setText("RA:");
            } else if ("Leitor".equals(perfil)) {
                lblMatricula.setText("Matrícula:");
            } else {
                lblMatricula.setText("Matrícula Funcional:");
            }
            lblCurso.setVisible(ehAluno);
            lblCurso.setManaged(ehAluno);
            txtCurso.setVisible(ehAluno);
            txtCurso.setManaged(ehAluno);
            if (dialog.getDialogPane().getScene() != null
                    && dialog.getDialogPane().getScene().getWindow() != null) {
                dialog.getDialogPane().getScene().getWindow().sizeToScene();
            }
        };

        comboPerfil.setOnAction(e -> atualizarCamposPerfil.run());
        atualizarCamposPerfil.run();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Perfil:"), 0, 0);
        grid.add(comboPerfil, 1, 0);
        grid.add(lblMatricula, 0, 1);
        grid.add(txtMatricula, 1, 1);
        grid.add(new Label("Nome:"), 0, 2);
        grid.add(txtNome, 1, 2);
        grid.add(lblCurso, 0, 3);
        grid.add(txtCurso, 1, 3);
        grid.add(new Label("E-mail:"), 0, 4);
        grid.add(txtEmail, 1, 4);
        grid.add(new Label("Senha:"), 0, 5);
        grid.add(txtSenha, 1, 5);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                String perfil = comboPerfil.getValue();
                Usuario novo;
                if ("Aluno".equals(perfil)) {
                    novo = new Aluno(txtNome.getText(), txtEmail.getText(),
                            txtSenha.getText(), txtMatricula.getText(), txtCurso.getText());
                } else if ("Leitor".equals(perfil)) {
                    novo = new Leitor(txtNome.getText(), txtEmail.getText(),
                            txtSenha.getText(), txtMatricula.getText());
                } else {
                    novo = new Bibliotecario(txtNome.getText(), txtEmail.getText(),
                            txtSenha.getText(), txtMatricula.getText());
                }
                bibliotecario.cadastrarUsuario(biblioteca, novo);
                atualizarTudo();
            } catch (IllegalArgumentException | PersistenciaException ex) {
                UiHelpers.mostrarErro("Não foi possível cadastrar usuário", ex.getMessage());
            }
        }
    }

    private void abrirDialogoEdicaoUsuario() {
        Usuario selecionado = tabelaUsuarios.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiHelpers.mostrarAviso("Seleção necessária", "Selecione um usuário na tabela para editar.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Editar Usuário — " + selecionado.getMatricula());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField txtNome = new TextField(selecionado.getNome());
        TextField txtEmail = new TextField(selecionado.getEmail());
        PasswordField txtSenha = new PasswordField();
        txtSenha.setText(selecionado.getSenha());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Nome:"), 0, 0);
        grid.add(txtNome, 1, 0);
        grid.add(new Label("E-mail:"), 0, 1);
        grid.add(txtEmail, 1, 1);
        grid.add(new Label("Senha:"), 0, 2);
        grid.add(txtSenha, 1, 2);

        TextField txtCurso = null;
        if (selecionado instanceof Aluno aluno) {
            txtCurso = new TextField(aluno.getCurso());
            grid.add(new Label("Curso:"), 0, 3);
            grid.add(txtCurso, 1, 3);
        }
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            String cursoAnterior = selecionado instanceof Aluno a ? a.getCurso() : null;
            try {
                if (selecionado instanceof Aluno aluno && txtCurso != null) {
                    aluno.setCurso(txtCurso.getText());
                }
                bibliotecario.editarUsuario(biblioteca, selecionado.getMatricula(),
                        txtNome.getText(), txtEmail.getText(), txtSenha.getText());
                atualizarTudo();
            } catch (IllegalArgumentException | PersistenciaException ex) {
                if (selecionado instanceof Aluno aluno && cursoAnterior != null) {
                    aluno.setCurso(cursoAnterior);
                }
                UiHelpers.mostrarErro("Não foi possível editar usuário", ex.getMessage());
            }
        }
    }

    private void removerUsuarioSelecionado() {
        Usuario selecionado = tabelaUsuarios.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiHelpers.mostrarAviso("Seleção necessária", "Selecione um usuário para remover.");
            return;
        }
        if (selecionado.getMatricula().equalsIgnoreCase(bibliotecario.getMatricula())) {
            UiHelpers.mostrarAviso("Operação bloqueada", "Você não pode remover o próprio usuário logado.");
            return;
        }
        try {
            bibliotecario.removerUsuario(biblioteca, selecionado.getMatricula());
            atualizarTudo();
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException ex) {
            UiHelpers.mostrarErro("Não foi possível remover usuário", ex.getMessage());
        }
    }

    private void registrarEmprestimo() {
        Leitor leitor = comboLeitorEmprestimo.getValue();
        Item item = comboItemEmprestimo.getValue();
        try {
            Emprestimo emp = bibliotecario.registrarEmprestimo(biblioteca, leitor, item);
            atualizarTudo();
            UiHelpers.mostrarInfo("Empréstimo registrado",
                    "Empréstimo #" + emp.getId() + " realizado.\nDevolução prevista: "
                            + emp.getDataPrevistaDevolucao().format(UiHelpers.FORMATO_DATA));
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException ex) {
            UiHelpers.mostrarErro("Não foi possível registrar empréstimo", ex.getMessage());
        }
    }

    private void registrarDevolucaoSelecionada() {
        Emprestimo selecionado = tabelaEmprestimosAtivos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiHelpers.mostrarAviso("Seleção necessária", "Selecione um empréstimo ativo para registrar a devolução.");
            return;
        }
        try {
            bibliotecario.registrarDevolucao(biblioteca, selecionado.getId());
            atualizarTudo();
            String msg = "Devolução registrada com sucesso.";
            if (selecionado.getMulta() > 0) {
                msg += String.format("\nMulta por atraso: R$ %.2f", selecionado.getMulta());
            }
            UiHelpers.mostrarInfo("Devolução concluída", msg);
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException ex) {
            UiHelpers.mostrarErro("Não foi possível registrar devolução", ex.getMessage());
        }
    }

    private void atualizarTudo() {
        atualizarAcervo();
        atualizarUsuarios();
        atualizarCirculacao();
        atualizarAtrasos();
        atualizarOpcoesHistorico();
    }

    private void atualizarAcervo() {
        tabelaAcervo.setItems(FXCollections.observableArrayList(biblioteca.pesquisarItens(ultimoTermoBusca)));
        comboItemEmprestimo.setItems(FXCollections.observableArrayList(biblioteca.listarAcervo()));
    }

    private void atualizarUsuarios() {
        tabelaUsuarios.setItems(FXCollections.observableArrayList(biblioteca.listarUsuarios()));
        comboLeitorEmprestimo.setItems(FXCollections.observableArrayList(biblioteca.listarLeitores()));
    }

    private void atualizarCirculacao() {
        tabelaEmprestimosAtivos.setItems(FXCollections.observableArrayList(biblioteca.listarEmprestimosAtivos()));
    }

    private void atualizarAtrasos() {
        tabelaAtrasos.setItems(FXCollections.observableArrayList(bibliotecario.listarAtrasos(biblioteca)));
    }

    private void atualizarOpcoesHistorico() {
        String selecionadoAnterior = comboFiltroHistorico.getValue();
        var opcoes = FXCollections.<String>observableArrayList("Todos os leitores");
        for (Leitor leitor : biblioteca.listarLeitores()) {
            opcoes.add(leitor.getMatricula() + " - " + leitor.getNome());
        }
        comboFiltroHistorico.setItems(opcoes);
        if (selecionadoAnterior != null && opcoes.contains(selecionadoAnterior)) {
            comboFiltroHistorico.setValue(selecionadoAnterior);
        } else {
            comboFiltroHistorico.setValue("Todos os leitores");
        }
        atualizarHistorico();
    }

    private void atualizarHistorico() {
        String filtro = comboFiltroHistorico.getValue();
        if (filtro == null || "Todos os leitores".equals(filtro)) {
            tabelaHistorico.setItems(FXCollections.observableArrayList(biblioteca.consultarHistorico(null)));
            return;
        }
        String matricula = filtro.split(" - ", 2)[0];
        Usuario usuario = biblioteca.buscarUsuarioPorMatricula(matricula);
        if (usuario instanceof Leitor leitor) {
            tabelaHistorico.setItems(FXCollections.observableArrayList(biblioteca.consultarHistorico(leitor)));
        } else {
            tabelaHistorico.setItems(FXCollections.observableArrayList());
        }
    }
}
