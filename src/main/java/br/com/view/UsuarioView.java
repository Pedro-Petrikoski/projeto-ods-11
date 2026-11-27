package br.com.view;

import br.com.model.Usuario;
import br.com.service.UsuarioService;

import java.util.Scanner;

public class UsuarioView {

    private final Scanner scanner;
    private final UsuarioService usuarioService;

    public UsuarioView(Scanner scanner, UsuarioService usuarioService) {
        this.scanner = scanner;
        this.usuarioService = usuarioService;
    }

    public void iniciar() {

        boolean continuar = true;

        while (continuar) {

            System.out.println("\n===== GERENCIAR USUARIOS =====");
            System.out.println("1. Cadastrar usuario");
            System.out.println("2. Listar usuarios");
            System.out.println("3. Buscar usuario");
            System.out.println("4. Alterar usuario");
            System.out.println("5. Excluir usuario");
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

        System.out.print("CPF: ");
        String cpf = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        Usuario usuario = new Usuario(nome, cpf, email);

        usuarioService.inserir(usuario);

        System.out.println("Usuario cadastrado com sucesso!");
    }

    private void listar() {

        for (Usuario usuario : usuarioService.buscarTodosOsUsuarios()) {

            System.out.println("-------------------------");
            System.out.println("ID: " + usuario.getId());
            System.out.println("Nome: " + usuario.getNome());
            System.out.println("CPF: " + usuario.getCpf());
            System.out.println("Email: " + usuario.getEmail());
        }
    }

    private void buscar() {

        System.out.print("ID do usuario: ");
        long id = Long.parseLong(scanner.nextLine());

        Usuario usuario = usuarioService.buscarUsuarioPorId(id);

        if (usuario == null) {
            System.out.println("Usuario nao encontrado!");
            return;
        }

        System.out.println("ID: " + usuario.getId());
        System.out.println("Nome: " + usuario.getNome());
        System.out.println("CPF: " + usuario.getCpf());
        System.out.println("Email: " + usuario.getEmail());
    }

    private void alterar() {

        System.out.print("ID do usuario: ");
        long id = Long.parseLong(scanner.nextLine());

        Usuario usuario = usuarioService.buscarUsuarioPorId(id);

        if (usuario == null) {
            System.out.println("Usuario nao encontrado!");
            return;
        }

        System.out.print("Novo nome: ");
        String nome = scanner.nextLine();

        System.out.print("Novo CPF: ");
        String cpf = scanner.nextLine();

        System.out.print("Novo email: ");
        String email = scanner.nextLine();

        String nomeAnterior = usuario.getNome();
        String cpfAnterior = usuario.getCpf();
        String emailAnterior = usuario.getEmail();

        usuario.setNome(nome);
        usuario.setCpf(cpf);
        usuario.setEmail(email);

        try {
            usuarioService.alterar(usuario);
        } catch (RuntimeException e) {
            usuario.setNome(nomeAnterior);
            usuario.setCpf(cpfAnterior);
            usuario.setEmail(emailAnterior);
            throw e;
        }

        System.out.println("Usuario alterado com sucesso!");
    }

    private void excluir() {

        System.out.print("ID do usuario: ");
        long id = Long.parseLong(scanner.nextLine());

        Usuario usuario = usuarioService.buscarUsuarioPorId(id);

        if (usuario == null) {
            System.out.println("Usuario nao encontrado!");
            return;
        }

        System.out.print("Confirma a exclusao? (S/N): ");
        String confirmacao = scanner.nextLine();

        if (confirmacao.equalsIgnoreCase("S")) {
            usuarioService.excluir(usuario);
            System.out.println("Usuario excluido com sucesso!");
        } else {
            System.out.println("Exclusao cancelada!");
        }
    }
}