package br.edu.ifpe.reservas.modelo;

public class SalaDeGinastica extends AreaEsportiva {
    public SalaDeGinastica(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }
    public String tipo() { return "SalaDeGinastica"; }
    public int duracaoMaximaMinutos() { return 120; }
    public int aberturaMinutos() { return 8 * 60; }
    public int fechamentoMinutos() { return 21 * 60; }
    public int antecedenciaMinimaDias() { return 1; }
}
