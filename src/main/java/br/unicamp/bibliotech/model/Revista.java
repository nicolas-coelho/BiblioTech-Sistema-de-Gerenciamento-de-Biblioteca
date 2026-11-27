package br.unicamp.bibliotech.model;

import br.unicamp.bibliotech.strategy.PrazoRevista;

/**
 * Representa uma revista do acervo.
 */
public class Revista extends Item {
    private int numeroEdicao;

    public Revista(String codigo, String titulo, String editora, int ano, int quantidadeTotal, int numeroEdicao) {
        super(codigo, titulo, editora, ano, quantidadeTotal, new PrazoRevista());
        if (numeroEdicao <= 0) {
            throw new IllegalArgumentException("Número da edição deve ser maior que zero.");
        }
        this.numeroEdicao = numeroEdicao;
    }

    @Override
    public int calcularPrazo() {
        return super.calcularPrazo();
    }

    @Override
    public String getTipo() {
        return "Revista";
    }

    @Override
    public String getDetalhes() {
        return "Edição nº " + numeroEdicao;
    }

    public int getNumeroEdicao() {
        return numeroEdicao;
    }

    public void setNumeroEdicao(int numeroEdicao) {
        if (numeroEdicao <= 0) {
            throw new IllegalArgumentException("Número da edição deve ser maior que zero.");
        }
        this.numeroEdicao = numeroEdicao;
    }
}
