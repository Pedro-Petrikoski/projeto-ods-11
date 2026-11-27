package br.com.dao;

import br.com.exception.DataAccessException;
import br.com.model.Manutencao;
import jakarta.persistence.EntityManager;
import java.util.List;

public class ManutencaoDao extends GenericDao<Manutencao> {
    public ManutencaoDao(EntityManager em) {
        super(em, Manutencao.class);
    }

    public List<Manutencao> buscarPendentes() {
        try {
            String jpql = "SELECT m FROM Manutencao m WHERE m.status = :status ORDER BY m.id ASC";

            return em.createQuery(jpql, Manutencao.class)
                    .setParameter("status", "PENDENTE")
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar manutencoes pendentes", e);
        }
    }

    public List<Manutencao> buscarPorBicicleta(long idBicicleta) {
        try {
            String jpql = "SELECT m FROM Manutencao m WHERE m.bicicleta.id = :id ORDER BY m.id ASC";

            return em.createQuery(jpql, Manutencao.class)
                    .setParameter("id", idBicicleta)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar manutencoes por bicicleta", e);
        }
    }
}