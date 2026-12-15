package br.edu.ifpe.reservas.modelo;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Reserva implements Exportavel {
    private int numero;
    private String codigoArea;
    private String nomeArea;
    private String solicitante;
    private LocalDate data;
    private LocalTime inicio;
    private LocalTime fim;
    private String finalidade;

    public Reserva(int numero, AreaEsportiva area, String solicitante, LocalDate data,
                   LocalTime inicio, LocalTime fim, String finalidade) {
        if (numero <= 0 || area == null || data == null || inicio == null || fim == null) {
            throw new IllegalArgumentException("Dados da reserva inválidos.");
        }
        if (!fim.isAfter(inicio)) {
            throw new IllegalArgumentException("O fim deve ser depois do início.");
        }
        if (solicitante == null || solicitante.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o solicitante.");
        }
        if (finalidade == null || finalidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a finalidade.");
        }
        this.numero = numero;
        this.codigoArea = area.getCodigo();
        this.nomeArea = area.getNome();
        this.solicitante = solicitante.trim();
        this.data = data;
        this.inicio = inicio;
        this.fim = fim;
        this.finalidade = finalidade.trim();
    }

    public int duracaoMinutos() {
        return (int) Duration.between(inicio, fim).toMinutes();
    }

    public boolean conflitaCom(Reserva outra) {
        return codigoArea.equals(outra.codigoArea)
                && data.equals(outra.data)
                && inicio.isBefore(outra.fim)
                && outra.inicio.isBefore(fim);
    }

    public int getNumero() { return numero; }
    public String getCodigoArea() { return codigoArea; }
    public String getNomeArea() { return nomeArea; }
    public String getSolicitante() { return solicitante; }
    public LocalDate getData() { return data; }
    public LocalTime getInicio() { return inicio; }
    public LocalTime getFim() { return fim; }
    public String getFinalidade() { return finalidade; }

    @Override
    public String paraCsv() {
        return numero + ";" + codigoArea + ";" + solicitante + ";" + data
                + ";" + inicio + ";" + fim + ";" + finalidade;
    }

    @Override
    public String toString() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return "#" + numero + " " + nomeArea + " | " + data.format(formato)
                + " " + inicio + "-" + fim + " | " + solicitante + " | " + finalidade;
    }
}
