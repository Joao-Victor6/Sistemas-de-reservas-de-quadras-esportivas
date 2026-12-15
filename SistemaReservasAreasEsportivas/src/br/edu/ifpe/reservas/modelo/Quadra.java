package br.edu.ifpe.reservas.modelo;

public class Quadra extends AreaEsportiva {
    public Quadra(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }
    public String tipo() { return "Quadra"; }
    public int duracaoMaximaMinutos() { return 120; }
    public int aberturaMinutos() { return 7 * 60; }
    public int fechamentoMinutos() { return 22 * 60; }
    public int antecedenciaMinimaDias() { return 0; }
}
