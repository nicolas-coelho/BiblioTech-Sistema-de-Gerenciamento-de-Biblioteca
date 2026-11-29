package br.unicamp.bibliotech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unicamp.bibliotech.exception.AutenticacaoException;
import br.unicamp.bibliotech.exception.PersistenciaException;
import br.unicamp.bibliotech.model.Aluno;
import br.unicamp.bibliotech.model.Biblioteca;
import br.unicamp.bibliotech.model.Bibliotecario;
import br.unicamp.bibliotech.model.Emprestimo;
import br.unicamp.bibliotech.model.Leitor;
import br.unicamp.bibliotech.model.Livro;
import br.unicamp.bibliotech.model.Revista;
import br.unicamp.bibliotech.persistence.PersistenciaXML;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PersistenciaXMLTest {

    @TempDir
    Path diretorioTemp;

    @Test
    void deveSalvarECarregarUsuariosAcervoEEmprestimosEmXML()
            throws PersistenciaException, AutenticacaoException {
        PersistenciaXML persistencia = new PersistenciaXML(diretorioTemp);
        Biblioteca origem = new Biblioteca(persistencia);

        Bibliotecario bib = new Bibliotecario("Ana", "ana@bib.com", "segredo", "BIB99");
        Leitor leitor = new Leitor("Pedro", "pedro@bib.com", "123", "RA99");
        Aluno aluno = new Aluno("Carla", "carla@unicamp.br", "456", "RA2026", "Engenharia de Computação");
        Livro livro = new Livro("L99", "Arquitetura Limpa", "Alta Books", 2019, 3, "Robert Martin");
        Revista revista = new Revista("R99", "Tech Brasil", "Abril", 2026, 2, 15);

        origem.cadastrarUsuario(bib);
        origem.cadastrarUsuario(leitor);
        origem.cadastrarUsuario(aluno);
        origem.cadastrarItem(livro);
        origem.cadastrarItem(revista);

        LocalDate dataEmp = LocalDate.of(2026, 11, 1);
        Emprestimo ativo = origem.registrarEmprestimo(leitor, livro, dataEmp);
        Emprestimo devolvido = origem.registrarEmprestimo(leitor, revista, dataEmp);
        origem.registrarDevolucao(devolvido.getId(), LocalDate.of(2026, 11, 10));

        assertTrue(persistencia.existemArquivos());

        Biblioteca destino = new Biblioteca(persistencia);
        destino.carregarDados();

        assertEquals(3, destino.listarUsuarios().size());
        assertEquals(2, destino.listarAcervo().size());
        assertEquals(2, destino.listarTodosEmprestimos().size());
        assertNotNull(destino.autenticar("ana@bib.com", "segredo"));
        Aluno alunoRecarregado = (Aluno) destino.autenticar("carla@unicamp.br", "456");
        assertEquals("RA2026", alunoRecarregado.getRa());
        assertEquals("Engenharia de Computação", alunoRecarregado.getCurso());

        assertEquals(2, destino.buscarItemPorCodigo("L99").consultarDisponibilidade());
        assertEquals(2, destino.buscarItemPorCodigo("R99").consultarDisponibilidade());

        assertEquals(1, destino.listarEmprestimosAtivos().size());
        assertEquals(ativo.getId(), destino.listarEmprestimosAtivos().get(0).getId());

        Emprestimo recarregadoDevolvido = destino.listarTodosEmprestimos().stream()
                .filter(e -> e.getId() == devolvido.getId())
                .findFirst()
                .orElseThrow();
        assertFalse(recarregadoDevolvido.isAtivo());
        assertEquals(4.0, recarregadoDevolvido.getMulta());
    }

    @Test
    void deveLancarPersistenciaExceptionQuandoXmlEstiverCorrompido() throws IOException {
        Files.writeString(diretorioTemp.resolve("usuarios.xml"), "<usuarios><usuario>");
        PersistenciaXML persistencia = new PersistenciaXML(diretorioTemp);
        Biblioteca biblioteca = new Biblioteca(persistencia);

        assertThrows(PersistenciaException.class, biblioteca::carregarDados);
    }
}
