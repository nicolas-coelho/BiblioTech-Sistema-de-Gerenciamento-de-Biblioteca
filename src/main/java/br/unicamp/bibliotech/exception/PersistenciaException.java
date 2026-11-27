package br.unicamp.bibliotech.exception;

/**
 * Exceção lançada quando ocorre falha na leitura ou gravação dos arquivos XML.
 */
public class PersistenciaException extends Exception {
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
