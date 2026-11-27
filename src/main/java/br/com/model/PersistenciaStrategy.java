package br.com.model;

public interface PersistenciaStrategy {

    void salvar(Relatorio relatorio, String caminhoArquivo);

    Relatorio carregar(String caminhoArquivo);
}