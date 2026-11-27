package br.unicamp.bibliotech.model;

import br.unicamp.bibliotech.exception.AutenticacaoException;
import br.unicamp.bibliotech.exception.PersistenciaException;
import br.unicamp.bibliotech.persistence.PersistenciaXML;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Núcleo do sistema de biblioteca: centraliza usuários, acervo, empréstimos e persistência.
 */
public class Biblioteca {
    private final List<Usuario> usuarios;
    private final List<Item> acervo;
    private final List<Emprestimo> emprestimos;
    private int proximoIdEmprestimo;
    private PersistenciaXML persistencia;

    public Biblioteca() {
        this(null);
    }

    public Biblioteca(PersistenciaXML persistencia) {
        this.usuarios = new ArrayList<>();
        this.acervo = new ArrayList<>();
        this.emprestimos = new ArrayList<>();
        this.proximoIdEmprestimo = 1;
        this.persistencia = persistencia;
    }

    public void setPersistencia(PersistenciaXML persistencia) {
        this.persistencia = persistencia;
    }

    public PersistenciaXML getPersistencia() {
        return persistencia;
    }

    public Usuario autenticar(String email, String senha) throws AutenticacaoException {
        if (email == null || email.trim().isEmpty() || senha == null || senha.isEmpty()) {
            throw new AutenticacaoException("Informe e-mail e senha.");
        }
        for (Usuario usuario : usuarios) {
            if (usuario.autenticar(email, senha)) {
                return usuario;
            }
        }
        throw new AutenticacaoException("E-mail ou senha inválidos.");
    }

    public void cadastrarUsuario(Usuario usuario) throws PersistenciaException {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        for (Usuario existente : usuarios) {
            if (existente.getMatricula().equalsIgnoreCase(usuario.getMatricula())) {
                throw new IllegalArgumentException("Já existe usuário com a matrícula " + usuario.getMatricula() + ".");
            }
            if (existente.getEmail().equalsIgnoreCase(usuario.getEmail())) {
                throw new IllegalArgumentException("Já existe usuário com o e-mail " + usuario.getEmail() + ".");
            }
        }
        usuarios.add(usuario);
        salvarDadosSeConfigurado();
    }

    public void editarUsuario(String matricula, String nome, String email, String senha)
            throws PersistenciaException {
        Usuario alvo = buscarUsuarioPorMatricula(matricula);
        if (alvo == null) {
            throw new IllegalArgumentException("Usuário não encontrado: " + matricula);
        }
        for (Usuario existente : usuarios) {
            if (!existente.getMatricula().equalsIgnoreCase(matricula)
                    && existente.getEmail().equalsIgnoreCase(email.trim())) {
                throw new IllegalArgumentException("Já existe outro usuário com o e-mail " + email + ".");
            }
        }
        alvo.editarDados(nome, email, senha);
        salvarDadosSeConfigurado();
    }

    public void removerUsuario(String matricula) throws PersistenciaException {
        Usuario alvo = buscarUsuarioPorMatricula(matricula);
        if (alvo == null) {
            throw new IllegalArgumentException("Usuário não encontrado: " + matricula);
        }
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.isAtivo()
                    && emprestimo.getLeitor().getMatricula().equalsIgnoreCase(matricula)) {
                throw new IllegalStateException("Não é possível remover usuário com empréstimo ativo.");
            }
        }
        usuarios.remove(alvo);
        salvarDadosSeConfigurado();
    }

    public Usuario buscarUsuarioPorMatricula(String matricula) {
        if (matricula == null) {
            return null;
        }
        for (Usuario usuario : usuarios) {
            if (usuario.getMatricula().equalsIgnoreCase(matricula.trim())) {
                return usuario;
            }
        }
        return null;
    }

    public List<Usuario> listarUsuarios() {
        return Collections.unmodifiableList(new ArrayList<>(usuarios));
    }

    public List<Leitor> listarLeitores() {
        List<Leitor> leitores = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Leitor leitor) {
                leitores.add(leitor);
            }
        }
        return leitores;
    }

    public void cadastrarItem(Item item) throws PersistenciaException {
        if (item == null) {
            throw new IllegalArgumentException("Item não pode ser nulo.");
        }
        if (buscarItemPorCodigo(item.getCodigo()) != null) {
            throw new IllegalArgumentException("Já existe item com o código " + item.getCodigo() + ".");
        }
        acervo.add(item);
        salvarDadosSeConfigurado();
    }

    public void editarItem(String codigo, String titulo, String editora, int ano,
                           int quantidadeTotal, String campoEspecifico) throws PersistenciaException {
        Item alvo = buscarItemPorCodigo(codigo);
        if (alvo == null) {
            throw new IllegalArgumentException("Item não encontrado: " + codigo);
        }
        alvo.editarDadosBasicos(titulo, editora, ano, quantidadeTotal);
        if (alvo instanceof Livro livro) {
            livro.setAutor(campoEspecifico);
        } else if (alvo instanceof Revista revista) {
            try {
                int edicao = Integer.parseInt(campoEspecifico.trim());
                revista.setNumeroEdicao(edicao);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Número da edição deve ser um número inteiro positivo.");
            }
        }
        salvarDadosSeConfigurado();
    }

    public void removerItem(String codigo) throws PersistenciaException {
        Item alvo = buscarItemPorCodigo(codigo);
        if (alvo == null) {
            throw new IllegalArgumentException("Item não encontrado: " + codigo);
        }
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.isAtivo()
                    && emprestimo.getItem().getCodigo().equalsIgnoreCase(codigo)) {
                throw new IllegalStateException("Não é possível remover item com empréstimo ativo.");
            }
        }
        acervo.remove(alvo);
        salvarDadosSeConfigurado();
    }

    public Item buscarItemPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Item item : acervo) {
            if (item.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return item;
            }
        }
        return null;
    }

    public List<Item> pesquisarItens(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listarAcervo();
        }
        String busca = termo.trim().toLowerCase();
        List<Item> encontrados = new ArrayList<>();
        for (Item item : acervo) {
            boolean corresponde = item.getCodigo().toLowerCase().contains(busca)
                    || item.getTitulo().toLowerCase().contains(busca)
                    || item.getEditora().toLowerCase().contains(busca)
                    || item.getTipo().toLowerCase().contains(busca)
                    || item.getDetalhes().toLowerCase().contains(busca);
            if (corresponde) {
                encontrados.add(item);
            }
        }
        Collections.sort(encontrados);
        return encontrados;
    }

    public List<Item> listarAcervo() {
        List<Item> copia = new ArrayList<>(acervo);
        Collections.sort(copia);
        return copia;
    }

    public Emprestimo registrarEmprestimo(Leitor leitor, Item item) throws PersistenciaException {
        return registrarEmprestimo(leitor, item, LocalDate.now());
    }

    public Emprestimo registrarEmprestimo(Leitor leitor, Item item, LocalDate dataEmprestimo)
            throws PersistenciaException {
        if (leitor == null) {
            throw new IllegalArgumentException("Selecione um leitor.");
        }
        if (item == null) {
            throw new IllegalArgumentException("Selecione um item.");
        }
        if (buscarUsuarioPorMatricula(leitor.getMatricula()) == null) {
            throw new IllegalArgumentException("Leitor não cadastrado no sistema.");
        }
        if (buscarItemPorCodigo(item.getCodigo()) == null) {
            throw new IllegalArgumentException("Item não cadastrado no acervo.");
        }
        item.registrarEmprestimoExemplar();
        Emprestimo emprestimo = new Emprestimo(proximoIdEmprestimo++, leitor, item, dataEmprestimo);
        emprestimos.add(emprestimo);
        salvarDadosSeConfigurado();
        return emprestimo;
    }

    public Emprestimo registrarDevolucao(int idEmprestimo) throws PersistenciaException {
        return registrarDevolucao(idEmprestimo, LocalDate.now());
    }

    public Emprestimo registrarDevolucao(int idEmprestimo, LocalDate dataDevolucao)
            throws PersistenciaException {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getId() == idEmprestimo) {
                emprestimo.registrarDevolucao(dataDevolucao);
                salvarDadosSeConfigurado();
                return emprestimo;
            }
        }
        throw new IllegalArgumentException("Empréstimo não encontrado: #" + idEmprestimo);
    }

    public List<Emprestimo> listarEmprestimosAtivos() {
        List<Emprestimo> ativos = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.isAtivo()) {
                ativos.add(emprestimo);
            }
        }
        return ativos;
    }

    public List<Emprestimo> listarEmprestimosAtivos(Leitor leitor) {
        if (leitor == null) {
            return List.of();
        }
        List<Emprestimo> ativos = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.isAtivo()
                    && emprestimo.getLeitor().getMatricula().equalsIgnoreCase(leitor.getMatricula())) {
                ativos.add(emprestimo);
            }
        }
        return ativos;
    }

    public List<Emprestimo> listarAtrasos() {
        return listarAtrasos(LocalDate.now());
    }

    public List<Emprestimo> listarAtrasos(LocalDate referencia) {
        List<Emprestimo> atrasados = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.estaAtrasado(referencia)) {
                atrasados.add(emprestimo);
            }
        }
        return atrasados;
    }

    public List<Emprestimo> consultarHistorico(Leitor leitor) {
        if (leitor == null) {
            return Collections.unmodifiableList(new ArrayList<>(emprestimos));
        }
        List<Emprestimo> historico = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getLeitor().getMatricula().equalsIgnoreCase(leitor.getMatricula())) {
                historico.add(emprestimo);
            }
        }
        return historico;
    }

    public List<Emprestimo> listarTodosEmprestimos() {
        return Collections.unmodifiableList(new ArrayList<>(emprestimos));
    }

    public void carregarDados() throws PersistenciaException {
        if (persistencia == null) {
            throw new PersistenciaException("Persistência XML não configurada.");
        }
        persistencia.carregarDados(this);
    }

    public void salvarDados() throws PersistenciaException {
        if (persistencia == null) {
            throw new PersistenciaException("Persistência XML não configurada.");
        }
        persistencia.salvarDados(this);
    }

    public void limparDadosEmMemoria() {
        usuarios.clear();
        acervo.clear();
        emprestimos.clear();
        proximoIdEmprestimo = 1;
    }

    public void restaurarEstado(List<Usuario> novosUsuarios, List<Item> novosItens,
                                List<Emprestimo> novosEmprestimos, int proximoId) {
        limparDadosEmMemoria();
        usuarios.addAll(novosUsuarios);
        acervo.addAll(novosItens);
        emprestimos.addAll(novosEmprestimos);
        this.proximoIdEmprestimo = Math.max(1, proximoId);
    }

    public void carregarDadosIniciais() throws PersistenciaException {
        limparDadosEmMemoria();
        usuarios.add(new Bibliotecario("Bibliotecário Admin", "admin@bibliotech.com", "1234", "BIB001"));
        usuarios.add(new Leitor("João Silva", "joao@bibliotech.com", "1234", "RA1001"));
        usuarios.add(new Leitor("Maria Souza", "maria@bibliotech.com", "1234", "RA1002"));

        acervo.add(new Livro("L001", "Programação Orientada a Objetos em Java", "Campus", 2022, 3, "Deitel"));
        acervo.add(new Livro("L002", "Código Limpo", "Alta Books", 2009, 2, "Robert C. Martin"));
        acervo.add(new Livro("L003", "Estruturas de Dados e Algoritmos", "Novatec", 2021, 2, "Loiane Groner"));
        acervo.add(new Revista("R001", "Revista Ciência Hoje", "SBPC", 2025, 2, 412));
        acervo.add(new Revista("R002", "Mundo Java", "Editora Europa", 2024, 3, 89));

        salvarDadosSeConfigurado();
    }

    private void salvarDadosSeConfigurado() throws PersistenciaException {
        if (persistencia != null) {
            persistencia.salvarDados(this);
        }
    }
}
