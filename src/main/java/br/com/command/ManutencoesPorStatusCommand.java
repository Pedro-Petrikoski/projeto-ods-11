package br.com.command;

import br.com.view.RelatorioView;

public class ManutencoesPorStatusCommand implements Command {

    private final RelatorioView view;

    public ManutencoesPorStatusCommand(RelatorioView view) {
        this.view = view;
    }

    @Override
    public void execute() {
        view.manutencoesPorStatus();
    }
}