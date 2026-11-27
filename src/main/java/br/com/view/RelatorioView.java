package br.com.view;

import br.com.model.Estacao;
import br.com.model.Relatorio;
import br.com.service.RelatorioService;

import java.util.Map;
import java.util.Scanner;
import br.com.util.FormatadorTempo;

public class RelatorioView {

    private final Scanner scanner;
    private final RelatorioService relatorioService;

    public RelatorioView(Scanner scanner,
                         RelatorioService relatorioService) {

        this.scanner = scanner;
        this.relatorioService = relatorioService;
    }

    public void exibirMenu() {
        System.out.println("\n===== RELATORIOS =====");
        System.out.println("1. Bicicletas por status");
        System.out.println("2. Ocupacao das estacoes");
        System.out.println("3. Quantidade de emprestimos");
        System.out.println("4. Tempo medio de utilizacao");
        System.out.println("5. Ranking de bicicletas");
        System.out.println("6. Ranking de estacoes");
        System.out.println("7. Manutencoes por status");
        System.out.println("8. Relatorio geral");
        System.out.println("9. Salvar em arquivo texto");
        System.out.println("10. Carregar de arquivo texto");
        System.out.println("11. Salvar em arquivo binario");
        System.out.println("12. Carregar de arquivo binario");
        System.out.println("13. Salvar em arquivo JSON");
        System.out.println("14. Carregar de arquivo JSON");
        System.out.println("0. Voltar");
    }

    public int lerOpcao() {
        System.out.print("Escolha uma opcao: ");

        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public String lerNomeArquivo() {
        System.out.print("Nome do arquivo (sem extensao): ");
        return scanner.nextLine();
    }

    public void exibirMensagem(String mensagem) {
        System.out.println(mensagem);
    }

    public void exibirRelatorio(Relatorio relatorio) {
        System.out.println(relatorio);
    }

    public void bicicletasPorStatus() {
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

    public void ocupacaoEstacoes() {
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

    public void quantidadeEmprestimos() {
        System.out.println("\n===== QUANTIDADE DE EMPRESTIMOS =====");

        long ativos =
                relatorioService.quantidadeEmprestimosAtivos();

        long finalizados =
                relatorioService.quantidadeEmprestimosFinalizados();

        System.out.println("Ativos: " + ativos);
        System.out.println("Finalizados: " + finalizados);
        System.out.println("Total: " + (ativos + finalizados));
    }

    public void tempoMedioUtilizacao() {
        System.out.println("\n===== TEMPO MEDIO DE UTILIZACAO =====");

        if (relatorioService.quantidadeEmprestimosFinalizados() == 0) {
            System.out.println("Nenhum emprestimo finalizado.");
            return;
        }

        double media = relatorioService.tempoMedioUtilizacao();

        System.out.println("Tempo medio: " +
                FormatadorTempo.formatar(media));
    }

    public void rankingBicicletas() {
        System.out.println("\n===== BICICLETAS MAIS UTILIZADAS =====");

        exibirRanking(relatorioService.rankingBicicletas());
    }

    public void rankingEstacoes() {
        System.out.println("\n===== ESTACOES COM MAIS RETIRADAS =====");

        exibirRanking(relatorioService.rankingEstacoes());
    }

    public void manutencoesPorStatus() {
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

    public void exibirRanking(Map<String, Long> ranking) {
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

    public void relatorioGeral() {
        Relatorio relatorio =
                relatorioService.gerarRelatorio();

        System.out.println(relatorio);
    }
}