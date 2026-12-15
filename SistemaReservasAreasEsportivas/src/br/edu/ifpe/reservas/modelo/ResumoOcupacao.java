package br.edu.ifpe.reservas.modelo;

// Record exigido pelo requisito RT6: guarda os dados de um resumo.
public record ResumoOcupacao(String codigoArea, String nomeArea,
                             double totalHoras, int quantidadeReservas) {
}
