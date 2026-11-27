package br.com.command;

import br.com.view.RelatorioView;

public class RankingEstacoesCommand implements Command {

    private final RelatorioView view;

    public RankingEstacoesCommand(RelatorioView view) {
        this.view = view;
    }

    @Override
    public void execute() {
        view.rankingEstacoes();
    }
}