package br.com.service;

import br.com.dao.UsuarioDao;
import br.com.model.Usuario;
import jakarta.persistence.EntityManager;
import java.util.List;

import br.com.dao.EmprestimoDao;

public class UsuarioService {
    private UsuarioDao usuarioDao;
    private final EmprestimoDao emprestimoDao;

    public UsuarioService(EntityManager em) {
        this.usuarioDao = new UsuarioDao(em);
        this.emprestimoDao = new EmprestimoDao(em);
    }

    public void inserir(Usuario usuario) {
        validar(usuario);
        usuarioDao.cadastrar(usuario);
    }

    public void alterar(long id, String nome, String cpf, String email) {
        Usuario usuario = usuarioDao.buscarPorId(id);

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Usuario nao encontrado.");
        }

        validarDados(nome, cpf, email, id);

        usuario.setNome(nome);
        usuario.setCpf(cpf);
        usuario.setEmail(email);

        usuarioDao.atualizar(usuario);
    }

    public void excluir(Usuario usuario) {
        if (!emprestimoDao.buscarPorUsuario(usuario.getId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "O usuario possui historico de emprestimos.");
        }

        usuarioDao.remover(usuario);
    }

    public Usuario buscarUsuarioPorId(long id) {
        return usuarioDao.buscarPorId(id);
    }

    public List<Usuario> buscarTodosOsUsuarios() {
        return usuarioDao.buscarTodos();
    }

    public List<Usuario> buscarPorCpf(String cpf) {
        return usuarioDao.buscarPorCpf(cpf);
    }

    private void validar(Usuario usuario) {
        validarDados(
                usuario.getNome(),
                usuario.getCpf(),
                usuario.getEmail(),
                usuario.getId());
    }

    private void validarDados(String nome, String cpf,
                              String email, Long id) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome deve ser informado.");
        }

        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException(
                    "O CPF deve ser informado.");
        }

        if (!cpf.matches("\\d{11}")) {
            throw new IllegalArgumentException("O CPF deve conter exatamente 11 digitos numericos.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "O email deve ser informado.");
        }

        for (Usuario existente : usuarioDao.buscarPorCpf(cpf)) {
            if (!existente.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "CPF ja cadastrado.");
            }
        }
    }
}