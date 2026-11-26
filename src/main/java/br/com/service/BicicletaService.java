package br.com.service;

import br.com.dao.BicicletaDao;
import br.com.dao.EstacaoDao;
import br.com.model.Bicicleta;
import br.com.model.Estacao;
import jakarta.persistence.EntityManager;
import java.util.List;

public class BicicletaService {

    private BicicletaDao bicicletaDao;
    private EstacaoDao estacaoDao;

    public BicicletaService(EntityManager em) {
        bicicletaDao = new BicicletaDao(em);
        estacaoDao = new EstacaoDao(em);
    }

    public void inserir(Bicicleta bicicleta) {
        bicicleta.setStatus("DISPONIVEL");
        validar(bicicleta);
        bicicletaDao.cadastrar(bicicleta);
    }

    public void alterar(Bicicleta bicicleta) {
        validar(bicicleta);
        bicicletaDao.atualizar(bicicleta);
    }

    public void excluir(Bicicleta bicicleta) {
        bicicletaDao.remover(bicicleta);
    }

    public Bicicleta buscarBicicletaPorId(long id) {
        return bicicletaDao.buscarPorId(id);
    }

    public List<Bicicleta> buscarTodasAsBicicletas() {
        return bicicletaDao.buscarTodos();
    }

    public List<Bicicleta> buscarPorCodigo(String codigo) {
        return bicicletaDao.buscarPorCodigo(codigo);
    }

    public List<Bicicleta> buscarPorEstacao(long idEstacao) {
        return bicicletaDao.buscarPorEstacao(idEstacao);
    }

    private void validar(Bicicleta bicicleta) {
        if (bicicleta.getCodigo() == null || bicicleta.getCodigo().isBlank()) {
            throw new IllegalArgumentException("O codigo deve ser informado.");
        }

        if (bicicleta.getModelo() == null || bicicleta.getModelo().isBlank()) {
            throw new IllegalArgumentException("O modelo deve ser informado.");
        }

        for (Bicicleta existente : bicicletaDao.buscarPorCodigo(bicicleta.getCodigo())) {
            if (!existente.getId().equals(bicicleta.getId())) {
                throw new IllegalArgumentException("Codigo ja cadastrado.");
            }
        }

        if (bicicleta.getEstacao() == null || bicicleta.getEstacao().getId() == null) {
            throw new IllegalArgumentException("A estacao deve ser informada.");
        }

        Estacao estacao = estacaoDao.buscarPorId(bicicleta.getEstacao().getId());

        if (estacao == null) {
            throw new IllegalArgumentException("Estacao nao encontrada.");
        }

        long quantidade = bicicletaDao.buscarPorEstacao(estacao.getId())
                .stream()
                .filter(b -> !b.getId().equals(bicicleta.getId()))
                .count();

        if (quantidade >= estacao.getCapacidade()) {
            throw new IllegalArgumentException("A estacao atingiu sua capacidade maxima.");
        }

        bicicleta.setEstacao(estacao);
    }
}