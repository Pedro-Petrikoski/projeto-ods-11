package br.com.command;

import br.com.model.PersistenciaBinario;
import br.com.service.RelatorioService;
import br.com.view.RelatorioView;

public class CarregarDeArquivoBinarioCommand implements Command {

    private final RelatorioService service;
    private final RelatorioView view;

    public CarregarDeArquivoBinarioCommand(
            RelatorioService service, RelatorioView view) {
        this.service = service;
        this.view = view;
    }

    @Override
    public void execute() {
        String nomeArquivo = view.lerNomeArquivo() + ".dat";

        service.setEstrategiaPersistencia(new PersistenciaBinario());

        view.exibirRelatorio(service.carregar(nomeArquivo));
    }
}