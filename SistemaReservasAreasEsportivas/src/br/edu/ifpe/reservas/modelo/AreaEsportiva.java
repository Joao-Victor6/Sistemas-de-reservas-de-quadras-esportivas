package br.edu.ifpe.reservas.modelo;

public abstract class AreaEsportiva implements Exportavel {
    private String codigo;
    private String nome;
    private int capacidade;

    public AreaEsportiva(String codigo, String nome, int capacidade) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o código da área.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome da área.");
        }
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser maior que zero.");
        }
        this.codigo = codigo.trim();
        this.nome = nome.trim();
        this.capacidade = capacidade;
    }

    public abstract String tipo();
    public abstract int duracaoMaximaMinutos();
    public abstract int aberturaMinutos();
    public abstract int fechamentoMinutos();
    public abstract int antecedenciaMinimaDias();

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public int getCapacidade() { return capacidade; }

    public String horario(int minutos) {
        int hora = minutos / 60;
        int minuto = minutos % 60;
        return String.format("%02d:%02d", hora, minuto);
    }

    @Override
    public String paraCsv() {
        return tipo() + ";" + codigo + ";" + nome + ";" + capacidade;
    }

    @Override
    public String toString() {
        return codigo + " | " + nome + " | " + tipo() + " | capacidade: " + capacidade
                + " | " + horario(aberturaMinutos()) + " às " + horario(fechamentoMinutos())
                + " | duração máxima: " + duracaoMaximaMinutos() + " min";
    }
}
