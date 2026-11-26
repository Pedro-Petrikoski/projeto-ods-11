package br.com.service;

import br.com.dao.BicicletaDao;
import br.com.dao.ManutencaoDao;
import br.com.model.Bicicleta;
import br.com.model.Manutencao;
import jakarta.persistence.EntityManager;
import java.util.List;

public class ManutencaoService {

    private EntityManager em;
    private ManutencaoDao manutencaoDao;
    private BicicletaDao bicicletaDao;

    public ManutencaoService(EntityManager em) {
        this.em = em;
        manutencaoDao = new ManutencaoDao(em);
        bicicletaDao = new BicicletaDao(em);
    }

    public void iniciar(long idBicicleta, String descricao) {
        try {
            em.getTransaction().begin();

            Bicicleta bicicleta = bicicletaDao.buscarPorId(idBicicleta);

            if (bicicleta == null) {
                throw new IllegalArgumentException("Bicicleta nao encontrada.");
            }

            if (!"DISPONIVEL".equals(bicicleta.getStatus())) {
                throw new IllegalArgumentException("Bicicleta indisponivel para manutencao.");
            }

            if (descricao == null || descricao.isBlank()) {
                throw new IllegalArgumentException("A descricao deve ser informada.");
            }

            Manutencao manutencao = new Manutencao(bicicleta, descricao);

            bicicleta.setStatus("MANUTENCAO");

            em.persist(manutencao);

            em.getTransaction().commit();

        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            em.clear();
            throw e;
        }
    }

    public void concluir(long idManutencao) {
        try {
            em.getTransaction().begin();

            Manutencao manutencao = manutencaoDao.buscarPorId(idManutencao);

            if (manutencao == null) {
                throw new IllegalArgumentException("Manutencao nao encontrada.");
            }

            if (!"PENDENTE".equals(manutencao.getStatus())) {
                throw new IllegalArgumentException("Manutencao nao esta pendente.");
            }

            Bicicleta bicicleta = manutencao.getBicicleta();

            manutencao.setStatus("CONCLUIDA");
            bicicleta.setStatus("DISPONIVEL");

            em.getTransaction().commit();

        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            em.clear();
            throw e;
        }
    }

    public Manutencao buscarManutencaoPorId(long id) {
        return manutencaoDao.buscarPorId(id);
    }

    public List<Manutencao> buscarTodasAsManutencoes() {
        return manutencaoDao.buscarTodos();
    }

    public List<Manutencao> buscarPendentes() {
        return manutencaoDao.buscarPendentes();
    }

    public List<Manutencao> buscarPorBicicleta(long idBicicleta) {
        return manutencaoDao.buscarPorBicicleta(idBicicleta);
    }
}