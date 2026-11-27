package br.com.command;

import br.com.model.PersistenciaJson;
import br.com.service.RelatorioService;
import br.com.view.RelatorioView;

public class SalvarEmArquivoJsonCommand implements Command {

    private final RelatorioService service;
    private final RelatorioView view;

    public SalvarEmArquivoJsonCommand(
            RelatorioService service, RelatorioView view) {
        this.service = service;
        this.view = view;
    }

    @Override
    public void execute() {
        String nomeArquivo = view.lerNomeArquivo() + ".json";

        service.setEstrategiaPersistencia(new PersistenciaJson());
        service.salvar(nomeArquivo);

        view.exibirMensagem("Relatorio salvo com sucesso!");
    }
}