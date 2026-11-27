package br.com.command;

import br.com.view.RelatorioView;

public class QuantidadeEmprestimosCommand implements Command {

    private final RelatorioView view;

    public QuantidadeEmprestimosCommand(RelatorioView view) {
        this.view = view;
    }

    @Override
    public void execute() {
        view.quantidadeEmprestimos();
    }
}