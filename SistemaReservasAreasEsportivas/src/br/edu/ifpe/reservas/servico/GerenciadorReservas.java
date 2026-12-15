package br.edu.ifpe.reservas.servico;

import br.edu.ifpe.reservas.excecao.ConflitoDeHorarioException;
import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.AreaEsportiva;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.ResumoOcupacao;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class GerenciadorReservas {
    private HashMap<String, AreaEsportiva> areas;
    private ArrayList<Reserva> reservas;
    private int proximoNumero;

    public GerenciadorReservas() {
        areas = new HashMap<String, AreaEsportiva>();
        reservas = new ArrayList<Reserva>();
        proximoNumero = 1;
    }

    public void cadastrarArea(AreaEsportiva area) {
        if (area == null) throw new IllegalArgumentException("Área inválida.");
        if (areas.containsKey(area.getCodigo())) {
            throw new IllegalArgumentException("Já existe uma área com esse código.");
        }
        areas.put(area.getCodigo(), area);
    }

    public Reserva reservar(String codigo, String solicitante, LocalDate data,
                            LocalTime inicio, LocalTime fim, String finalidade, LocalDate hoje)
            throws RegraDeReservaException, ConflitoDeHorarioException {
        AreaEsportiva area = areas.get(codigo);
        if (area == null) throw new RegraDeReservaException("Área não cadastrada.");
        if (data == null || data.isBefore(hoje)) {
            throw new RegraDeReservaException("Não é permitido reservar em uma data passada.");
        }
        if (data.isBefore(hoje.plusDays(area.antecedenciaMinimaDias()))) {
            throw new RegraDeReservaException("Essa área exige antecedência mínima de "
                    + area.antecedenciaMinimaDias() + " dia(s).");
        }
        if (inicio == null || fim == null || !fim.isAfter(inicio)) {
            throw new RegraDeReservaException("O horário final deve ser depois do inicial.");
        }
        long duracao = Duration.between(inicio, fim).toMinutes();
        if (duracao > area.duracaoMaximaMinutos()) {
            throw new RegraDeReservaException("A duração máxima é de " + area.duracaoMaximaMinutos() + " minutos.");
        }
        int inicioMinutos = inicio.getHour() * 60 + inicio.getMinute();
        int fimMinutos = fim.getHour() * 60 + fim.getMinute();
        if (inicioMinutos < area.aberturaMinutos() || fimMinutos > area.fechamentoMinutos()) {
            throw new RegraDeReservaException("Funcionamento: "
                    + area.horario(area.aberturaMinutos()) + " às " + area.horario(area.fechamentoMinutos()) + ".");
        }

        Reserva nova;
        try {
            nova = new Reserva(proximoNumero, area, solicitante, data, inicio, fim, finalidade);
        } catch (IllegalArgumentException e) {
            throw new RegraDeReservaException(e.getMessage());
        }
        for (int i = 0; i < reservas.size(); i++) {
            if (nova.conflitaCom(reservas.get(i))) {
                throw new ConflitoDeHorarioException("Conflito com " + reservas.get(i));
            }
        }
        reservas.add(nova);
        proximoNumero++;
        return nova;
    }

    public boolean cancelar(int numero) {
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).getNumero() == numero) {
                reservas.remove(i);
                return true;
            }
        }
        return false;
    }

    // Sobrecarga: consulta apenas por data.
    public ArrayList<Reserva> consultarAgenda(LocalDate data) {
        ArrayList<Reserva> resultado = new ArrayList<Reserva>();
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).getData().equals(data)) resultado.add(reservas.get(i));
        }
        return resultado;
    }

    // Sobrecarga: consulta por data e código da área.
    public ArrayList<Reserva> consultarAgenda(LocalDate data, String codigoArea) {
        ArrayList<Reserva> resultado = new ArrayList<Reserva>();
        for (int i = 0; i < reservas.size(); i++) {
            Reserva reserva = reservas.get(i);
            if (reserva.getData().equals(data) && reserva.getCodigoArea().equals(codigoArea)) {
                resultado.add(reserva);
            }
        }
        return resultado;
    }

    public ArrayList<AreaEsportiva> listarAreas() {
        return new ArrayList<AreaEsportiva>(areas.values());
    }

    public AreaEsportiva buscarArea(String codigo) { return areas.get(codigo); }

    public ArrayList<Reserva> listarReservas() {
        return new ArrayList<Reserva>(reservas);
    }

    public HashSet<String> solicitantesDistintos() {
        HashSet<String> nomes = new HashSet<String>();
        for (int i = 0; i < reservas.size(); i++) nomes.add(reservas.get(i).getSolicitante());
        return nomes;
    }

    public HashMap<String, Double> totalHorasPorArea() {
        HashMap<String, Double> totais = new HashMap<String, Double>();
        for (AreaEsportiva area : areas.values()) totais.put(area.getCodigo(), 0.0);
        for (int i = 0; i < reservas.size(); i++) {
            Reserva reserva = reservas.get(i);
            double horas = reserva.duracaoMinutos() / 60.0;
            double atual = totais.get(reserva.getCodigoArea());
            totais.put(reserva.getCodigoArea(), atual + horas);
        }
        return totais;
    }

    public ArrayList<ResumoOcupacao> relatorioOcupacao() {
        ArrayList<ResumoOcupacao> resultado = new ArrayList<ResumoOcupacao>();
        HashMap<String, Double> horas = totalHorasPorArea();
        for (AreaEsportiva area : areas.values()) {
            int quantidade = 0;
            for (int i = 0; i < reservas.size(); i++) {
                if (reservas.get(i).getCodigoArea().equals(area.getCodigo())) quantidade++;
            }
            resultado.add(new ResumoOcupacao(area.getCodigo(), area.getNome(),
                    horas.get(area.getCodigo()), quantidade));
        }
        return resultado;
    }

    public void carregarArea(AreaEsportiva area) {
        areas.put(area.getCodigo(), area);
    }

    public void carregarReserva(Reserva reserva) {
        reservas.add(reserva);
        if (reserva.getNumero() >= proximoNumero) proximoNumero = reserva.getNumero() + 1;
    }
}
