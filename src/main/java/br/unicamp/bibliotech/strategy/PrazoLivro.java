package br.unicamp.bibliotech.strategy;

/**
 * Estratégia de prazo de empréstimo para livros (14 dias).
 */
public class PrazoLivro implements EstrategiaCalculoPrazo {
    public static final int DIAS_PRAZO = 14;

    @Override
    public int calcularPrazo() {
        return DIAS_PRAZO;
    }
}
