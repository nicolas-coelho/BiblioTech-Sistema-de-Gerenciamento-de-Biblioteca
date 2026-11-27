package br.unicamp.bibliotech.exception;

/**
 * Exceção lançada quando as credenciais informadas na autenticação são inválidas.
 */
public class AutenticacaoException extends Exception {
    private static final long serialVersionUID = 1L;

    public AutenticacaoException(String mensagem) {
        super(mensagem);
    }
}
