package br.unicamp.bibliotech.model;

import br.unicamp.bibliotech.strategy.PrazoLivro;

/**
 * Representa um livro do acervo.
 */
public class Livro extends Item {
    private String autor;

    public Livro(String codigo, String titulo, String editora, int ano, int quantidadeTotal, String autor) {
        super(codigo, titulo, editora, ano, quantidadeTotal, new PrazoLivro());
        validarTextoObrigatorio(autor, "Autor");
        this.autor = autor.trim();
    }

    @Override
    public int calcularPrazo() {
        return super.calcularPrazo();
    }

    @Override
    public String getTipo() {
        return "Livro";
    }

    @Override
    public String getDetalhes() {
        return "Autor: " + autor;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        validarTextoObrigatorio(autor, "Autor");
        this.autor = autor.trim();
    }
}
