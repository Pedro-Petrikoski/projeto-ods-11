package br.com.model;

import java.io.*;

public class PersistenciaBinario implements PersistenciaStrategy {

    @Override
    public void salvar(Relatorio relatorio, String nomeArquivo) {

        if (relatorio != null) {

            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(nomeArquivo))) {

                oos.writeObject(relatorio);

            } catch (IOException e) {
                throw new IllegalStateException(
                        "Erro ao salvar o arquivo: " +
                                e.getMessage(), e);
            }

        } else {
            throw new IllegalArgumentException(
                    "Relatorio vazio!");
        }
    }

    @Override
    public Relatorio carregar(String nomeArquivo) {

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nomeArquivo))) {

            ois.setObjectInputFilter(
                    ObjectInputFilter.Config.createFilter(
                            "maxdepth=20;maxrefs=100000;" +
                                    "maxbytes=10000000;" +
                                    "br.com.model.Relatorio;" +
                                    "java.base/*;!*"));

            return (Relatorio) ois.readObject();

        } catch (ClassNotFoundException | IOException e) {
            throw new IllegalStateException(
                    "Erro ao carregar o arquivo: " +
                            e.getMessage(), e);
        }
    }
}