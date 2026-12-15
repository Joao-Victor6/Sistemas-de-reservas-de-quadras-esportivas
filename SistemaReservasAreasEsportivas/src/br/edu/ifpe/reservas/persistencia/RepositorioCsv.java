package br.edu.ifpe.reservas.persistencia;

import br.edu.ifpe.reservas.modelo.AreaEsportiva;
import br.edu.ifpe.reservas.modelo.CampoDeFutebol;
import br.edu.ifpe.reservas.modelo.Quadra;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.SalaDeGinastica;
import br.edu.ifpe.reservas.servico.GerenciadorReservas;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class RepositorioCsv {
    private Path pasta = Path.of("dados");
    private Path arquivoAreas = pasta.resolve("areas.csv");
    private Path arquivoReservas = pasta.resolve("reservas.csv");

    public void carregar(GerenciadorReservas gerenciador) throws IOException {
        if (Files.exists(arquivoAreas)) {
            ArrayList<String> linhas = new ArrayList<String>(Files.readAllLines(arquivoAreas, StandardCharsets.UTF_8));
            for (int i = 0; i < linhas.size(); i++) {
                String linha = linhas.get(i);
                if (linha.trim().isEmpty()) continue;
                try {
                    String[] campos = linha.split(";", -1);
                    if (campos.length != 4) continue;
                    int capacidade = Integer.parseInt(campos[3]);
                    AreaEsportiva area = null;
                    if (campos[0].equals("Quadra")) area = new Quadra(campos[1], campos[2], capacidade);
                    else if (campos[0].equals("CampoDeFutebol")) area = new CampoDeFutebol(campos[1], campos[2], capacidade);
                    else if (campos[0].equals("SalaDeGinastica")) area = new SalaDeGinastica(campos[1], campos[2], capacidade);
                    if (area != null && gerenciador.buscarArea(area.getCodigo()) == null) gerenciador.carregarArea(area);
                } catch (RuntimeException e) {
                    // Uma linha inválida não impede a leitura das demais.
                }
            }
        }

        if (Files.exists(arquivoReservas)) {
            ArrayList<String> linhas = new ArrayList<String>(Files.readAllLines(arquivoReservas, StandardCharsets.UTF_8));
            for (int i = 0; i < linhas.size(); i++) {
                String linha = linhas.get(i);
                if (linha.trim().isEmpty()) continue;
                try {
                    String[] campos = linha.split(";", -1);
                    if (campos.length != 7) continue;
                    AreaEsportiva area = gerenciador.buscarArea(campos[1]);
                    if (area == null) continue;
                    Reserva reserva = new Reserva(Integer.parseInt(campos[0]), area, campos[2],
                            LocalDate.parse(campos[3]), LocalTime.parse(campos[4]),
                            LocalTime.parse(campos[5]), campos[6]);
                    gerenciador.carregarReserva(reserva);
                } catch (RuntimeException e) {
                    // Uma linha inválida não impede a leitura das demais.
                }
            }
        }
    }

    public void salvar(GerenciadorReservas gerenciador) throws IOException {
        Files.createDirectories(pasta);
        ArrayList<String> linhasAreas = new ArrayList<String>();
        ArrayList<String> linhasReservas = new ArrayList<String>();
        ArrayList<AreaEsportiva> areas = gerenciador.listarAreas();
        ArrayList<Reserva> reservas = gerenciador.listarReservas();
        for (int i = 0; i < areas.size(); i++) linhasAreas.add(areas.get(i).paraCsv());
        for (int i = 0; i < reservas.size(); i++) linhasReservas.add(reservas.get(i).paraCsv());
        Files.write(arquivoAreas, linhasAreas, StandardCharsets.UTF_8);
        Files.write(arquivoReservas, linhasReservas, StandardCharsets.UTF_8);
    }
}
