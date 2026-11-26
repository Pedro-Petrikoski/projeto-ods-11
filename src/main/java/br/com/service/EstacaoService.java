package br.com.service;

import br.com.dao.EstacaoDao;
import br.com.model.Estacao;
import jakarta.persistence.EntityManager;
import java.util.List;

import br.com.dao.BicicletaDao;
import br.com.dao.EmprestimoDao;

public class EstacaoService {

    private EstacaoDao estacaoDao;
    private final BicicletaDao bicicletaDao;
    private final EmprestimoDao emprestimoDao;

    public EstacaoService(EntityManager em) {
        this.estacaoDao = new EstacaoDao(em);
        this.bicicletaDao = new BicicletaDao(em);
        this.emprestimoDao = new EmprestimoDao(em);
    }

    public void inserir(Estacao estacao) {
        validar(estacao);
        estacaoDao.cadastrar(estacao);
    }

    public void alterar(Estacao estacao) {
        validar(estacao);

        int quantidade = bicicletaDao
                .buscarPorEstacao(estacao.getId()).size();

        if (estacao.getCapacidade() < quantidade) {
            throw new IllegalArgumentException(
                    "A capacidade nao pode ser inferior a quantidade de bicicletas da estacao.");
        }

        estacaoDao.atualizar(estacao);
    }

    public void excluir(Estacao estacao) {

        if (!bicicletaDao.buscarPorEstacao(estacao.getId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "A estacao possui bicicletas vinculadas.");
        }

        if (!emprestimoDao.buscarPorEstacao(estacao.getId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "A estacao possui historico de emprestimos.");
        }

        estacaoDao.remover(estacao);
    }

    public Estacao buscarEstacaoPorId(long id) {
        return estacaoDao.buscarPorId(id);
    }

    public List<Estacao> buscarTodasAsEstacoes() {
        return estacaoDao.buscarTodos();
    }

    public List<Estacao> buscarPorNome(String nome) {
        return estacaoDao.buscarPorNome(nome);
    }

    private void validar(Estacao estacao) {
        if (estacao.getNome() == null || estacao.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome da estacao deve ser informado.");
        }

        if (estacao.getEndereco() == null || estacao.getEndereco().isBlank()) {
            throw new IllegalArgumentException("O endereco da estacao deve ser informado.");
        }

        if (estacao.getCapacidade() <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser maior que zero.");
        }
    }
}