package br.unicamp.bibliotech.persistence;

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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Responsável pela leitura e gravação dos dados da biblioteca em arquivos XML.
 */
public class PersistenciaXML {
    private static final String ARQUIVO_USUARIOS = "usuarios.xml";
    private static final String ARQUIVO_ACERVO = "acervo.xml";
    private static final String ARQUIVO_EMPRESTIMOS = "emprestimos.xml";

    private final Path diretorio;

    public PersistenciaXML() {
        this(Path.of("dados"));
    }

    public PersistenciaXML(Path diretorio) {
        if (diretorio == null) {
            throw new IllegalArgumentException("Diretório de persistência não pode ser nulo.");
        }
        this.diretorio = diretorio;
    }

    public boolean existemArquivos() {
        return Files.exists(diretorio.resolve(ARQUIVO_USUARIOS))
                && Files.exists(diretorio.resolve(ARQUIVO_ACERVO))
                && Files.exists(diretorio.resolve(ARQUIVO_EMPRESTIMOS));
    }

    public void carregarDados(Biblioteca biblioteca) throws PersistenciaException {
        if (biblioteca == null) {
            throw new PersistenciaException("Biblioteca não pode ser nula.");
        }
        try {
            List<Usuario> usuarios = lerUsuarios();
            List<Item> itens = lerAcervo();

            Map<String, Leitor> leitoresPorMatricula = new HashMap<>();
            for (Usuario usuario : usuarios) {
                if (usuario instanceof Leitor leitor) {
                    leitoresPorMatricula.put(leitor.getMatricula(), leitor);
                }
            }
            Map<String, Item> itensPorCodigo = new HashMap<>();
            for (Item item : itens) {
                itensPorCodigo.put(item.getCodigo(), item);
            }

            List<Emprestimo> emprestimos = lerEmprestimos(leitoresPorMatricula, itensPorCodigo);
            int maiorId = 0;
            for (Emprestimo emp : emprestimos) {
                if (emp.getId() > maiorId) {
                    maiorId = emp.getId();
                }
            }
            biblioteca.restaurarEstado(usuarios, itens, emprestimos, maiorId + 1);
        } catch (PersistenciaException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new PersistenciaException("Dados inválidos encontrados nos arquivos XML.", e);
        }
    }

    public void salvarDados(Biblioteca biblioteca) throws PersistenciaException {
        if (biblioteca == null) {
            throw new PersistenciaException("Biblioteca não pode ser nula.");
        }
        try {
            Files.createDirectories(diretorio);
            gravarUsuarios(biblioteca.listarUsuarios());
            gravarAcervo(biblioteca.listarAcervo());
            gravarEmprestimos(biblioteca.listarTodosEmprestimos());
        } catch (IOException | ParserConfigurationException | TransformerException e) {
            throw new PersistenciaException("Erro ao salvar arquivos XML.", e);
        }
    }

    private List<Usuario> lerUsuarios() throws PersistenciaException {
        Path caminho = diretorio.resolve(ARQUIVO_USUARIOS);
        List<Usuario> usuarios = new ArrayList<>();
        if (!Files.exists(caminho)) {
            return usuarios;
        }
        Document doc = parseXml(caminho);
        NodeList nos = doc.getElementsByTagName("usuario");
        for (int i = 0; i < nos.getLength(); i++) {
            Element el = (Element) nos.item(i);
            String tipo = el.getAttribute("tipo");
            String matricula = textoFilho(el, "matricula");
            String nome = textoFilho(el, "nome");
            String email = textoFilho(el, "email");
            String senha = textoFilho(el, "senha");
            if ("bibliotecario".equalsIgnoreCase(tipo)) {
                usuarios.add(new Bibliotecario(nome, email, senha, matricula));
            } else if ("aluno".equalsIgnoreCase(tipo)) {
                String curso = textoFilho(el, "curso");
                usuarios.add(new Aluno(nome, email, senha, matricula, curso));
            } else if ("leitor".equalsIgnoreCase(tipo)) {
                usuarios.add(new Leitor(nome, email, senha, matricula));
            } else {
                throw new PersistenciaException("Tipo de usuário desconhecido no XML: " + tipo);
            }
        }
        return usuarios;
    }

    private List<Item> lerAcervo() throws PersistenciaException {
        Path caminho = diretorio.resolve(ARQUIVO_ACERVO);
        List<Item> itens = new ArrayList<>();
        if (!Files.exists(caminho)) {
            return itens;
        }
        Document doc = parseXml(caminho);
        NodeList nos = doc.getElementsByTagName("item");
        for (int i = 0; i < nos.getLength(); i++) {
            Element el = (Element) nos.item(i);
            String tipo = el.getAttribute("tipo");
            String codigo = textoFilho(el, "codigo");
            String titulo = textoFilho(el, "titulo");
            String editora = textoFilho(el, "editora");
            int ano = Integer.parseInt(textoFilho(el, "ano"));
            int quantidadeTotal = Integer.parseInt(textoFilho(el, "quantidadeTotal"));
            int quantidadeDisponivel = Integer.parseInt(textoFilho(el, "quantidadeDisponivel"));

            Item item;
            if ("livro".equalsIgnoreCase(tipo)) {
                String autor = textoFilho(el, "autor");
                item = new Livro(codigo, titulo, editora, ano, quantidadeTotal, autor);
            } else if ("revista".equalsIgnoreCase(tipo)) {
                int numeroEdicao = Integer.parseInt(textoFilho(el, "numeroEdicao"));
                item = new Revista(codigo, titulo, editora, ano, quantidadeTotal, numeroEdicao);
            } else {
                throw new PersistenciaException("Tipo de item desconhecido no XML: " + tipo);
            }
            item.definirDisponibilidadeInicial(quantidadeDisponivel);
            itens.add(item);
        }
        return itens;
    }

    private List<Emprestimo> lerEmprestimos(Map<String, Leitor> leitoresPorMatricula,
                                            Map<String, Item> itensPorCodigo) throws PersistenciaException {
        Path caminho = diretorio.resolve(ARQUIVO_EMPRESTIMOS);
        List<Emprestimo> emprestimos = new ArrayList<>();
        if (!Files.exists(caminho)) {
            return emprestimos;
        }
        Document doc = parseXml(caminho);
        NodeList nos = doc.getElementsByTagName("emprestimo");
        for (int i = 0; i < nos.getLength(); i++) {
            Element el = (Element) nos.item(i);
            int id = Integer.parseInt(textoFilho(el, "id"));
            String matriculaLeitor = textoFilho(el, "leitorMatricula");
            String codigoItem = textoFilho(el, "itemCodigo");

            Leitor leitor = leitoresPorMatricula.get(matriculaLeitor);
            Item item = itensPorCodigo.get(codigoItem);
            if (leitor == null || item == null) {
                throw new PersistenciaException("Empréstimo #" + id + " referencia leitor ou item inexistente.");
            }

            LocalDate dataEmprestimo = LocalDate.parse(textoFilho(el, "dataEmprestimo"));
            LocalDate dataPrevista = LocalDate.parse(textoFilho(el, "dataPrevistaDevolucao"));
            String textoDevolucao = textoFilhoOpcional(el, "dataDevolucao");
            LocalDate dataDevolucao = textoDevolucao.isEmpty() ? null : LocalDate.parse(textoDevolucao);
            double multa = Double.parseDouble(textoFilho(el, "multa"));
            boolean ativo = Boolean.parseBoolean(textoFilho(el, "ativo"));

            emprestimos.add(new Emprestimo(id, leitor, item, dataEmprestimo,
                    dataPrevista, dataDevolucao, multa, ativo));
        }
        return emprestimos;
    }

    private void gravarUsuarios(List<Usuario> usuarios)
            throws ParserConfigurationException, TransformerException, IOException {
        Document doc = novoDocumento();
        Element raiz = doc.createElement("usuarios");
        doc.appendChild(raiz);

        for (Usuario usuario : usuarios) {
            Element el = doc.createElement("usuario");
            String tipo;
            if (usuario instanceof Bibliotecario) {
                tipo = "bibliotecario";
            } else if (usuario instanceof Aluno) {
                tipo = "aluno";
            } else {
                tipo = "leitor";
            }
            el.setAttribute("tipo", tipo);
            adicionarElementoTexto(doc, el, "matricula", usuario.getMatricula());
            adicionarElementoTexto(doc, el, "nome", usuario.getNome());
            adicionarElementoTexto(doc, el, "email", usuario.getEmail());
            adicionarElementoTexto(doc, el, "senha", usuario.getSenha());
            if (usuario instanceof Aluno aluno) {
                adicionarElementoTexto(doc, el, "curso", aluno.getCurso());
            }
            raiz.appendChild(el);
        }
        salvarDocumento(doc, diretorio.resolve(ARQUIVO_USUARIOS));
    }

    private void gravarAcervo(List<Item> itens)
            throws ParserConfigurationException, TransformerException, IOException {
        Document doc = novoDocumento();
        Element raiz = doc.createElement("acervo");
        doc.appendChild(raiz);

        for (Item item : itens) {
            Element el = doc.createElement("item");
            el.setAttribute("tipo", item instanceof Livro ? "livro" : "revista");
            adicionarElementoTexto(doc, el, "codigo", item.getCodigo());
            adicionarElementoTexto(doc, el, "titulo", item.getTitulo());
            adicionarElementoTexto(doc, el, "editora", item.getEditora());
            adicionarElementoTexto(doc, el, "ano", String.valueOf(item.getAno()));
            adicionarElementoTexto(doc, el, "quantidadeTotal", String.valueOf(item.getQuantidadeTotal()));
            adicionarElementoTexto(doc, el, "quantidadeDisponivel", String.valueOf(item.getQuantidadeDisponivel()));
            if (item instanceof Livro livro) {
                adicionarElementoTexto(doc, el, "autor", livro.getAutor());
            } else if (item instanceof Revista revista) {
                adicionarElementoTexto(doc, el, "numeroEdicao", String.valueOf(revista.getNumeroEdicao()));
            }
            raiz.appendChild(el);
        }
        salvarDocumento(doc, diretorio.resolve(ARQUIVO_ACERVO));
    }

    private void gravarEmprestimos(List<Emprestimo> emprestimos)
            throws ParserConfigurationException, TransformerException, IOException {
        Document doc = novoDocumento();
        Element raiz = doc.createElement("emprestimos");
        doc.appendChild(raiz);

        for (Emprestimo emp : emprestimos) {
            Element el = doc.createElement("emprestimo");
            adicionarElementoTexto(doc, el, "id", String.valueOf(emp.getId()));
            adicionarElementoTexto(doc, el, "leitorMatricula", emp.getLeitor().getMatricula());
            adicionarElementoTexto(doc, el, "itemCodigo", emp.getItem().getCodigo());
            adicionarElementoTexto(doc, el, "dataEmprestimo", emp.getDataEmprestimo().toString());
            adicionarElementoTexto(doc, el, "dataPrevistaDevolucao", emp.getDataPrevistaDevolucao().toString());
            adicionarElementoTexto(doc, el, "dataDevolucao",
                    emp.getDataDevolucao() != null ? emp.getDataDevolucao().toString() : "");
            adicionarElementoTexto(doc, el, "multa", String.valueOf(emp.getMulta()));
            adicionarElementoTexto(doc, el, "ativo", String.valueOf(emp.isAtivo()));
            raiz.appendChild(el);
        }
        salvarDocumento(doc, diretorio.resolve(ARQUIVO_EMPRESTIMOS));
    }

    private Document parseXml(Path caminho) throws PersistenciaException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(caminho.toFile());
            doc.getDocumentElement().normalize();
            return doc;
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new PersistenciaException("Falha ao ler arquivo XML: " + caminho.getFileName(), e);
        }
    }

    private Document novoDocumento() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        return factory.newDocumentBuilder().newDocument();
    }

    private void salvarDocumento(Document doc, Path caminho) throws TransformerException, IOException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        try (var out = Files.newOutputStream(caminho)) {
            transformer.transform(new DOMSource(doc), new StreamResult(out));
        }
    }

    private void adicionarElementoTexto(Document doc, Element pai, String nome, String valor) {
        Element filho = doc.createElement(nome);
        filho.setTextContent(valor != null ? valor : "");
        pai.appendChild(filho);
    }

    private String textoFilho(Element pai, String nome) throws PersistenciaException {
        NodeList lista = pai.getElementsByTagName(nome);
        if (lista.getLength() == 0) {
            throw new PersistenciaException("Elemento obrigatório ausente no XML: " + nome);
        }
        Node no = lista.item(0);
        return no.getTextContent().trim();
    }

    private String textoFilhoOpcional(Element pai, String nome) {
        NodeList lista = pai.getElementsByTagName(nome);
        if (lista.getLength() == 0) {
            return "";
        }
        return lista.item(0).getTextContent().trim();
    }
}
