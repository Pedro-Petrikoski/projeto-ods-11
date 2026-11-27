package br.com.dao;

import br.com.exception.DataAccessException;
import br.com.model.Bicicleta;
import jakarta.persistence.EntityManager;
import java.util.List;

public class BicicletaDao extends GenericDao<Bicicleta> {
    public BicicletaDao(EntityManager em) {
        super(em, Bicicleta.class);
    }

    public List<Bicicleta> buscarPorCodigo(String codigo) {
        try {
            String jpql = "SELECT b FROM Bicicleta b WHERE b.codigo = :codigo ORDER BY b.id ASC";

            return em.createQuery(jpql, Bicicleta.class)
                    .setParameter("codigo", codigo)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar bicicleta por codigo: " + codigo, e);
        }
    }

    public List<Bicicleta> buscarPorEstacao(long idEstacao) {
        try {
            String jpql = "SELECT b FROM Bicicleta b WHERE b.estacao.id = :id ORDER BY b.id ASC";

            return em.createQuery(jpql, Bicicleta.class)
                    .setParameter("id", idEstacao)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar bicicletas por estacao", e);
        }
    }
}