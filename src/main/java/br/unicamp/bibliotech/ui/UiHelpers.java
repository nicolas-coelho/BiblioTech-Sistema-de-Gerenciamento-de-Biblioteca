package br.unicamp.bibliotech.ui;

import br.unicamp.bibliotech.model.Emprestimo;
import br.unicamp.bibliotech.model.Item;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Utilitários compartilhados entre as telas JavaFX.
 */
final class UiHelpers {
    static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private UiHelpers() {
    }

    static void mostrarErro(String titulo, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    static void mostrarAviso(String titulo, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    static void mostrarInfo(String titulo, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Informação");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    static HBox criarBarraSuperior(String textoUsuario, Runnable aoSair) {
        Label lblTitulo = new Label("BiblioTech");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label lblUsuario = new Label(textoUsuario);
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Button btnSair = new Button("Sair");
        btnSair.setOnAction(e -> aoSair.run());

        HBox barra = new HBox(12, lblTitulo, espaco, lblUsuario, btnSair);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(10, 14, 10, 14));
        barra.setStyle("-fx-background-color: #eceff4; -fx-border-color: #d8dee9; -fx-border-width: 0 0 1 0;");
        return barra;
    }

    static <S, T> TableColumn<S, T> coluna(String titulo, double largura, Function<S, T> extrator) {
        TableColumn<S, T> col = new TableColumn<>(titulo);
        col.setPrefWidth(largura);
        col.setCellValueFactory(dados -> new ReadOnlyObjectWrapper<>(extrator.apply(dados.getValue())));
        return col;
    }

    static TableView<Item> criarTabelaAcervo() {
        TableView<Item> tabela = new TableView<>();
        tabela.setPlaceholder(new Label("Nenhum item encontrado no acervo."));
        List<TableColumn<Item, ?>> colunas = List.of(
                coluna("Código", 80, Item::getCodigo),
                coluna("Tipo", 80, Item::getTipo),
                coluna("Título", 240, Item::getTitulo),
                coluna("Detalhes", 180, Item::getDetalhes),
                coluna("Editora", 130, Item::getEditora),
                coluna("Ano", 60, Item::getAno),
                coluna("Disponíveis", 95, item -> item.getQuantidadeDisponivel() + "/" + item.getQuantidadeTotal()),
                coluna("Prazo (dias)", 95, Item::calcularPrazo)
        );
        tabela.getColumns().addAll(colunas);
        return tabela;
    }

    static TableView<Emprestimo> criarTabelaHistorico(boolean incluirLeitor) {
        TableView<Emprestimo> tabela = new TableView<>();
        tabela.setPlaceholder(new Label("Nenhum empréstimo registrado."));
        tabela.getColumns().add(coluna("ID", 50, Emprestimo::getId));
        if (incluirLeitor) {
            tabela.getColumns().add(coluna("Leitor", 160, emp -> emp.getLeitor().getNome()));
        }
        tabela.getColumns().add(coluna("Item", 220, emp -> emp.getItem().getTitulo()));
        tabela.getColumns().add(coluna("Empréstimo", 100, emp -> emp.getDataEmprestimo().format(FORMATO_DATA)));
        tabela.getColumns().add(coluna("Prevista", 100, emp -> emp.getDataPrevistaDevolucao().format(FORMATO_DATA)));
        tabela.getColumns().add(coluna("Devolução", 100,
                emp -> emp.getDataDevolucao() != null ? emp.getDataDevolucao().format(FORMATO_DATA) : "-"));
        tabela.getColumns().add(coluna("Status", 100,
                emp -> emp.isAtivo() ? (emp.estaAtrasado() ? "Atrasado" : "Ativo") : "Devolvido"));
        tabela.getColumns().add(coluna("Multa", 90,
                emp -> String.format("R$ %.2f", emp.isAtivo() ? emp.calcularMulta() : emp.getMulta())));
        return tabela;
    }
}
