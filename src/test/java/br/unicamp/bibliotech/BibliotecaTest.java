package br.unicamp.bibliotech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unicamp.bibliotech.exception.AutenticacaoException;
import br.unicamp.bibliotech.exception.PersistenciaException;
import br.unicamp.bibliotech.model.Aluno;
import br.unicamp.bibliotech.model.Biblioteca;
import br.unicamp.bibliotech.model.Bibliotecario;
import br.unicamp.bibliotech.model.Emprestimo;
import br.unicamp.bibliotech.model.Item;
import br.unicamp.bibliotech.model.Leitor;
import br.unicamp.bibliotech.model.Livro;
import br.unicamp.bibliotech.model.Revista;
import br.unicamp.bibliotech.model.Usuario;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BibliotecaTest {
    private Biblioteca biblioteca;
    private Bibliotecario bibliotecario;
    private Leitor leitor1;
    private Leitor leitor2;
    private Livro livro;
    private Revista revista;

    @BeforeEach
    void setUp() throws PersistenciaException {
        biblioteca = new Biblioteca();
        bibliotecario = new Bibliotecario("Admin", "admin@bib.com", "1234", "BIB01");
        leitor1 = new Leitor("João", "joao@bib.com", "1234", "RA01");
        leitor2 = new Leitor("Maria", "maria@bib.com", "1234", "RA02");
        livro = new Livro("L01", "Java POO", "Campus", 2023, 2, "Deitel");
        revista = new Revista("R01", "Ciência Hoje", "SBPC", 2025, 1, 400);

        bibliotecario.cadastrarUsuario(biblioteca, bibliotecario);
        bibliotecario.cadastrarUsuario(biblioteca, leitor1);
        bibliotecario.cadastrarUsuario(biblioteca, leitor2);
        bibliotecario.cadastrarItem(biblioteca, livro);
        bibliotecario.cadastrarItem(biblioteca, revista);
    }

    @Test
    void deveAutenticarUsuariosValidosELancarExcecaoParaCredenciaisInvalidas() throws AutenticacaoException {
        Usuario u1 = biblioteca.autenticar("admin@bib.com", "1234");
        Usuario u2 = biblioteca.autenticar("joao@bib.com", "1234");

        assertInstanceOf(Bibliotecario.class, u1);
        assertInstanceOf(Leitor.class, u2);

        assertThrows(AutenticacaoException.class, () -> biblioteca.autenticar("joao@bib.com", "errada"));
        assertThrows(AutenticacaoException.class, () -> biblioteca.autenticar("naoexiste@bib.com", "1234"));
    }

    @Test
    void deveAplicarPadraoStrategyNosPrazosDeLivroERevista() {
        assertEquals(14, livro.calcularPrazo());
        assertEquals(7, revista.calcularPrazo());
    }

    @Test
    void deveGerenciarUsuariosValidandoDuplicidadeEEmprestimoAtivo() throws PersistenciaException {
        assertThrows(IllegalArgumentException.class,
                () -> bibliotecario.cadastrarUsuario(biblioteca, new Leitor("Outro", "joao@bib.com", "1", "RA99")));

        bibliotecario.editarUsuario(biblioteca, "RA02", "Maria Silva", "maria.silva@bib.com", "nova");
        assertEquals("Maria Silva", biblioteca.buscarUsuarioPorMatricula("RA02").getNome());

        bibliotecario.registrarEmprestimo(biblioteca, leitor1, livro);
        assertThrows(IllegalStateException.class, () -> bibliotecario.removerUsuario(biblioteca, "RA01"));

        bibliotecario.removerUsuario(biblioteca, "RA02");
        assertEquals(2, biblioteca.listarUsuarios().size());
    }

    @Test
    void deveGerenciarItensAcervoEPesquisarPorTermo() throws PersistenciaException {
        List<Item> busca = biblioteca.pesquisarItens("Deitel");
        assertEquals(1, busca.size());
        assertEquals("L01", busca.get(0).getCodigo());

        bibliotecario.registrarEmprestimo(biblioteca, leitor1, livro);
        assertEquals(1, livro.consultarDisponibilidade());

        assertThrows(IllegalArgumentException.class,
                () -> bibliotecario.editarItem(biblioteca, "L01", "Java POO", "Campus", 2023, 0, "Deitel"));
        assertThrows(IllegalStateException.class, () -> bibliotecario.removerItem(biblioteca, "L01"));

        bibliotecario.removerItem(biblioteca, "R01");
        assertEquals(1, biblioteca.listarAcervo().size());
    }

    @Test
    void deveRegistrarEmprestimoEDevolucaoNoPrazoEComAtraso() throws PersistenciaException {
        LocalDate dataEmp = LocalDate.of(2026, 10, 1);
        Emprestimo empLivro = biblioteca.registrarEmprestimo(leitor1, livro, dataEmp);
        Emprestimo empRevista = biblioteca.registrarEmprestimo(leitor2, revista, dataEmp);

        assertEquals(LocalDate.of(2026, 10, 15), empLivro.getDataPrevistaDevolucao());
        assertEquals(LocalDate.of(2026, 10, 8), empRevista.getDataPrevistaDevolucao());
        assertEquals(1, leitor1.consultarEmprestimos(biblioteca).size());

        List<Emprestimo> atrasosDia10 = biblioteca.listarAtrasos(LocalDate.of(2026, 10, 10));
        assertEquals(1, atrasosDia10.size());
        assertEquals(empRevista.getId(), atrasosDia10.get(0).getId());
        assertEquals(4.0, atrasosDia10.get(0).calcularMulta(LocalDate.of(2026, 10, 10)));

        biblioteca.registrarDevolucao(empLivro.getId(), LocalDate.of(2026, 10, 15));
        assertFalse(empLivro.isAtivo());
        assertEquals(0.0, empLivro.getMulta());
        assertEquals(2, livro.consultarDisponibilidade());

        biblioteca.registrarDevolucao(empRevista.getId(), LocalDate.of(2026, 10, 11));
        assertFalse(empRevista.isAtivo());
        assertEquals(6.0, empRevista.getMulta());
        assertTrue(leitor1.consultarEmprestimos(biblioteca).isEmpty());
        assertEquals(1, leitor1.consultarHistorico(biblioteca).size());
        assertEquals(2, biblioteca.consultarHistorico(null).size());
    }

    @Test
    void deveCadastrarAutenticarEEmprestarParaUsuarioAluno()
            throws PersistenciaException, AutenticacaoException {
        Aluno aluno = new Aluno("Lucas Mendes", "lucas@unicamp.br", "abc123", "281999", "Ciência da Computação");
        biblioteca.cadastrarUsuario(aluno);

        Usuario autenticado = biblioteca.autenticar("lucas@unicamp.br", "abc123");
        Aluno alunoAutenticado = assertInstanceOf(Aluno.class, autenticado);
        assertEquals("Aluno", alunoAutenticado.getPerfil());
        assertEquals("281999", alunoAutenticado.getRa());
        assertEquals("Ciência da Computação", alunoAutenticado.getCurso());
        assertTrue(biblioteca.listarLeitores().contains(aluno));

        Emprestimo emprestimo = biblioteca.registrarEmprestimo(aluno, livro, LocalDate.of(2026, 11, 1));
        assertEquals(1, aluno.consultarEmprestimos(biblioteca).size());
        assertEquals(1, aluno.consultarHistorico(biblioteca).size());
        assertEquals(emprestimo.getId(), aluno.consultarEmprestimos(biblioteca).get(0).getId());
    }
}
