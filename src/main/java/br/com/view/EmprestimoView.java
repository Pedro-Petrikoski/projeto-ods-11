package br.com.view;

import br.com.model.Bicicleta;
import br.com.model.Emprestimo;
import br.com.model.Estacao;
import br.com.model.Usuario;
import br.com.service.BicicletaService;
import br.com.service.EmprestimoService;
import br.com.service.EstacaoService;
import br.com.service.UsuarioService;

import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class EmprestimoView {

    private final Scanner scanner;
    private final EmprestimoService emprestimoService;
    private final UsuarioService usuarioService;
    private final BicicletaService bicicletaService;
    private final EstacaoService estacaoService;

    private final DateTimeFormatter formato =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public EmprestimoView(Scanner scanner,
                          EmprestimoService emprestimoService,
                          UsuarioService usuarioService,
                          BicicletaService bicicletaService,
                          EstacaoService estacaoService) {

        this.scanner = scanner;
        this.emprestimoService = emprestimoService;
        this.usuarioService = usuarioService;
        this.bicicletaService = bicicletaService;
        this.estacaoService = estacaoService;
    }

    public void iniciar() {

        boolean continuar = true;

        while (continuar) {

            System.out.println("\n===== GERENCIAR EMPRESTIMOS =====");
            System.out.println("1. Retirar bicicleta");
            System.out.println("2. Devolver bicicleta");
            System.out.println("3. Listar emprestimos");
            System.out.println("4. Listar emprestimos ativos");
            System.out.println("5. Buscar emprestimo");
            System.out.println("6. Buscar emprestimos por usuario");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine();

            try {
                switch (opcao) {
                    case "1" -> retirar();
                    case "2" -> devolver();
                    case "3" -> listar();
                    case "4" -> listarAtivos();
                    case "5" -> buscar();
                    case "6" -> buscarPorUsuario();
                    case "0" -> continuar = false;
                    default -> System.out.println("Opcao invalida!");
                }
            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void retirar() {

        System.out.println("\nUsuarios cadastrados:");

        for (Usuario usuario :
                usuarioService.buscarTodosOsUsuarios()) {

            System.out.println(usuario.getId() +
                    " - " + usuario.getNome());
        }

        System.out.print("ID do usuario: ");
        long idUsuario = Long.parseLong(scanner.nextLine());

        System.out.println("\nBicicletas disponiveis:");

        bicicletaService.buscarTodasAsBicicletas()
                .stream()
                .filter(b -> "DISPONIVEL".equals(b.getStatus()))
                .forEach(b -> System.out.println(
                        b.getId() + " - " + b.getCodigo() +
                                " - " + b.getEstacao().getNome()));

        System.out.print("ID da bicicleta: ");
        long idBicicleta = Long.parseLong(scanner.nextLine());

        emprestimoService.retirar(idUsuario, idBicicleta);

        System.out.println("Emprestimo realizado com sucesso!");
    }

    private void devolver() {

        listarAtivos();

        System.out.print("ID do emprestimo: ");
        long idEmprestimo = Long.parseLong(scanner.nextLine());

        System.out.println("\nEstacoes cadastradas:");

        for (Estacao estacao :
                estacaoService.buscarTodasAsEstacoes()) {

            int ocupacao = bicicletaService
                    .buscarPorEstacao(estacao.getId()).size();

            System.out.println(estacao.getId() +
                    " - " + estacao.getNome() +
                    " | Ocupacao: " + ocupacao +
                    "/" + estacao.getCapacidade());
        }

        System.out.print("ID da estacao de devolucao: ");
        long idEstacao = Long.parseLong(scanner.nextLine());

        emprestimoService.devolver(idEmprestimo, idEstacao);

        System.out.println("Devolucao realizada com sucesso!");
    }

    private void listar() {

        for (Emprestimo emprestimo :
                emprestimoService.buscarTodosOsEmprestimos()) {

            exibirEmprestimo(emprestimo);
        }
    }

    private void listarAtivos() {

        System.out.println("\nEmprestimos ativos:");

        for (Emprestimo emprestimo :
                emprestimoService.buscarAtivos()) {

            exibirEmprestimo(emprestimo);
        }
    }

    private void buscar() {

        System.out.print("ID do emprestimo: ");
        long id = Long.parseLong(scanner.nextLine());

        Emprestimo emprestimo =
                emprestimoService.buscarEmprestimoPorId(id);

        if (emprestimo == null) {
            System.out.println("Emprestimo nao encontrado!");
            return;
        }

        exibirEmprestimo(emprestimo);
    }

    private void buscarPorUsuario() {

        System.out.print("ID do usuario: ");
        long idUsuario = Long.parseLong(scanner.nextLine());

        if (usuarioService.buscarUsuarioPorId(idUsuario) == null) {
            System.out.println("Usuario nao encontrado!");
            return;
        }

        for (Emprestimo emprestimo :
                emprestimoService.buscarPorUsuario(idUsuario)) {

            exibirEmprestimo(emprestimo);
        }
    }

    private void exibirEmprestimo(Emprestimo emprestimo) {

        System.out.println("-------------------------");
        System.out.println("ID: " + emprestimo.getId());

        System.out.println("Usuario: " +
                emprestimo.getUsuario().getNome());

        System.out.println("Bicicleta: " +
                emprestimo.getBicicleta().getCodigo());

        System.out.println("Estacao de retirada: " +
                emprestimo.getEstacaoRetirada().getNome());

        System.out.println("Data de retirada: " +
                emprestimo.getDataRetirada().format(formato));

        if (emprestimo.getDataDevolucao() != null) {

            System.out.println("Estacao de devolucao: " +
                    emprestimo.getEstacaoDevolucao().getNome());

            System.out.println("Data de devolucao: " +
                    emprestimo.getDataDevolucao().format(formato));

            System.out.println("Status: FINALIZADO");

        } else {
            System.out.println("Status: ATIVO");
        }
    }
}