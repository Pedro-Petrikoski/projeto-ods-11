package br.com.dao;

import br.com.exception.DataAccessException;
import br.com.model.Estacao;
import jakarta.persistence.EntityManager;
import java.util.List;

public class EstacaoDao extends GenericDao<Estacao> {
    public EstacaoDao(EntityManager em) {
        super(em, Estacao.class);
    }

    public List<Estacao> buscarPorNome(String nome) {
        try {
            String jpql = "SELECT e FROM Estacao e WHERE e.nome = :nome ORDER BY e.id ASC";

            return em.createQuery(jpql, Estacao.class)
                    .setParameter("nome", nome)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar estacao por nome: " + nome, e);
        }
    }
}