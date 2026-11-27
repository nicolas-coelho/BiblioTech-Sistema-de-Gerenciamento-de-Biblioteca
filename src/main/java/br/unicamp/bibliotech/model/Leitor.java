package br.unicamp.bibliotech.model;

import java.util.List;

/**
 * Representa um usuário com perfil de Leitor.
 */
public class Leitor extends Usuario {

    public Leitor(String nome, String email, String senha, String matricula) {
        super(nome, email, senha, matricula);
    }

    @Override
    public String getPerfil() {
        return "Leitor";
    }

    public List<Emprestimo> consultarEmprestimos(Biblioteca biblioteca) {
        if (biblioteca == null) {
            throw new IllegalArgumentException("Biblioteca não pode ser nula.");
        }
        return biblioteca.listarEmprestimosAtivos(this);
    }

    public List<Emprestimo> consultarHistorico(Biblioteca biblioteca) {
        if (biblioteca == null) {
            throw new IllegalArgumentException("Biblioteca não pode ser nula.");
        }
        return biblioteca.consultarHistorico(this);
    }
}
