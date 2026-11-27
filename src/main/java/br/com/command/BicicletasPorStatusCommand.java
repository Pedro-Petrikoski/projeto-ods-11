package br.com.command;

import br.com.view.RelatorioView;

public class BicicletasPorStatusCommand implements Command {

    private final RelatorioView view;

    public BicicletasPorStatusCommand(RelatorioView view) {
        this.view = view;
    }

    @Override
    public void execute() {
        view.bicicletasPorStatus();
    }
}