package br.com.view;

import java.util.Scanner;
import br.com.service.EstacaoService;
import jakarta.persistence.EntityManager;

public class MenuPrincipal {

    private final Scanner scanner;
    private final EstacaoView estacaoView;

    public MenuPrincipal(Scanner scanner, EntityManager em) {
        this.scanner = scanner;
        this.estacaoView = new EstacaoView(scanner, new EstacaoService(em));
    }

    public void iniciar() {

        boolean continuar = true;

        while (continuar) {

            System.out.println("\n===== BICICLETAS COMPARTILHADAS =====");
            System.out.println("1. Gerenciar estacoes");
            System.out.println("2. Gerenciar usuarios");
            System.out.println("3. Gerenciar bicicletas");
            System.out.println("4. Gerenciar emprestimos");
            System.out.println("5. Gerenciar manutencoes");
            System.out.println("6. Relatorios");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1" -> estacaoView.iniciar();
                case "2" -> System.out.println("Usuarios");
                case "3" -> System.out.println("Bicicletas");
                case "4" -> System.out.println("Emprestimos");
                case "5" -> System.out.println("Manutencoes");
                case "6" -> System.out.println("Relatorios");
                case "0" -> continuar = false;
                default -> System.out.println("Opcao invalida!");
            }
        }

        System.out.println("Programa encerrado.");
    }
}