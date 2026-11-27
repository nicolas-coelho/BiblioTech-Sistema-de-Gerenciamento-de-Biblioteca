package br.unicamp.bibliotech.model;

/**
 * Contrato para entidades que podem ser autenticadas por e-mail e senha.
 */
public interface Autenticavel {
    boolean autenticar(String email, String senha);
}
