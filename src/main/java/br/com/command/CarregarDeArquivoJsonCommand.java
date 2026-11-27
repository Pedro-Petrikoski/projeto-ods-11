package br.com.command;

import br.com.model.PersistenciaJson;
import br.com.service.RelatorioService;
import br.com.view.RelatorioView;

public class CarregarDeArquivoJsonCommand implements Command {

    private final RelatorioService service;
    private final RelatorioView view;

    public CarregarDeArquivoJsonCommand(
            RelatorioService service, RelatorioView view) {
        this.service = service;
        this.view = view;
    }

    @Override
    public void execute() {
        String nomeArquivo = view.lerNomeArquivo() + ".json";

        service.setEstrategiaPersistencia(new PersistenciaJson());

        view.exibirRelatorio(service.carregar(nomeArquivo));
    }
}