package br.edu.ifpe.reservas.app;

import br.edu.ifpe.reservas.excecao.ConflitoDeHorarioException;
import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.AreaEsportiva;
import br.edu.ifpe.reservas.modelo.CampoDeFutebol;
import br.edu.ifpe.reservas.modelo.Quadra;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.ResumoOcupacao;
import br.edu.ifpe.reservas.modelo.SalaDeGinastica;
import br.edu.ifpe.reservas.persistencia.RepositorioCsv;
import br.edu.ifpe.reservas.servico.GerenciadorReservas;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

public class App {
    private static Scanner teclado = new Scanner(System.in);
    private static DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        GerenciadorReservas gerenciador = new GerenciadorReservas();
        RepositorioCsv repositorio = new RepositorioCsv();
        try {
            repositorio.carregar(gerenciador);
        } catch (IOException e) {
            System.out.println("Não foi possível carregar os dados: " + e.getMessage());
        }
        if (gerenciador.listarAreas().isEmpty()) cadastrarExemplos(gerenciador);

        boolean executando = true;
        while (executando) {
            mostrarMenu();
            String opcao = lerTexto("Opção: ");
            try {
                switch (opcao) {
                    case "1": cadastrarArea(gerenciador); break;
                    case "2": realizarReserva(gerenciador); break;
                    case "3": cancelarReserva(gerenciador); break;
                    case "4": consultarAgenda(gerenciador); break;
                    case "5": consultarHoras(gerenciador); break;
                    case "6": consultarSolicitantes(gerenciador); break;
                    case "7": listarAreas(gerenciador); break;
                    case "0":
                        repositorio.salvar(gerenciador);
                        System.out.println("Dados salvos. Até logo!");
                        executando = false;
                        break;
                    default: System.out.println("Opção inválida.");
                }
            } catch (RegraDeReservaException e) {
                System.out.println("Regra não atendida: " + e.getMessage());
            } catch (ConflitoDeHorarioException e) {
                System.out.println("Conflito de horário: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Entrada inválida: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Erro ao salvar: " + e.getMessage());
            }
            if (executando) {
                System.out.println("\nPressione ENTER para continuar.");
                teclado.nextLine();
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n===== SISTEMA DE RESERVAS - ÁREAS ESPORTIVAS =====");
        System.out.println("1. Cadastrar área esportiva");
        System.out.println("2. Realizar reserva");
        System.out.println("3. Cancelar reserva");
        System.out.println("4. Consultar agenda de um dia");
        System.out.println("5. Total de horas por área");
        System.out.println("6. Quantidade de solicitantes diferentes");
        System.out.println("7. Listar áreas");
        System.out.println("0. Salvar e sair");
    }

    private static void cadastrarExemplos(GerenciadorReservas g) {
        g.cadastrarArea(new Quadra("QD01", "Quadra Poliesportiva", 30));
        g.cadastrarArea(new CampoDeFutebol("CF01", "Campo de Futebol", 40));
        g.cadastrarArea(new SalaDeGinastica("SG01", "Sala de Ginástica", 20));
    }

    private static void cadastrarArea(GerenciadorReservas g) {
        System.out.println("1-Quadra | 2-Campo de Futebol | 3-Sala de Ginástica");
        String tipo = lerTexto("Tipo: ");
        String codigo = lerTexto("Código: ").toUpperCase();
        String nome = lerTexto("Nome: ");
        int capacidade = lerInteiro("Capacidade: ");
        AreaEsportiva area;
        switch (tipo) {
            case "1": area = new Quadra(codigo, nome, capacidade); break;
            case "2": area = new CampoDeFutebol(codigo, nome, capacidade); break;
            case "3": area = new SalaDeGinastica(codigo, nome, capacidade); break;
            default: throw new IllegalArgumentException("Tipo de área inválido.");
        }
        g.cadastrarArea(area);
        System.out.println("Área cadastrada: " + area);
    }

    private static void realizarReserva(GerenciadorReservas g)
            throws RegraDeReservaException, ConflitoDeHorarioException {
        listarAreas(g);
        String codigo = lerTexto("Código da área: ").toUpperCase();
        String solicitante = lerTexto("Solicitante: ");
        LocalDate data = lerData("Data (dd/MM/aaaa): ");
        LocalTime inicio = lerHora("Início (HH:mm): ");
        LocalTime fim = lerHora("Fim (HH:mm): ");
        String finalidade = lerTexto("Finalidade: ");
        Reserva reserva = g.reservar(codigo, solicitante, data, inicio, fim, finalidade, LocalDate.now());
        System.out.println("Reserva confirmada: " + reserva);
    }

    private static void cancelarReserva(GerenciadorReservas g) {
        int numero = lerInteiro("Número da reserva: ");
        if (g.cancelar(numero)) System.out.println("Reserva cancelada.");
        else System.out.println("Reserva não encontrada.");
    }

    private static void consultarAgenda(GerenciadorReservas g) {
        LocalDate data = lerData("Data da agenda (dd/MM/aaaa): ");
        ArrayList<Reserva> lista = g.consultarAgenda(data);
        System.out.println("Agenda de " + data.format(formatoData) + ":");
        if (lista.isEmpty()) System.out.println("Nenhuma reserva nessa data.");
        for (int i = 0; i < lista.size(); i++) System.out.println(lista.get(i));
    }

    private static void consultarHoras(GerenciadorReservas g) {
        ArrayList<ResumoOcupacao> relatorio = g.relatorioOcupacao();
        HashMap<String, Double> totais = g.totalHorasPorArea();
        for (int i = 0; i < relatorio.size(); i++) {
            ResumoOcupacao resumo = relatorio.get(i);
            System.out.printf("%s - %s: %.2f hora(s), %d reserva(s)%n",
                    resumo.codigoArea(), resumo.nomeArea(), totais.get(resumo.codigoArea()),
                    resumo.quantidadeReservas());
        }
    }

    private static void consultarSolicitantes(GerenciadorReservas g) {
        HashSet<String> nomes = g.solicitantesDistintos();
        System.out.println("Quantidade de solicitantes diferentes: " + nomes.size());
        for (String nome : nomes) System.out.println(nome);
    }

    private static void listarAreas(GerenciadorReservas g) {
        ArrayList<AreaEsportiva> lista = g.listarAreas();
        System.out.println("Áreas cadastradas:");
        if (lista.isEmpty()) System.out.println("Nenhuma área cadastrada.");
        for (int i = 0; i < lista.size(); i++) System.out.println(lista.get(i));
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return teclado.nextLine().trim();
    }

    private static int lerInteiro(String mensagem) {
        try {
            return Integer.parseInt(lerTexto(mensagem));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Digite um número inteiro.");
        }
    }

    private static LocalDate lerData(String mensagem) {
        try {
            return LocalDate.parse(lerTexto(mensagem), formatoData);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Data inválida. Use uma data real no formato dd/MM/aaaa.");
        }
    }

    private static LocalTime lerHora(String mensagem) {
        try {
            return LocalTime.parse(lerTexto(mensagem), DateTimeFormatter.ofPattern("HH:mm"));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Horário inválido. Use HH:mm.");
        }
    }
}
