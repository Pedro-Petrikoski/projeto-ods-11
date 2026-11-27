package br.com.dao;

import br.com.exception.DataAccessException;
import br.com.model.Emprestimo;
import jakarta.persistence.EntityManager;
import java.util.List;

public class EmprestimoDao extends GenericDao<Emprestimo> {
    public EmprestimoDao(EntityManager em) {
        super(em, Emprestimo.class);
    }

    public List<Emprestimo> buscarAtivos() {
        try {
            String jpql = "SELECT e FROM Emprestimo e WHERE e.dataDevolucao IS NULL ORDER BY e.id ASC";

            return em.createQuery(jpql, Emprestimo.class)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar emprestimos ativos", e);
        }
    }

    public List<Emprestimo> buscarPorUsuario(long idUsuario) {
        try {
            String jpql = "SELECT e FROM Emprestimo e WHERE e.usuario.id = :id ORDER BY e.id ASC";

            return em.createQuery(jpql, Emprestimo.class)
                    .setParameter("id", idUsuario)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar emprestimos por usuario", e);
        }
    }

    public List<Emprestimo> buscarPorEstacao(long idEstacao) {
        try {
            return em.createQuery(
                            "SELECT e FROM Emprestimo e " +
                                    "WHERE e.estacaoRetirada.id = :id OR e.estacaoDevolucao.id = :id " +
                                    "ORDER BY e.id ASC",
                            Emprestimo.class)
                    .setParameter("id", idEstacao)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException(
                    "Erro ao buscar emprestimos por estacao.", e);
        }
    }

    public List<Emprestimo> buscarPorBicicleta(long idBicicleta) {
        try {
            return em.createQuery(
                            "SELECT e FROM Emprestimo e " +
                                    "WHERE e.bicicleta.id = :id ORDER BY e.id ASC",
                            Emprestimo.class)
                    .setParameter("id", idBicicleta)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException(
                    "Erro ao buscar emprestimos por bicicleta.", e);
        }
    }

    public List<Emprestimo> buscarAtivosPorUsuario(long idUsuario) {
        try {
            String jpql = "SELECT e FROM Emprestimo e " +
                    "WHERE e.usuario.id = :id " +
                    "AND e.dataDevolucao IS NULL " +
                    "ORDER BY e.id ASC";

            return em.createQuery(jpql, Emprestimo.class)
                    .setParameter("id", idUsuario)
                    .getResultList();
        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar emprestimos ativos do usuario.", e);
        }
    }
}