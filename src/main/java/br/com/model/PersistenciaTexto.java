package br.com.model;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

public class PersistenciaTexto implements PersistenciaStrategy {

    @Override
    public void salvar(Relatorio relatorio, String nomeArquivo) {

        if (relatorio != null) {

            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(nomeArquivo,
                            StandardCharsets.UTF_8, false))) {

                escreverLinha(writer, "DATA",
                        relatorio.getDataGeracao().toString());

                escreverLinha(writer, "ATIVOS",
                        String.valueOf(
                                relatorio.getEmprestimosAtivos()));

                escreverLinha(writer, "FINALIZADOS",
                        String.valueOf(
                                relatorio.getEmprestimosFinalizados()));

                escreverLinha(writer, "TEMPO_MEDIO",
                        String.valueOf(
                                relatorio.getTempoMedioUtilizacao()));

                escreverMapa(writer, "BICICLETA",
                        relatorio.getBicicletasPorStatus());

                escreverMapa(writer, "ESTACAO",
                        relatorio.getOcupacaoEstacoes());

                escreverMapa(writer, "RANKING_BICICLETA",
                        relatorio.getRankingBicicletas());

                escreverMapa(writer, "RANKING_ESTACAO",
                        relatorio.getRankingEstacoes());

                escreverMapa(writer, "MANUTENCAO",
                        relatorio.getManutencoesPorStatus());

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

        try (BufferedReader reader = new BufferedReader(
                new FileReader(nomeArquivo,
                        StandardCharsets.UTF_8))) {

            Relatorio relatorio = new Relatorio();

            String linha;
            boolean dataEncontrada = false;

            while ((linha = reader.readLine()) != null) {

                String[] partes = linha.split(";", -1);

                if (partes.length < 2) {
                    throw new IllegalArgumentException(
                            "Formato de arquivo invalido.");
                }

                switch (partes[0]) {

                    case "DATA" -> {
                        relatorio.setDataGeracao(
                                LocalDateTime.parse(partes[1]));
                        dataEncontrada = true;
                    }

                    case "ATIVOS" ->
                            relatorio.setEmprestimosAtivos(
                                    Long.parseLong(partes[1]));

                    case "FINALIZADOS" ->
                            relatorio.setEmprestimosFinalizados(
                                    Long.parseLong(partes[1]));

                    case "TEMPO_MEDIO" ->
                            relatorio.setTempoMedioUtilizacao(
                                    Double.parseDouble(partes[1]));

                    case "BICICLETA" ->
                            relatorio.getBicicletasPorStatus().put(
                                    recuperarChave(partes),
                                    Long.parseLong(partes[2]));

                    case "ESTACAO" ->
                            relatorio.getOcupacaoEstacoes().put(
                                    recuperarChave(partes),
                                    partes[2]);

                    case "RANKING_BICICLETA" ->
                            relatorio.getRankingBicicletas().put(
                                    recuperarChave(partes),
                                    Long.parseLong(partes[2]));

                    case "RANKING_ESTACAO" ->
                            relatorio.getRankingEstacoes().put(
                                    recuperarChave(partes),
                                    Long.parseLong(partes[2]));

                    case "MANUTENCAO" ->
                            relatorio.getManutencoesPorStatus().put(
                                    recuperarChave(partes),
                                    Long.parseLong(partes[2]));

                    default -> throw new IllegalArgumentException(
                            "Formato de arquivo invalido.");
                }
            }

            if (!dataEncontrada) {
                throw new IllegalArgumentException(
                        "O arquivo nao possui um relatorio valido.");
            }

            return relatorio;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Erro ao carregar o arquivo: " +
                            e.getMessage(), e);
        }
    }

    private void escreverLinha(BufferedWriter writer,
                               String tipo,
                               String valor) throws IOException {

        writer.write(tipo + ";" + valor);
        writer.newLine();
    }

    private void escreverMapa(BufferedWriter writer,
                              String tipo,
                              Map<String, ?> mapa) throws IOException {

        for (Map.Entry<String, ?> item : mapa.entrySet()) {

            String chave = item.getKey();

            if (chave.contains(";") ||
                    chave.contains("\n") ||
                    chave.contains("\r")) {

                throw new IllegalArgumentException(
                        "O indicador possui caracteres invalidos.");
            }

            writer.write(tipo + ";" +
                    chave + ";" + item.getValue());

            writer.newLine();
        }
    }

    private String recuperarChave(String[] partes) {

        if (partes.length != 3) {
            throw new IllegalArgumentException(
                    "Formato de indicador invalido.");
        }

        return partes[1];
    }
}