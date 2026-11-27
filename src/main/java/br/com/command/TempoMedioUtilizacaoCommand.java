package br.com.command;

import br.com.view.RelatorioView;

public class TempoMedioUtilizacaoCommand implements Command {

    private final RelatorioView view;

    public TempoMedioUtilizacaoCommand(RelatorioView view) {
        this.view = view;
    }

    @Override
    public void execute() {
        view.tempoMedioUtilizacao();
    }
}