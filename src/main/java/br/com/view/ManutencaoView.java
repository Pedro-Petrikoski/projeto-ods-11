package br.com.view;

import br.com.model.Manutencao;
import br.com.service.BicicletaService;
import br.com.service.ManutencaoService;

import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class ManutencaoView {

    private final Scanner scanner;
    private final ManutencaoService manutencaoService;
    private final BicicletaService bicicletaService;

    private final DateTimeFormatter formato =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ManutencaoView(Scanner scanner,
                          ManutencaoService manutencaoService,
                          BicicletaService bicicletaService) {

        this.scanner = scanner;
        this.manutencaoService = manutencaoService;
        this.bicicletaService = bicicletaService;
    }

    public void iniciar() {

        boolean continuar = true;

        while (continuar) {

            System.out.println("\n===== GERENCIAR MANUTENCOES =====");
            System.out.println("1. Iniciar manutencao");
            System.out.println("2. Concluir manutencao");
            System.out.println("3. Listar manutencoes");
            System.out.println("4. Listar manutencoes pendentes");
            System.out.println("5. Buscar manutencao");
            System.out.println("6. Buscar manutencoes por bicicleta");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine();

            try {
                switch (opcao) {
                    case "1" -> iniciarManutencao();
                    case "2" -> concluir();
                    case "3" -> listar();
                    case "4" -> listarPendentes();
                    case "5" -> buscar();
                    case "6" -> buscarPorBicicleta();
                    case "0" -> continuar = false;
                    default -> System.out.println("Opcao invalida!");
                }
            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void iniciarManutencao() {

        System.out.println("\nBicicletas disponiveis:");

        bicicletaService.buscarTodasAsBicicletas()
                .stream()
                .filter(b -> "DISPONIVEL".equals(b.getStatus()))
                .forEach(b -> System.out.println(
                        b.getId() + " - " + b.getCodigo()));

        System.out.print("ID da bicicleta: ");
        long idBicicleta = Long.parseLong(scanner.nextLine());

        System.out.print("Descricao da manutencao: ");
        String descricao = scanner.nextLine();

        manutencaoService.iniciar(idBicicleta, descricao);

        System.out.println("Manutencao iniciada com sucesso!");
    }

    private void concluir() {

        listarPendentes();

        System.out.print("ID da manutencao: ");
        long id = Long.parseLong(scanner.nextLine());

        manutencaoService.concluir(id);

        System.out.println("Manutencao concluida com sucesso!");
    }

    private void listar() {

        for (Manutencao manutencao :
                manutencaoService.buscarTodasAsManutencoes()) {

            exibirManutencao(manutencao);
        }
    }

    private void listarPendentes() {

        System.out.println("\nManutencoes pendentes:");

        for (Manutencao manutencao :
                manutencaoService.buscarPendentes()) {

            exibirManutencao(manutencao);
        }
    }

    private void buscar() {

        System.out.print("ID da manutencao: ");
        long id = Long.parseLong(scanner.nextLine());

        Manutencao manutencao =
                manutencaoService.buscarManutencaoPorId(id);

        if (manutencao == null) {
            System.out.println("Manutencao nao encontrada!");
            return;
        }

        exibirManutencao(manutencao);
    }

    private void buscarPorBicicleta() {

        System.out.print("ID da bicicleta: ");
        long idBicicleta = Long.parseLong(scanner.nextLine());

        if (bicicletaService.buscarBicicletaPorId(idBicicleta) == null) {
            System.out.println("Bicicleta nao encontrada!");
            return;
        }

        for (Manutencao manutencao :
                manutencaoService.buscarPorBicicleta(idBicicleta)) {

            exibirManutencao(manutencao);
        }
    }

    private void exibirManutencao(Manutencao manutencao) {

        System.out.println("-------------------------");
        System.out.println("ID: " + manutencao.getId());

        System.out.println("Bicicleta: " +
                manutencao.getBicicleta().getCodigo());

        System.out.println("Descricao: " +
                manutencao.getDescricao());

        System.out.println("Data: " +
                manutencao.getDataManutencao().format(formato));

        System.out.println("Status: " +
                manutencao.getStatus());
    }
}