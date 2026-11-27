package br.com.view;

import br.com.model.Bicicleta;
import br.com.model.Estacao;
import br.com.service.BicicletaService;
import br.com.service.EstacaoService;

import java.util.Scanner;

public class BicicletaView {

    private final Scanner scanner;
    private final BicicletaService bicicletaService;
    private final EstacaoService estacaoService;

    public BicicletaView(Scanner scanner,
                         BicicletaService bicicletaService,
                         EstacaoService estacaoService) {

        this.scanner = scanner;
        this.bicicletaService = bicicletaService;
        this.estacaoService = estacaoService;
    }

    public void iniciar() {

        boolean continuar = true;

        while (continuar) {

            System.out.println("\n===== GERENCIAR BICICLETAS =====");
            System.out.println("1. Cadastrar bicicleta");
            System.out.println("2. Listar bicicletas");
            System.out.println("3. Buscar bicicleta");
            System.out.println("4. Alterar bicicleta");
            System.out.println("5. Excluir bicicleta");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine();

            try {
                switch (opcao) {
                    case "1" -> cadastrar();
                    case "2" -> listar();
                    case "3" -> buscar();
                    case "4" -> alterar();
                    case "5" -> excluir();
                    case "0" -> continuar = false;
                    default -> System.out.println("Opcao invalida!");
                }
            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void cadastrar() {

        System.out.print("Codigo: ");
        String codigo = scanner.nextLine();

        System.out.print("Modelo: ");
        String modelo = scanner.nextLine();

        listarEstacoes();

        System.out.print("ID da estacao: ");
        long idEstacao = Long.parseLong(scanner.nextLine());

        Estacao estacao = estacaoService.buscarEstacaoPorId(idEstacao);

        Bicicleta bicicleta = new Bicicleta(
                codigo, modelo, "DISPONIVEL");

        bicicleta.setEstacao(estacao);

        bicicletaService.inserir(bicicleta);

        System.out.println("Bicicleta cadastrada com sucesso!");
    }

    private void listar() {

        for (Bicicleta bicicleta :
                bicicletaService.buscarTodasAsBicicletas()) {

            exibirBicicleta(bicicleta);
        }
    }

    private void buscar() {

        System.out.print("ID da bicicleta: ");
        long id = Long.parseLong(scanner.nextLine());

        Bicicleta bicicleta = bicicletaService.buscarBicicletaPorId(id);

        if (bicicleta == null) {
            System.out.println("Bicicleta nao encontrada!");
            return;
        }

        exibirBicicleta(bicicleta);
    }

    private void alterar() {

        System.out.print("ID da bicicleta: ");
        long id = Long.parseLong(scanner.nextLine());

        Bicicleta bicicleta = bicicletaService.buscarBicicletaPorId(id);

        if (bicicleta == null) {
            System.out.println("Bicicleta nao encontrada!");
            return;
        }

        if (!"DISPONIVEL".equals(bicicleta.getStatus())) {
            System.out.println("A bicicleta nao esta disponivel!");
            return;
        }

        System.out.print("Novo codigo: ");
        String codigo = scanner.nextLine();

        System.out.print("Novo modelo: ");
        String modelo = scanner.nextLine();

        listarEstacoes();

        System.out.print("ID da nova estacao: ");
        long idEstacao = Long.parseLong(scanner.nextLine());

        Estacao estacao = estacaoService.buscarEstacaoPorId(idEstacao);

        String codigoAnterior = bicicleta.getCodigo();
        String modeloAnterior = bicicleta.getModelo();
        Estacao estacaoAnterior = bicicleta.getEstacao();

        bicicleta.setCodigo(codigo);
        bicicleta.setModelo(modelo);
        bicicleta.setEstacao(estacao);

        try {
            bicicletaService.alterar(bicicleta);
        } catch (RuntimeException e) {
            bicicleta.setCodigo(codigoAnterior);
            bicicleta.setModelo(modeloAnterior);
            bicicleta.setEstacao(estacaoAnterior);
            throw e;
        }

        System.out.println("Bicicleta alterada com sucesso!");
    }

    private void excluir() {

        System.out.print("ID da bicicleta: ");
        long id = Long.parseLong(scanner.nextLine());

        Bicicleta bicicleta = bicicletaService.buscarBicicletaPorId(id);

        if (bicicleta == null) {
            System.out.println("Bicicleta nao encontrada!");
            return;
        }

        System.out.print("Confirma a exclusao? (S/N): ");
        String confirmacao = scanner.nextLine();

        if (confirmacao.equalsIgnoreCase("S")) {
            bicicletaService.excluir(bicicleta);
            System.out.println("Bicicleta excluida com sucesso!");
        } else {
            System.out.println("Exclusao cancelada!");
        }
    }

    private void exibirBicicleta(Bicicleta bicicleta) {

        System.out.println("-------------------------");
        System.out.println("ID: " + bicicleta.getId());
        System.out.println("Codigo: " + bicicleta.getCodigo());
        System.out.println("Modelo: " + bicicleta.getModelo());
        System.out.println("Status: " + bicicleta.getStatus());

        if (bicicleta.getEstacao() != null) {
            System.out.println("Estacao: " +
                    bicicleta.getEstacao().getNome());
        } else {
            System.out.println("Estacao: Nenhuma");
        }
    }

    private void listarEstacoes() {

        System.out.println("\nEstacoes cadastradas:");

        for (Estacao estacao :
                estacaoService.buscarTodasAsEstacoes()) {

            System.out.println(estacao.getId() +
                    " - " + estacao.getNome());
        }
    }
}