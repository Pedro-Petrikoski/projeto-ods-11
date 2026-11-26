package br.com.view;

import br.com.model.Estacao;
import br.com.service.EstacaoService;

import java.util.Scanner;

public class EstacaoView {

    private final Scanner scanner;
    private final EstacaoService estacaoService;

    public EstacaoView(Scanner scanner, EstacaoService estacaoService) {
        this.scanner = scanner;
        this.estacaoService = estacaoService;
    }

    public void iniciar() {

        boolean continuar = true;

        while (continuar) {

            System.out.println("\n===== GERENCIAR ESTACOES =====");
            System.out.println("1. Cadastrar estacao");
            System.out.println("2. Listar estacoes");
            System.out.println("3. Buscar estacao");
            System.out.println("4. Alterar estacao");
            System.out.println("5. Excluir estacao");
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

        System.out.print("Nome: ");
        String nome = scanner.nextLine();

        System.out.print("Endereco: ");
        String endereco = scanner.nextLine();

        System.out.print("Capacidade: ");
        int capacidade = Integer.parseInt(scanner.nextLine());

        Estacao estacao = new Estacao(nome, endereco, capacidade);

        estacaoService.inserir(estacao);

        System.out.println("Estacao cadastrada com sucesso!");
    }

    private void listar() {

        for (Estacao estacao : estacaoService.buscarTodasAsEstacoes()) {

            System.out.println("-------------------------");
            System.out.println("ID: " + estacao.getId());
            System.out.println("Nome: " + estacao.getNome());
            System.out.println("Endereco: " + estacao.getEndereco());
            System.out.println("Capacidade: " + estacao.getCapacidade());
        }
    }

    private void buscar() {

        System.out.print("ID da estacao: ");
        long id = Long.parseLong(scanner.nextLine());

        Estacao estacao = estacaoService.buscarEstacaoPorId(id);

        if (estacao == null) {
            System.out.println("Estacao nao encontrada!");
            return;
        }

        System.out.println("ID: " + estacao.getId());
        System.out.println("Nome: " + estacao.getNome());
        System.out.println("Endereco: " + estacao.getEndereco());
        System.out.println("Capacidade: " + estacao.getCapacidade());
    }

    private void alterar() {

        System.out.print("ID da estacao: ");
        long id = Long.parseLong(scanner.nextLine());

        Estacao estacao = estacaoService.buscarEstacaoPorId(id);

        if (estacao == null) {
            System.out.println("Estacao nao encontrada!");
            return;
        }

        System.out.print("Novo nome: ");
        String nome = scanner.nextLine();

        System.out.print("Novo endereco: ");
        String endereco = scanner.nextLine();

        System.out.print("Nova capacidade: ");
        int capacidade = Integer.parseInt(scanner.nextLine());

        if (nome.isBlank() || endereco.isBlank() || capacidade <= 0) {
            System.out.println("Dados invalidos!");
            return;
        }

        String nomeAnterior = estacao.getNome();
        String enderecoAnterior = estacao.getEndereco();
        int capacidadeAnterior = estacao.getCapacidade();

        estacao.setNome(nome);
        estacao.setEndereco(endereco);
        estacao.setCapacidade(capacidade);

        try {
            estacaoService.alterar(estacao);
        } catch (RuntimeException e) {
            estacao.setNome(nomeAnterior);
            estacao.setEndereco(enderecoAnterior);
            estacao.setCapacidade(capacidadeAnterior);
            throw e;
        }

        System.out.println("Estacao alterada com sucesso!");
    }

    private void excluir() {

        System.out.print("ID da estacao: ");
        long id = Long.parseLong(scanner.nextLine());

        Estacao estacao = estacaoService.buscarEstacaoPorId(id);

        if (estacao == null) {
            System.out.println("Estacao nao encontrada!");
            return;
        }

        System.out.print("Confirma a exclusao? (S/N): ");
        String confirmacao = scanner.nextLine();

        if (confirmacao.equalsIgnoreCase("S")) {
            estacaoService.excluir(estacao);
            System.out.println("Estacao excluida com sucesso!");
        } else {
            System.out.println("Exclusao cancelada!");
        }
    }
}