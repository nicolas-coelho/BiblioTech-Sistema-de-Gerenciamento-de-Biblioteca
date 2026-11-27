package br.unicamp.bibliotech.model;

import br.unicamp.bibliotech.strategy.EstrategiaCalculoPrazo;

/**
 * Classe abstrata que representa um item do acervo da biblioteca.
 */
public abstract class Item implements Comparable<Item> {
    private final String codigo;
    private String titulo;
    private String editora;
    private int ano;
    private int quantidadeTotal;
    private int quantidadeDisponivel;
    private final EstrategiaCalculoPrazo estrategiaPrazo;

    protected Item(String codigo, String titulo, String editora, int ano,
                   int quantidadeTotal, EstrategiaCalculoPrazo estrategiaPrazo) {
        validarTextoObrigatorio(codigo, "Código");
        validarTextoObrigatorio(titulo, "Título");
        validarTextoObrigatorio(editora, "Editora");
        if (ano <= 0) {
            throw new IllegalArgumentException("Ano deve ser maior que zero.");
        }
        if (quantidadeTotal < 0) {
            throw new IllegalArgumentException("Quantidade total não pode ser negativa.");
        }
        if (estrategiaPrazo == null) {
            throw new IllegalArgumentException("Estratégia de prazo não pode ser nula.");
        }
        this.codigo = codigo.trim();
        this.titulo = titulo.trim();
        this.editora = editora.trim();
        this.ano = ano;
        this.quantidadeTotal = quantidadeTotal;
        this.quantidadeDisponivel = quantidadeTotal;
        this.estrategiaPrazo = estrategiaPrazo;
    }

    protected static void validarTextoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio.");
        }
    }

    public int calcularPrazo() {
        return estrategiaPrazo.calcularPrazo();
    }

    public void atualizarQuantidade(int novaQuantidadeTotal) {
        if (novaQuantidadeTotal < 0) {
            throw new IllegalArgumentException("Quantidade total não pode ser negativa.");
        }
        int emprestados = getQuantidadeEmprestada();
        if (novaQuantidadeTotal < emprestados) {
            throw new IllegalArgumentException(
                    "Quantidade total (" + novaQuantidadeTotal
                            + ") não pode ser menor que exemplares emprestados (" + emprestados + ").");
        }
        this.quantidadeTotal = novaQuantidadeTotal;
        this.quantidadeDisponivel = novaQuantidadeTotal - emprestados;
    }

    public void definirDisponibilidadeInicial(int quantidadeDisponivel) {
        if (quantidadeDisponivel < 0 || quantidadeDisponivel > quantidadeTotal) {
            throw new IllegalArgumentException("Quantidade disponível inválida.");
        }
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    public void editarDadosBasicos(String titulo, String editora, int ano, int novaQuantidadeTotal) {
        validarTextoObrigatorio(titulo, "Título");
        validarTextoObrigatorio(editora, "Editora");
        if (ano <= 0) {
            throw new IllegalArgumentException("Ano deve ser maior que zero.");
        }
        atualizarQuantidade(novaQuantidadeTotal);
        this.titulo = titulo.trim();
        this.editora = editora.trim();
        this.ano = ano;
    }

    public void registrarEmprestimoExemplar() {
        if (quantidadeDisponivel <= 0) {
            throw new IllegalStateException("Não há exemplares disponíveis para o item: " + titulo);
        }
        quantidadeDisponivel--;
    }

    public void registrarDevolucaoExemplar() {
        if (quantidadeDisponivel >= quantidadeTotal) {
            throw new IllegalStateException("Todos os exemplares deste item já estão no acervo.");
        }
        quantidadeDisponivel++;
    }

    public int consultarDisponibilidade() {
        return quantidadeDisponivel;
    }

    public int getQuantidadeEmprestada() {
        return quantidadeTotal - quantidadeDisponivel;
    }

    public abstract String getTipo();

    public abstract String getDetalhes();

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getEditora() {
        return editora;
    }

    public int getAno() {
        return ano;
    }

    public int getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    @Override
    public int compareTo(Item outro) {
        return this.titulo.compareToIgnoreCase(outro.titulo);
    }

    @Override
    public String toString() {
        return "[" + codigo + "] " + titulo + " (" + quantidadeDisponivel + " disp.)";
    }
}
