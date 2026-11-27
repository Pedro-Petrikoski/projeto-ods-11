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

    public void alterar(Usuario usuario) {
        validar(usuario);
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
        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome deve ser informado.");
        }

        if (usuario.getCpf() == null || usuario.getCpf().isBlank()) {
            throw new IllegalArgumentException("O CPF deve ser informado.");
        }

        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException("O email deve ser informado.");
        }

        for (Usuario existente : usuarioDao.buscarPorCpf(usuario.getCpf())) {
            if (!existente.getId().equals(usuario.getId())) {
                throw new IllegalArgumentException("CPF ja cadastrado.");
            }
        }
    }
}