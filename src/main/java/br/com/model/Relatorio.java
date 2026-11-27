package br.com.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import br.com.util.FormatadorTempo;

public class Relatorio implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDateTime dataGeracao;
    private Map<String, Long> bicicletasPorStatus;
    private Map<String, String> ocupacaoEstacoes;
    private long emprestimosAtivos;
    private long emprestimosFinalizados;
    private double tempoMedioUtilizacao;
    private Map<String, Long> rankingBicicletas;
    private Map<String, Long> rankingEstacoes;
    private Map<String, Long> manutencoesPorStatus;

    public Relatorio() {
        this.dataGeracao = LocalDateTime.now();
        this.bicicletasPorStatus = new LinkedHashMap<>();
        this.ocupacaoEstacoes = new LinkedHashMap<>();
        this.rankingBicicletas = new LinkedHashMap<>();
        this.rankingEstacoes = new LinkedHashMap<>();
        this.manutencoesPorStatus = new LinkedHashMap<>();
    }

    public Relatorio(Map<String, Long> bicicletasPorStatus,
                     Map<String, String> ocupacaoEstacoes,
                     long emprestimosAtivos,
                     long emprestimosFinalizados,
                     double tempoMedioUtilizacao,
                     Map<String, Long> rankingBicicletas,
                     Map<String, Long> rankingEstacoes,
                     Map<String, Long> manutencoesPorStatus) {

        this.dataGeracao = LocalDateTime.now();
        this.bicicletasPorStatus = new LinkedHashMap<>(bicicletasPorStatus);
        this.ocupacaoEstacoes = new LinkedHashMap<>(ocupacaoEstacoes);
        this.emprestimosAtivos = emprestimosAtivos;
        this.emprestimosFinalizados = emprestimosFinalizados;
        this.tempoMedioUtilizacao = tempoMedioUtilizacao;
        this.rankingBicicletas = new LinkedHashMap<>(rankingBicicletas);
        this.rankingEstacoes = new LinkedHashMap<>(rankingEstacoes);
        this.manutencoesPorStatus = new LinkedHashMap<>(manutencoesPorStatus);
    }

    public LocalDateTime getDataGeracao() {
        return dataGeracao;
    }

    public void setDataGeracao(LocalDateTime dataGeracao) {
        this.dataGeracao = dataGeracao;
    }

    public Map<String, Long> getBicicletasPorStatus() {
        return bicicletasPorStatus;
    }

    public void setBicicletasPorStatus(
            Map<String, Long> bicicletasPorStatus) {
        this.bicicletasPorStatus = bicicletasPorStatus;
    }

    public Map<String, String> getOcupacaoEstacoes() {
        return ocupacaoEstacoes;
    }

    public void setOcupacaoEstacoes(
            Map<String, String> ocupacaoEstacoes) {
        this.ocupacaoEstacoes = ocupacaoEstacoes;
    }

    public long getEmprestimosAtivos() {
        return emprestimosAtivos;
    }

    public void setEmprestimosAtivos(long emprestimosAtivos) {
        this.emprestimosAtivos = emprestimosAtivos;
    }

    public long getEmprestimosFinalizados() {
        return emprestimosFinalizados;
    }

    public void setEmprestimosFinalizados(
            long emprestimosFinalizados) {
        this.emprestimosFinalizados = emprestimosFinalizados;
    }

    public double getTempoMedioUtilizacao() {
        return tempoMedioUtilizacao;
    }

    public void setTempoMedioUtilizacao(
            double tempoMedioUtilizacao) {
        this.tempoMedioUtilizacao = tempoMedioUtilizacao;
    }

    public Map<String, Long> getRankingBicicletas() {
        return rankingBicicletas;
    }

    public void setRankingBicicletas(
            Map<String, Long> rankingBicicletas) {
        this.rankingBicicletas = rankingBicicletas;
    }

    public Map<String, Long> getRankingEstacoes() {
        return rankingEstacoes;
    }

    public void setRankingEstacoes(
            Map<String, Long> rankingEstacoes) {
        this.rankingEstacoes = rankingEstacoes;
    }

    public Map<String, Long> getManutencoesPorStatus() {
        return manutencoesPorStatus;
    }

    public void setManutencoesPorStatus(
            Map<String, Long> manutencoesPorStatus) {
        this.manutencoesPorStatus = manutencoesPorStatus;
    }

    @Override
    public String toString() {

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        StringBuilder sb = new StringBuilder();

        sb.append("===== RELATORIO GERAL - ODS 11 =====\n");

        sb.append("Data de geracao: ")
                .append(dataGeracao.format(formato))
                .append("\n");

        sb.append("\n===== BICICLETAS POR STATUS =====\n");

        sb.append("Disponiveis: ")
                .append(bicicletasPorStatus.getOrDefault(
                        "DISPONIVEL", 0L))
                .append("\n");

        sb.append("Emprestadas: ")
                .append(bicicletasPorStatus.getOrDefault(
                        "EMPRESTADA", 0L))
                .append("\n");

        sb.append("Em manutencao: ")
                .append(bicicletasPorStatus.getOrDefault(
                        "MANUTENCAO", 0L))
                .append("\n");

        sb.append("\n===== OCUPACAO DAS ESTACOES =====\n");

        ocupacaoEstacoes.forEach((estacao, ocupacao) ->
                sb.append(estacao)
                        .append(": ")
                        .append(ocupacao)
                        .append("\n"));

        sb.append("\n===== EMPRESTIMOS =====\n");

        sb.append("Ativos: ")
                .append(emprestimosAtivos)
                .append("\n");

        sb.append("Finalizados: ")
                .append(emprestimosFinalizados)
                .append("\n");

        sb.append("Total: ")
                .append(emprestimosAtivos + emprestimosFinalizados)
                .append("\n");

        if (emprestimosFinalizados > 0) {
            sb.append("Tempo medio: ")
                    .append(FormatadorTempo.formatar(tempoMedioUtilizacao))
                    .append("\n");
        } else {
            sb.append("Nenhum emprestimo finalizado.\n");
        }

        sb.append("\n===== RANKING DE BICICLETAS =====\n");

        rankingBicicletas.forEach((codigo, quantidade) ->
                sb.append(codigo)
                        .append(": ")
                        .append(quantidade)
                        .append(" retiradas\n"));

        sb.append("\n===== RANKING DE ESTACOES =====\n");

        rankingEstacoes.forEach((estacao, quantidade) ->
                sb.append(estacao)
                        .append(": ")
                        .append(quantidade)
                        .append(" retiradas\n"));

        sb.append("\n===== MANUTENCOES =====\n");

        sb.append("Pendentes: ")
                .append(manutencoesPorStatus.getOrDefault(
                        "PENDENTE", 0L))
                .append("\n");

        sb.append("Concluidas: ")
                .append(manutencoesPorStatus.getOrDefault(
                        "CONCLUIDA", 0L))
                .append("\n");

        return sb.toString();
    }
}