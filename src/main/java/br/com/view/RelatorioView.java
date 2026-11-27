package br.com.view;

import br.com.model.Estacao;
import br.com.model.Relatorio;
import br.com.service.RelatorioService;
import br.com.model.PersistenciaStrategy;
import br.com.model.PersistenciaTexto;
import br.com.model.PersistenciaBinario;
import br.com.model.PersistenciaJson;

import java.util.Map;
import java.util.Scanner;

public class RelatorioView {

    private final Scanner scanner;
    private final RelatorioService relatorioService;

    public RelatorioView(Scanner scanner,
                         RelatorioService relatorioService) {

        this.scanner = scanner;
        this.relatorioService = relatorioService;
    }

    public void iniciar() {
        boolean continuar = true;

        while (continuar) {

            System.out.println("\n===== RELATORIOS =====");
            System.out.println("1. Bicicletas por status");
            System.out.println("2. Ocupacao das estacoes");
            System.out.println("3. Quantidade de emprestimos");
            System.out.println("4. Tempo medio de utilizacao");
            System.out.println("5. Ranking de bicicletas");
            System.out.println("6. Ranking de estacoes");
            System.out.println("7. Manutencoes por status");
            System.out.println("8. Relatorio geral");
            System.out.println("9. Salvar relatorio");
            System.out.println("10. Carregar relatorio");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine();

            try {
                switch (opcao) {
                    case "1" -> bicicletasPorStatus();
                    case "2" -> ocupacaoEstacoes();
                    case "3" -> quantidadeEmprestimos();
                    case "4" -> tempoMedioUtilizacao();
                    case "5" -> rankingBicicletas();
                    case "6" -> rankingEstacoes();
                    case "7" -> manutencoesPorStatus();
                    case "8" -> relatorioGeral();
                    case "9" -> salvarRelatorio();
                    case "10" -> carregarRelatorio();
                    case "0" -> continuar = false;
                    default -> System.out.println("Opcao invalida!");
                }
            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void bicicletasPorStatus() {
        System.out.println("\n===== BICICLETAS POR STATUS =====");

        Map<String, Long> resultado =
                relatorioService.bicicletasPorStatus();

        System.out.println("Disponiveis: " +
                resultado.getOrDefault("DISPONIVEL", 0L));

        System.out.println("Emprestadas: " +
                resultado.getOrDefault("EMPRESTADA", 0L));

        System.out.println("Em manutencao: " +
                resultado.getOrDefault("MANUTENCAO", 0L));

        long total = resultado.values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();

        System.out.println("Total: " + total);
    }

    private void ocupacaoEstacoes() {
        System.out.println("\n===== OCUPACAO DAS ESTACOES =====");

        Map<Estacao, Long> resultado =
                relatorioService.ocupacaoPorEstacao();

        resultado.forEach((estacao, ocupacao) -> {

            long vagas = estacao.getCapacidade() - ocupacao;

            double percentual = ocupacao * 100.0 /
                    estacao.getCapacidade();

            System.out.println("-------------------------");
            System.out.println("Estacao: " + estacao.getNome());
            System.out.println("Capacidade: " +
                    estacao.getCapacidade());
            System.out.println("Ocupacao: " + ocupacao);
            System.out.println("Vagas disponiveis: " + vagas);
            System.out.printf("Percentual ocupado: %.2f%%%n",
                    percentual);
        });

        if (resultado.isEmpty()) {
            System.out.println("Nenhuma estacao cadastrada.");
        }
    }

    private void quantidadeEmprestimos() {
        System.out.println("\n===== QUANTIDADE DE EMPRESTIMOS =====");

        long ativos =
                relatorioService.quantidadeEmprestimosAtivos();

        long finalizados =
                relatorioService.quantidadeEmprestimosFinalizados();

        System.out.println("Ativos: " + ativos);
        System.out.println("Finalizados: " + finalizados);
        System.out.println("Total: " + (ativos + finalizados));
    }

    private void tempoMedioUtilizacao() {
        System.out.println("\n===== TEMPO MEDIO DE UTILIZACAO =====");

        if (relatorioService.quantidadeEmprestimosFinalizados() == 0) {
            System.out.println("Nenhum emprestimo finalizado.");
            return;
        }

        double media = relatorioService.tempoMedioUtilizacao();

        System.out.printf("Tempo medio: %.2f minutos%n", media);
    }

    private void rankingBicicletas() {
        System.out.println("\n===== BICICLETAS MAIS UTILIZADAS =====");

        exibirRanking(relatorioService.rankingBicicletas());
    }

    private void rankingEstacoes() {
        System.out.println("\n===== ESTACOES COM MAIS RETIRADAS =====");

        exibirRanking(relatorioService.rankingEstacoes());
    }

    private void manutencoesPorStatus() {
        System.out.println("\n===== MANUTENCOES POR STATUS =====");

        Map<String, Long> resultado =
                relatorioService.manutencoesPorStatus();

        System.out.println("Pendentes: " +
                resultado.getOrDefault("PENDENTE", 0L));

        System.out.println("Concluidas: " +
                resultado.getOrDefault("CONCLUIDA", 0L));

        long total = resultado.values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();

        System.out.println("Total: " + total);
    }

    private void exibirRanking(Map<String, Long> ranking) {
        if (ranking.isEmpty()) {
            System.out.println("Nenhum emprestimo registrado.");
            return;
        }

        int posicao = 1;

        for (Map.Entry<String, Long> item : ranking.entrySet()) {

            System.out.println(posicao + " - " +
                    item.getKey() + ": " +
                    item.getValue() + " retiradas");

            posicao++;
        }
    }

    private void relatorioGeral() {
        Relatorio relatorio =
                relatorioService.gerarRelatorio();

        System.out.println(relatorio);
    }

    private void salvarRelatorio() {
        selecionarPersistencia(true);
    }

    private void carregarRelatorio() {
        selecionarPersistencia(false);
    }

    private void selecionarPersistencia(boolean salvar) {

        System.out.println("\n===== FORMATO DE PERSISTENCIA =====");
        System.out.println("1. Texto");
        System.out.println("2. Binario");
        System.out.println("3. JSON");
        System.out.println("0. Voltar");
        System.out.print("Escolha uma opcao: ");

        String opcao = scanner.nextLine();

        PersistenciaStrategy estrategia;
        String extensao;

        switch (opcao) {

            case "1" -> {
                estrategia = new PersistenciaTexto();
                extensao = ".txt";
            }

            case "2" -> {
                estrategia = new PersistenciaBinario();
                extensao = ".dat";
            }

            case "3" -> {
                estrategia = new PersistenciaJson();
                extensao = ".json";
            }

            case "0" -> {
                return;
            }

            default -> {
                System.out.println("Opcao invalida!");
                return;
            }
        }

        System.out.print("Nome do arquivo: ");
        String nomeArquivo = scanner.nextLine() + extensao;

        relatorioService.setEstrategiaPersistencia(estrategia);

        if (salvar) {

            relatorioService.salvar(nomeArquivo);

            System.out.println("Relatorio salvo com sucesso!");
            System.out.println("Arquivo: relatorios/" + nomeArquivo);

        } else {

            Relatorio relatorio =
                    relatorioService.carregar(nomeArquivo);

            System.out.println("Relatorio carregado com sucesso!");
            System.out.println(relatorio);
        }
    }
}