package br.com.command;

import br.com.view.RelatorioView;

public class OcupacaoEstacoesCommand implements Command {

    private final RelatorioView view;

    public OcupacaoEstacoesCommand(RelatorioView view) {
        this.view = view;
    }

    @Override
    public void execute() {
        view.ocupacaoEstacoes();
    }
}