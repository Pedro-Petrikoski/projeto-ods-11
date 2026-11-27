package br.com.view;

import br.com.service.BicicletaService;
import br.com.service.EmprestimoService;
import br.com.service.EstacaoService;
import br.com.service.ManutencaoService;
import br.com.service.UsuarioService;
import br.com.service.RelatorioService;
import br.com.controller.RelatorioController;
import jakarta.persistence.EntityManager;

import java.util.Scanner;

public class MenuPrincipal {

    private final Scanner scanner;
    private final EstacaoView estacaoView;
    private final UsuarioView usuarioView;
    private final BicicletaView bicicletaView;
    private final EmprestimoView emprestimoView;
    private final ManutencaoView manutencaoView;
    private final RelatorioController relatorioController;

    public MenuPrincipal(Scanner scanner, EntityManager em) {

        this.scanner = scanner;

        EstacaoService estacaoService = new EstacaoService(em);
        UsuarioService usuarioService = new UsuarioService(em);
        BicicletaService bicicletaService = new BicicletaService(em);
        EmprestimoService emprestimoService = new EmprestimoService(em);
        ManutencaoService manutencaoService = new ManutencaoService(em);
        RelatorioService relatorioService = new RelatorioService(em);

        this.estacaoView = new EstacaoView(
                scanner, estacaoService);
        this.usuarioView = new UsuarioView(
                scanner, usuarioService);
        this.bicicletaView = new BicicletaView(
                scanner, bicicletaService, estacaoService);
        this.emprestimoView = new EmprestimoView(
                scanner, emprestimoService, usuarioService,
                bicicletaService, estacaoService);
        this.manutencaoView = new ManutencaoView(
                scanner, manutencaoService, bicicletaService);
        RelatorioView relatorioView =
                new RelatorioView(scanner, relatorioService);
        this.relatorioController =
                new RelatorioController(relatorioService, relatorioView);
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
                case "2" -> usuarioView.iniciar();
                case "3" -> bicicletaView.iniciar();
                case "4" -> emprestimoView.iniciar();
                case "5" -> manutencaoView.iniciar();
                case "6" -> relatorioController.iniciar();
                case "0" -> continuar = false;
                default -> System.out.println("Opcao invalida!");
            }
        }

        System.out.println("Programa encerrado.");
    }
}