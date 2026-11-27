package br.com.service;

import br.com.dao.BicicletaDao;
import br.com.dao.EstacaoDao;
import br.com.dao.EmprestimoDao;
import br.com.dao.ManutencaoDao;
import br.com.model.Bicicleta;
import br.com.model.Estacao;
import jakarta.persistence.EntityManager;

import java.util.List;

public class BicicletaService {

    private final BicicletaDao bicicletaDao;
    private final EstacaoDao estacaoDao;
    private final EmprestimoDao emprestimoDao;
    private final ManutencaoDao manutencaoDao;

    public BicicletaService(EntityManager em) {
        this.bicicletaDao = new BicicletaDao(em);
        this.estacaoDao = new EstacaoDao(em);
        this.emprestimoDao = new EmprestimoDao(em);
        this.manutencaoDao = new ManutencaoDao(em);
    }

    public void inserir(Bicicleta bicicleta) {
        bicicleta.setStatus("DISPONIVEL");
        validar(bicicleta);
        bicicletaDao.cadastrar(bicicleta);
    }

    public void alterar(Bicicleta bicicleta) {

        if (!"DISPONIVEL".equals(bicicleta.getStatus())) {
            throw new IllegalArgumentException(
                    "Somente bicicletas disponiveis podem ser alteradas.");
        }

        validar(bicicleta);
        bicicletaDao.atualizar(bicicleta);
    }

    public void excluir(Bicicleta bicicleta) {

        if (!"DISPONIVEL".equals(bicicleta.getStatus())) {
            throw new IllegalArgumentException(
                    "A bicicleta nao esta disponivel.");
        }

        if (!emprestimoDao.buscarPorBicicleta(
                bicicleta.getId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "A bicicleta possui historico de emprestimos.");
        }

        if (!manutencaoDao.buscarPorBicicleta(
                bicicleta.getId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "A bicicleta possui historico de manutencoes.");
        }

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

        if (bicicleta.getCodigo() == null ||
                bicicleta.getCodigo().isBlank()) {
            throw new IllegalArgumentException(
                    "Codigo invalido.");
        }

        if (bicicleta.getModelo() == null ||
                bicicleta.getModelo().isBlank()) {
            throw new IllegalArgumentException(
                    "Modelo invalido.");
        }

        for (Bicicleta existente :
                bicicletaDao.buscarPorCodigo(bicicleta.getCodigo())) {

            if (!existente.getId().equals(bicicleta.getId())) {
                throw new IllegalArgumentException(
                        "Codigo ja cadastrado.");
            }
        }

        if (bicicleta.getEstacao() == null ||
                bicicleta.getEstacao().getId() == null) {
            throw new IllegalArgumentException(
                    "Estacao invalida.");
        }

        Estacao estacao = estacaoDao.buscarPorId(
                bicicleta.getEstacao().getId());

        if (estacao == null) {
            throw new IllegalArgumentException(
                    "Estacao nao encontrada.");
        }

        long quantidade = bicicletaDao
                .buscarPorEstacao(estacao.getId())
                .stream()
                .filter(b -> !b.getId().equals(bicicleta.getId()))
                .count();

        if (quantidade >= estacao.getCapacidade()) {
            throw new IllegalArgumentException(
                    "A estacao atingiu sua capacidade maxima.");
        }

        bicicleta.setEstacao(estacao);
    }
}