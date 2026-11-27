package br.com.command;

import br.com.model.PersistenciaBinario;
import br.com.service.RelatorioService;
import br.com.view.RelatorioView;

public class SalvarEmArquivoBinarioCommand implements Command {

    private final RelatorioService service;
    private final RelatorioView view;

    public SalvarEmArquivoBinarioCommand(
            RelatorioService service, RelatorioView view) {
        this.service = service;
        this.view = view;
    }

    @Override
    public void execute() {
        String nomeArquivo = view.lerNomeArquivo() + ".dat";

        service.setEstrategiaPersistencia(new PersistenciaBinario());
        service.salvar(nomeArquivo);

        view.exibirMensagem("Relatorio salvo com sucesso!");
    }
}