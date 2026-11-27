package br.com.command;

import br.com.view.RelatorioView;

public class RelatorioGeralCommand implements Command {

    private final RelatorioView view;

    public RelatorioGeralCommand(RelatorioView view) {
        this.view = view;
    }

    @Override
    public void execute() {
        view.relatorioGeral();
    }
}