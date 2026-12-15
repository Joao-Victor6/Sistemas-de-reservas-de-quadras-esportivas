package br.edu.ifpe.reservas.modelo;

public class CampoDeFutebol extends AreaEsportiva {
    public CampoDeFutebol(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }
    public String tipo() { return "CampoDeFutebol"; }
    public int duracaoMaximaMinutos() { return 180; }
    public int aberturaMinutos() { return 6 * 60; }
    public int fechamentoMinutos() { return 20 * 60; }
    public int antecedenciaMinimaDias() { return 2; }
}
