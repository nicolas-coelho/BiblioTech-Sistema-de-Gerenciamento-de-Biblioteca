package br.unicamp.bibliotech.model;

/**
 * Representa um usuário com perfil de Aluno (especialização de Leitor com curso e RA).
 */
public class Aluno extends Leitor {
    private String curso;

    public Aluno(String nome, String email, String senha, String ra, String curso) {
        super(nome, email, senha, ra);
        validarTextoObrigatorio(curso, "Curso");
        this.curso = curso.trim();
    }

    @Override
    public String getPerfil() {
        return "Aluno";
    }

    public String getRa() {
        return getMatricula();
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        validarTextoObrigatorio(curso, "Curso");
        this.curso = curso.trim();
    }

    @Override
    public String toString() {
        return getNome() + " (RA " + getRa() + " - " + curso + ")";
    }
}
