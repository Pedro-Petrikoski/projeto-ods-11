package br.com.controller;

import br.com.command.*;
import br.com.service.RelatorioService;
import br.com.view.RelatorioView;

import java.util.HashMap;
import java.util.Map;

public class RelatorioController {

    private final RelatorioService service;
    private final RelatorioView view;
    private final Map<Integer, Command> comandos = new HashMap<>();

    public RelatorioController(
            RelatorioService service, RelatorioView view) {
        this.service = service;
        this.view = view;
        registrarComandos();
    }

    private void registrarComandos() {
        comandos.put(1, new BicicletasPorStatusCommand(view));
        comandos.put(2, new OcupacaoEstacoesCommand(view));
        comandos.put(3, new QuantidadeEmprestimosCommand(view));
        comandos.put(4, new TempoMedioUtilizacaoCommand(view));
        comandos.put(5, new RankingBicicletasCommand(view));
        comandos.put(6, new RankingEstacoesCommand(view));
        comandos.put(7, new ManutencoesPorStatusCommand(view));
        comandos.put(8, new RelatorioGeralCommand(view));
        comandos.put(9, new SalvarEmArquivoTextoCommand(service, view));
        comandos.put(10, new CarregarDeArquivoTextoCommand(service, view));
        comandos.put(11, new SalvarEmArquivoBinarioCommand(service, view));
        comandos.put(12, new CarregarDeArquivoBinarioCommand(service, view));
        comandos.put(13, new SalvarEmArquivoJsonCommand(service, view));
        comandos.put(14, new CarregarDeArquivoJsonCommand(service, view));
    }

    public void iniciar() {
        int opcao;

        do {
            view.exibirMenu();
            opcao = view.lerOpcao();

            if (opcao != 0) {
                processarOpcao(opcao);
            }

        } while (opcao != 0);
    }

    private void processarOpcao(int opcao) {
        Command comando = comandos.get(opcao);

        if (comando != null) {
            try {
                comando.execute();
            } catch (RuntimeException e) {
                view.exibirMensagem("Erro: " + e.getMessage());
            }
        } else {
            view.exibirMensagem("Opcao invalida!");
        }
    }
}