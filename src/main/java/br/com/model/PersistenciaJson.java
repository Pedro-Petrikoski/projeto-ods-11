package br.com.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;

public class PersistenciaJson implements PersistenciaStrategy {

    @Override
    public void salvar(Relatorio relatorio, String nomeArquivo) {

        if (relatorio != null) {

            try {
                ObjectMapper objectMapper = new ObjectMapper();

                objectMapper.registerModule(new JavaTimeModule());

                objectMapper.enable(
                        SerializationFeature.INDENT_OUTPUT);

                objectMapper.disable(
                        SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

                objectMapper.writeValue(
                        new File(nomeArquivo), relatorio);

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

        try {
            ObjectMapper objectMapper = new ObjectMapper();

            objectMapper.registerModule(new JavaTimeModule());

            return objectMapper.readValue(
                    new File(nomeArquivo), Relatorio.class);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Erro ao carregar o arquivo: " +
                            e.getMessage(), e);
        }
    }
}