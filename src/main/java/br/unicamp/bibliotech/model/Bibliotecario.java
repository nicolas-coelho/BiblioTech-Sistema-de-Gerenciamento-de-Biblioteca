package br.unicamp.bibliotech.model;

import br.unicamp.bibliotech.exception.PersistenciaException;
import java.util.List;

/**
 * Representa um usuário com perfil de Bibliotecário.
 */
public class Bibliotecario extends Usuario {

    public Bibliotecario(String nome, String email, String senha, String matriculaFuncional) {
        super(nome, email, senha, matriculaFuncional);
    }

    @Override
    public String getPerfil() {
        return "Bibliotecário";
    }

    public void cadastrarUsuario(Biblioteca biblioteca, Usuario usuario) throws PersistenciaException {
        biblioteca.cadastrarUsuario(usuario);
    }

    public void editarUsuario(Biblioteca biblioteca, String matricula, String nome, String email, String senha)
            throws PersistenciaException {
        biblioteca.editarUsuario(matricula, nome, email, senha);
    }

    public void removerUsuario(Biblioteca biblioteca, String matricula) throws PersistenciaException {
        biblioteca.removerUsuario(matricula);
    }

    public void cadastrarItem(Biblioteca biblioteca, Item item) throws PersistenciaException {
        biblioteca.cadastrarItem(item);
    }

    public void editarItem(Biblioteca biblioteca, String codigo, String titulo, String editora, int ano,
                           int quantidadeTotal, String campoEspecifico) throws PersistenciaException {
        biblioteca.editarItem(codigo, titulo, editora, ano, quantidadeTotal, campoEspecifico);
    }

    public void removerItem(Biblioteca biblioteca, String codigo) throws PersistenciaException {
        biblioteca.removerItem(codigo);
    }

    public Emprestimo registrarEmprestimo(Biblioteca biblioteca, Leitor leitor, Item item)
            throws PersistenciaException {
        return biblioteca.registrarEmprestimo(leitor, item);
    }

    public void registrarDevolucao(Biblioteca biblioteca, int idEmprestimo) throws PersistenciaException {
        biblioteca.registrarDevolucao(idEmprestimo);
    }

    public List<Emprestimo> listarAtrasos(Biblioteca biblioteca) {
        return biblioteca.listarAtrasos();
    }
}
