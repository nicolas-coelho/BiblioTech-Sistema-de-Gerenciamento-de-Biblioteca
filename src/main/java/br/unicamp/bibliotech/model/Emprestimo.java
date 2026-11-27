package br.unicamp.bibliotech.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Representa um empréstimo de um item para um leitor.
 */
public class Emprestimo {
    public static final double VALOR_MULTA_DIA = 2.0;

    private final int id;
    private final Leitor leitor;
    private final Item item;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private double multa;
    private boolean ativo;

    public Emprestimo(int id, Leitor leitor, Item item, LocalDate dataEmprestimo) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID do empréstimo deve ser positivo.");
        }
        if (leitor == null || item == null || dataEmprestimo == null) {
            throw new IllegalArgumentException("Leitor, item e data de empréstimo são obrigatórios.");
        }
        this.id = id;
        this.leitor = leitor;
        this.item = item;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataEmprestimo.plusDays(item.calcularPrazo());
        this.dataDevolucao = null;
        this.multa = 0.0;
        this.ativo = true;
    }

    public Emprestimo(int id, Leitor leitor, Item item, LocalDate dataEmprestimo,
                      LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao,
                      double multa, boolean ativo) {
        this.id = id;
        this.leitor = leitor;
        this.item = item;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
        this.dataDevolucao = dataDevolucao;
        this.multa = multa;
        this.ativo = ativo;
    }

    public LocalDate calcularDataDevolucao() {
        return dataEmprestimo.plusDays(item.calcularPrazo());
    }

    public long calcularDiasAtraso() {
        return calcularDiasAtraso(LocalDate.now());
    }

    public long calcularDiasAtraso(LocalDate referencia) {
        LocalDate dataRef = ativo ? referencia : (dataDevolucao != null ? dataDevolucao : referencia);
        if (dataRef.isAfter(dataPrevistaDevolucao)) {
            return ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataRef);
        }
        return 0;
    }

    public double calcularMulta() {
        return calcularMulta(LocalDate.now());
    }

    public double calcularMulta(LocalDate referencia) {
        if (!ativo) {
            return multa;
        }
        return calcularDiasAtraso(referencia) * VALOR_MULTA_DIA;
    }

    public void registrarDevolucao() {
        registrarDevolucao(LocalDate.now());
    }

    public void registrarDevolucao(LocalDate dataDevolucao) {
        if (!ativo) {
            throw new IllegalStateException("Este empréstimo já foi devolvido.");
        }
        if (dataDevolucao == null) {
            throw new IllegalArgumentException("Data de devolução não pode ser nula.");
        }
        this.dataDevolucao = dataDevolucao;
        this.multa = calcularDiasAtraso(dataDevolucao) * VALOR_MULTA_DIA;
        this.ativo = false;
        this.item.registrarDevolucaoExemplar();
    }

    public boolean estaAtrasado() {
        return estaAtrasado(LocalDate.now());
    }

    public boolean estaAtrasado(LocalDate referencia) {
        return ativo && referencia.isAfter(dataPrevistaDevolucao);
    }

    public int getId() {
        return id;
    }

    public Leitor getLeitor() {
        return leitor;
    }

    public Item getItem() {
        return item;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public double getMulta() {
        return multa;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
