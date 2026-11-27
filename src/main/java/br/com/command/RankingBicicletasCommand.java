package br.com.command;

import br.com.view.RelatorioView;

public class RankingBicicletasCommand implements Command {

    private final RelatorioView view;

    public RankingBicicletasCommand(RelatorioView view) {
        this.view = view;
    }

    @Override
    public void execute() {
        view.rankingBicicletas();
    }
}