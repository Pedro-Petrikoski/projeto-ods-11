package br.com.dao;

import br.com.exception.DataAccessException;
import br.com.model.Usuario;
import jakarta.persistence.EntityManager;
import java.util.List;

public class UsuarioDao extends GenericDao<Usuario> {
    public UsuarioDao(EntityManager em) {
        super(em, Usuario.class);
    }

    public List<Usuario> buscarPorCpf(String cpf) {
        try {
            String jpql = "SELECT u FROM Usuario u WHERE u.cpf = :cpf ORDER BY u.id ASC";

            return em.createQuery(jpql, Usuario.class)
                    .setParameter("cpf", cpf)
                    .getResultList();

        } catch (Exception e) {
            throw new DataAccessException("Erro ao buscar usuario por CPF: " + cpf, e);
        }
    }
}