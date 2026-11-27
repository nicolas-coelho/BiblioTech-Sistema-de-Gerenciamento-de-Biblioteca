package br.unicamp.bibliotech.model;

/**
 * Classe abstrata que representa um usuário do sistema de biblioteca.
 */
public abstract class Usuario implements Autenticavel {
    private String nome;
    private String email;
    private String senha;
    private final String matricula;

    protected Usuario(String nome, String email, String senha, String matricula) {
        validarTextoObrigatorio(nome, "Nome");
        validarTextoObrigatorio(email, "E-mail");
        validarTextoObrigatorio(senha, "Senha");
        validarTextoObrigatorio(matricula, "Matrícula");
        this.nome = nome.trim();
        this.email = email.trim();
        this.senha = senha;
        this.matricula = matricula.trim();
    }

    protected static void validarTextoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio.");
        }
    }

    @Override
    public boolean autenticar(String email, String senha) {
        if (email == null || senha == null) {
            return false;
        }
        return this.email.equalsIgnoreCase(email.trim()) && this.senha.equals(senha);
    }

    public void editarDados(String nome, String email, String senha) {
        validarTextoObrigatorio(nome, "Nome");
        validarTextoObrigatorio(email, "E-mail");
        validarTextoObrigatorio(senha, "Senha");
        this.nome = nome.trim();
        this.email = email.trim();
        this.senha = senha;
    }

    public abstract String getPerfil();

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public String getMatricula() {
        return matricula;
    }

    @Override
    public String toString() {
        return nome + " (" + matricula + ")";
    }
}
