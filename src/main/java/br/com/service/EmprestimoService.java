package br.com.service;

import br.com.dao.BicicletaDao;
import br.com.dao.EmprestimoDao;
import br.com.dao.EstacaoDao;
import br.com.dao.UsuarioDao;
import br.com.model.Bicicleta;
import br.com.model.Emprestimo;
import br.com.model.Estacao;
import br.com.model.Usuario;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;

public class EmprestimoService {
    private EntityManager em;
    private EmprestimoDao emprestimoDao;
    private BicicletaDao bicicletaDao;
    private UsuarioDao usuarioDao;
    private EstacaoDao estacaoDao;

    public EmprestimoService(EntityManager em) {
        this.em = em;
        emprestimoDao = new EmprestimoDao(em);
        bicicletaDao = new BicicletaDao(em);
        usuarioDao = new UsuarioDao(em);
        estacaoDao = new EstacaoDao(em);
    }

    public void retirar(long idUsuario, long idBicicleta) {
        try {
            em.getTransaction().begin();

            Usuario usuario = usuarioDao.buscarPorId(idUsuario);
            Bicicleta bicicleta = bicicletaDao.buscarPorId(idBicicleta);

            if (usuario == null) {
                throw new IllegalArgumentException("Usuario nao encontrado.");
            }

            if (!emprestimoDao.buscarAtivosPorUsuario(idUsuario).isEmpty()) {
                throw new IllegalArgumentException("O usuario ja possui um emprestimo ativo.");
            }

            if (bicicleta == null) {
                throw new IllegalArgumentException("Bicicleta nao encontrada.");
            }

            if (!"DISPONIVEL".equals(bicicleta.getStatus())) {
                throw new IllegalArgumentException("Bicicleta indisponivel.");
            }

            if (bicicleta.getEstacao() == null) {
                throw new IllegalArgumentException("Bicicleta sem estacao.");
            }

            Emprestimo emprestimo = new Emprestimo(
                    usuario, bicicleta, bicicleta.getEstacao());

            bicicleta.setStatus("EMPRESTADA");
            bicicleta.setEstacao(null);

            em.persist(emprestimo);

            em.getTransaction().commit();

        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            em.clear();
            throw e;
        }
    }

    public void devolver(long idEmprestimo, long idEstacao) {
        try {
            em.getTransaction().begin();

            Emprestimo emprestimo = emprestimoDao.buscarPorId(idEmprestimo);
            Estacao estacao = estacaoDao.buscarPorId(idEstacao);

            if (emprestimo == null) {
                throw new IllegalArgumentException("Emprestimo nao encontrado.");
            }

            if (emprestimo.getDataDevolucao() != null) {
                throw new IllegalArgumentException("Emprestimo ja finalizado.");
            }

            if (estacao == null) {
                throw new IllegalArgumentException("Estacao nao encontrada.");
            }

            if (bicicletaDao.buscarPorEstacao(idEstacao).size() >= estacao.getCapacidade()) {
                throw new IllegalArgumentException("Estacao lotada.");
            }

            Bicicleta bicicleta = emprestimo.getBicicleta();

            emprestimo.setDataDevolucao(LocalDateTime.now());
            emprestimo.setEstacaoDevolucao(estacao);

            bicicleta.setStatus("DISPONIVEL");
            bicicleta.setEstacao(estacao);

            em.getTransaction().commit();

        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            em.clear();
            throw e;
        }
    }

    public Emprestimo buscarEmprestimoPorId(long id) {
        return emprestimoDao.buscarPorId(id);
    }

    public List<Emprestimo> buscarTodosOsEmprestimos() {
        return emprestimoDao.buscarTodos();
    }

    public List<Emprestimo> buscarAtivos() {
        return emprestimoDao.buscarAtivos();
    }

    public List<Emprestimo> buscarPorUsuario(long idUsuario) {
        return emprestimoDao.buscarPorUsuario(idUsuario);
    }
}