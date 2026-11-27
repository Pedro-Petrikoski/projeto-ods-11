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

    public void alterar(long id, String codigo,
                        String modelo, long idEstacao) {

        Bicicleta bicicleta = bicicletaDao.buscarPorId(id);

        if (bicicleta == null) {
            throw new IllegalArgumentException(
                    "Bicicleta nao encontrada.");
        }

        if (!"DISPONIVEL".equals(bicicleta.getStatus())) {
            throw new IllegalArgumentException(
                    "Somente bicicletas disponiveis podem ser alteradas.");
        }

        Estacao estacao = validarDados(
                codigo, modelo, idEstacao, id);

        bicicleta.setCodigo(codigo);
        bicicleta.setModelo(modelo);
        bicicleta.setEstacao(estacao);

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

        if (bicicleta.getEstacao() == null ||
                bicicleta.getEstacao().getId() == null) {
            throw new IllegalArgumentException(
                    "Estacao invalida.");
        }

        Estacao estacao = validarDados(
                bicicleta.getCodigo(),
                bicicleta.getModelo(),
                bicicleta.getEstacao().getId(),
                bicicleta.getId());

        bicicleta.setEstacao(estacao);
    }

    private Estacao validarDados(String codigo, String modelo,
                                 long idEstacao, Long id) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "Codigo invalido.");
        }

        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException(
                    "Modelo invalido.");
        }

        for (Bicicleta existente :
                bicicletaDao.buscarPorCodigo(codigo)) {

            if (!existente.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "Codigo ja cadastrado.");
            }
        }

        Estacao estacao = estacaoDao.buscarPorId(idEstacao);

        if (estacao == null) {
            throw new IllegalArgumentException(
                    "Estacao nao encontrada.");
        }

        long quantidade = bicicletaDao
                .buscarPorEstacao(idEstacao)
                .stream()
                .filter(b -> !b.getId().equals(id))
                .count();

        if (quantidade >= estacao.getCapacidade()) {
            throw new IllegalArgumentException(
                    "A estacao atingiu sua capacidade maxima.");
        }

        return estacao;
    }
}