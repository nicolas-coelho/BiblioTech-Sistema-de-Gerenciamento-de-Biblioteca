package br.unicamp.bibliotech.strategy;

/**
 * Estratégia de prazo de empréstimo para revistas (7 dias).
 */
public class PrazoRevista implements EstrategiaCalculoPrazo {
    public static final int DIAS_PRAZO = 7;

    @Override
    public int calcularPrazo() {
        return DIAS_PRAZO;
    }
}
