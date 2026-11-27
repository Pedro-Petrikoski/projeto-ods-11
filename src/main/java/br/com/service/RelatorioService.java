package br.com.service;

import br.com.dao.BicicletaDao;
import br.com.dao.EmprestimoDao;
import br.com.dao.EstacaoDao;
import br.com.dao.ManutencaoDao;
import br.com.model.Bicicleta;
import br.com.model.Emprestimo;
import br.com.model.Estacao;
import br.com.model.Manutencao;
import jakarta.persistence.EntityManager;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import br.com.model.Relatorio;
import br.com.model.PersistenciaStrategy;
import br.com.model.PersistenciaTexto;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class RelatorioService {

    private final BicicletaDao bicicletaDao;
    private final EstacaoDao estacaoDao;
    private final EmprestimoDao emprestimoDao;
    private final ManutencaoDao manutencaoDao;

    private PersistenciaStrategy estrategiaPersistencia;

    public RelatorioService(EntityManager em) {

        this.bicicletaDao = new BicicletaDao(em);
        this.estacaoDao = new EstacaoDao(em);
        this.emprestimoDao = new EmprestimoDao(em);
        this.manutencaoDao = new ManutencaoDao(em);

        this.estrategiaPersistencia = new PersistenciaTexto();
    }

    public void setEstrategiaPersistencia(
            PersistenciaStrategy estrategia) {

        if (estrategia == null) {
            throw new IllegalArgumentException(
                    "Estrategia de persistencia invalida.");
        }

        this.estrategiaPersistencia = estrategia;
    }

    public Map<String, Long> bicicletasPorStatus() {

        return bicicletaDao.buscarTodos()
                .stream()
                .collect(Collectors.groupingBy(
                        Bicicleta::getStatus,
                        Collectors.counting()));
    }

    public Map<Estacao, Long> ocupacaoPorEstacao() {

        List<Bicicleta> bicicletas = bicicletaDao.buscarTodos();

        return estacaoDao.buscarTodos()
                .stream()
                .collect(Collectors.toMap(
                        estacao -> estacao,
                        estacao -> bicicletas.stream()
                                .filter(b -> b.getEstacao() != null)
                                .filter(b -> b.getEstacao().getId()
                                        .equals(estacao.getId()))
                                .count()));
    }

    public long quantidadeEmprestimosAtivos() {

        return emprestimoDao.buscarTodos()
                .stream()
                .filter(e -> e.getDataDevolucao() == null)
                .count();
    }

    public long quantidadeEmprestimosFinalizados() {

        return emprestimoDao.buscarTodos()
                .stream()
                .filter(e -> e.getDataDevolucao() != null)
                .count();
    }

    public double tempoMedioUtilizacao() {

        return emprestimoDao.buscarTodos()
                .stream()
                .filter(e -> e.getDataDevolucao() != null)
                .mapToLong(e -> Duration.between(
                        e.getDataRetirada(),
                        e.getDataDevolucao()).toSeconds())
                .average()
                .orElse(0) / 60.0;
    }

    public Map<String, Long> rankingBicicletas() {

        Map<String, Long> ranking = emprestimoDao.buscarTodos()
                .stream()
                .collect(Collectors.groupingBy(
                        e -> e.getBicicleta().getCodigo(),
                        Collectors.counting()));

        return ordenarRanking(ranking);
    }

    public Map<String, Long> rankingEstacoes() {

        Map<String, Long> ranking = emprestimoDao.buscarTodos()
                .stream()
                .collect(Collectors.groupingBy(
                        e -> e.getEstacaoRetirada().getId() +
                                " - " +
                                e.getEstacaoRetirada().getNome(),
                        Collectors.counting()));

        return ordenarRanking(ranking);
    }

    public Map<String, Long> manutencoesPorStatus() {

        return manutencaoDao.buscarTodos()
                .stream()
                .collect(Collectors.groupingBy(
                        Manutencao::getStatus,
                        Collectors.counting()));
    }

    private Map<String, Long> ordenarRanking(
            Map<String, Long> ranking) {

        return ranking.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new));
    }

    public Relatorio gerarRelatorio() {

        Map<String, String> ocupacao = new LinkedHashMap<>();

        ocupacaoPorEstacao().forEach((estacao, quantidade) -> {

            long vagas = estacao.getCapacidade() - quantidade;

            ocupacao.put(
                    estacao.getId() + " - " + estacao.getNome(),
                    quantidade + "/" + estacao.getCapacidade() +
                            " ocupadas | " + vagas + " vagas livres");
        });

        return new Relatorio(
                bicicletasPorStatus(),
                ocupacao,
                quantidadeEmprestimosAtivos(),
                quantidadeEmprestimosFinalizados(),
                tempoMedioUtilizacao(),
                rankingBicicletas(),
                rankingEstacoes(),
                manutencoesPorStatus());
    }

    public void salvar(String nomeArquivo) {

        String caminho = prepararCaminho(nomeArquivo);

        estrategiaPersistencia.salvar(
                gerarRelatorio(), caminho);
    }

    public Relatorio carregar(String nomeArquivo) {

        String caminho = prepararCaminho(nomeArquivo);

        if (!Files.isRegularFile(Path.of(caminho))) {
            throw new IllegalArgumentException(
                    "Arquivo nao encontrado.");
        }

        return estrategiaPersistencia.carregar(caminho);
    }

    private String prepararCaminho(String nomeArquivo) {

        if (nomeArquivo == null ||
                !nomeArquivo.matches(
                        "[a-zA-Z0-9_-]+\\.(txt|dat|json)")) {

            throw new IllegalArgumentException(
                    "Nome de arquivo invalido.");
        }

        try {
            Files.createDirectories(Path.of("relatorios"));

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Erro ao criar pasta de relatorios.", e);
        }

        return Path.of("relatorios", nomeArquivo).toString();
    }
}