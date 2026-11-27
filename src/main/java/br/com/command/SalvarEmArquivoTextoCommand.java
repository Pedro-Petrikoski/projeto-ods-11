package br.com.command;

import br.com.model.PersistenciaTexto;
import br.com.service.RelatorioService;
import br.com.view.RelatorioView;

public class SalvarEmArquivoTextoCommand implements Command {

    private final RelatorioService service;
    private final RelatorioView view;

    public SalvarEmArquivoTextoCommand(
            RelatorioService service, RelatorioView view) {
        this.service = service;
        this.view = view;
    }

    @Override
    public void execute() {
        String nomeArquivo = view.lerNomeArquivo() + ".txt";

        service.setEstrategiaPersistencia(new PersistenciaTexto());
        service.salvar(nomeArquivo);

        view.exibirMensagem("Relatorio salvo com sucesso!");
    }
}