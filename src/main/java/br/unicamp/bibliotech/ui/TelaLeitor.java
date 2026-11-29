package br.unicamp.bibliotech.ui;

import br.unicamp.bibliotech.model.Aluno;
import br.unicamp.bibliotech.model.Biblioteca;
import br.unicamp.bibliotech.model.Emprestimo;
import br.unicamp.bibliotech.model.Item;
import br.unicamp.bibliotech.model.Leitor;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Interface do perfil Leitor: pesquisa de acervo, empréstimos ativos e histórico.
 */
public class TelaLeitor {
    private final Biblioteca biblioteca;
    private final Leitor leitor;
    private final BorderPane root;

    private TableView<Item> tabelaAcervo;
    private TableView<Emprestimo> tabelaAtivos;
    private TableView<Emprestimo> tabelaHistorico;

    public TelaLeitor(Biblioteca biblioteca, Leitor leitor, Runnable aoSair) {
        this.biblioteca = biblioteca;
        this.leitor = leitor;

        TabPane abas = new TabPane();
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        abas.getTabs().add(criarAbaAcervo());
        abas.getTabs().add(criarAbaMeusEmprestimos());
        abas.getTabs().add(criarAbaHistorico());

        String textoUsuario = leitor instanceof Aluno aluno
                ? "Aluno: " + aluno.getNome() + " (RA " + aluno.getRa() + " - " + aluno.getCurso() + ")"
                : "Leitor: " + leitor.getNome() + " (" + leitor.getMatricula() + ")";

        root = new BorderPane();
        root.setTop(UiHelpers.criarBarraSuperior(textoUsuario, aoSair));
        root.setCenter(abas);

        atualizarTudo("");
    }

    public Parent getRoot() {
        return root;
    }

    private Tab criarAbaAcervo() {
        TextField txtBusca = new TextField();
        txtBusca.setPromptText("Pesquisar por título, código, autor ou editora...");
        HBox.setHgrow(txtBusca, Priority.ALWAYS);

        Button btnBuscar = new Button("Pesquisar");
        Button btnLimpar = new Button("Listar Todos");

        btnBuscar.setOnAction(e -> atualizarAcervo(txtBusca.getText()));
        txtBusca.setOnAction(e -> atualizarAcervo(txtBusca.getText()));
        btnLimpar.setOnAction(e -> {
            txtBusca.clear();
            atualizarAcervo("");
        });

        HBox barraBusca = new HBox(8, txtBusca, btnBuscar, btnLimpar);

        tabelaAcervo = UiHelpers.criarTabelaAcervo();
        VBox.setVgrow(tabelaAcervo, Priority.ALWAYS);

        VBox conteudo = new VBox(10, barraBusca, tabelaAcervo);
        conteudo.setPadding(new Insets(12));
        return new Tab("Acervo", conteudo);
    }

    private Tab criarAbaMeusEmprestimos() {
        tabelaAtivos = new TableView<>();
        tabelaAtivos.setPlaceholder(new Label("Você não possui empréstimos ativos."));
        tabelaAtivos.getColumns().add(UiHelpers.coluna("ID", 55, Emprestimo::getId));
        tabelaAtivos.getColumns().add(UiHelpers.coluna("Item", 260, emp -> emp.getItem().getTitulo()));
        tabelaAtivos.getColumns().add(UiHelpers.coluna("Data Empréstimo", 120,
                emp -> emp.getDataEmprestimo().format(UiHelpers.FORMATO_DATA)));
        tabelaAtivos.getColumns().add(UiHelpers.coluna("Prevista Devolução", 130,
                emp -> emp.getDataPrevistaDevolucao().format(UiHelpers.FORMATO_DATA)));
        tabelaAtivos.getColumns().add(UiHelpers.coluna("Situação", 130,
                emp -> emp.estaAtrasado()
                        ? "Atrasado (" + emp.calcularDiasAtraso() + " d)"
                        : "Em dia"));
        tabelaAtivos.getColumns().add(UiHelpers.coluna("Multa Prevista", 110,
                emp -> String.format("R$ %.2f", emp.calcularMulta())));
        VBox.setVgrow(tabelaAtivos, Priority.ALWAYS);

        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.setOnAction(e -> atualizarEmprestimos());

        VBox conteudo = new VBox(10, btnAtualizar, tabelaAtivos);
        conteudo.setPadding(new Insets(12));
        return new Tab("Meus Empréstimos", conteudo);
    }

    private Tab criarAbaHistorico() {
        tabelaHistorico = UiHelpers.criarTabelaHistorico(false);
        VBox.setVgrow(tabelaHistorico, Priority.ALWAYS);

        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.setOnAction(e -> atualizarEmprestimos());

        VBox conteudo = new VBox(10, btnAtualizar, tabelaHistorico);
        conteudo.setPadding(new Insets(12));
        return new Tab("Histórico", conteudo);
    }

    private void atualizarTudo(String termoBusca) {
        atualizarAcervo(termoBusca);
        atualizarEmprestimos();
    }

    private void atualizarAcervo(String termoBusca) {
        tabelaAcervo.setItems(FXCollections.observableArrayList(biblioteca.pesquisarItens(termoBusca)));
    }

    private void atualizarEmprestimos() {
        tabelaAtivos.setItems(FXCollections.observableArrayList(leitor.consultarEmprestimos(biblioteca)));
        tabelaHistorico.setItems(FXCollections.observableArrayList(leitor.consultarHistorico(biblioteca)));
    }
}
