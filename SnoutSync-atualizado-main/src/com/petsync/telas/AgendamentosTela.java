package com.petsync.telas;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

public class AgendamentosTela extends JFrame {

    private JPanel tabela;
    private JPanel listaPanel;
    private JTextField busca;
    private JTextField data;
    private JComboBox<String> filtro;
    private final String statusInicial;

    public AgendamentosTela() {
        this(null);
    }

    public AgendamentosTela(String statusInicial) {
        this.statusInicial = statusInicial;
        construir();
    }

    private void construir() {
        JPanel page = Navegacao.page(this, "Agendamentos", "Agendamentos", "Gerencie todos os agendamentos.");

        tabela = Navegacao.card();
        tabela.setBounds(28, 105, 944, 490);
        page.add(tabela);

        listaPanel = new JPanel(null);
        listaPanel.setBackground(Color.WHITE);
        listaPanel.setPreferredSize(new java.awt.Dimension(900, 620));

        JScrollPane scroll = new JScrollPane(listaPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBounds(0, 100, 944, 285);
        tabela.add(scroll);

        data = Navegacao.campo(AppDados.dataHoje());
        data.setBounds(20, 28, 160, 36);
        tabela.add(data);

        filtro = new JComboBox<>(new String[]{"Todos os status", "Confirmado", "Pendente", "Cancelado"});
        filtro.setBounds(385, 28, 190, 36);
        if (statusInicial != null && !statusInicial.trim().isEmpty()) {
            filtro.setSelectedItem(statusInicial);
        }
        tabela.add(filtro);

        busca = Navegacao.campo("Buscar agendamento...");
        busca.setBounds(610, 28, 255, 36);
        tabela.add(busca);

        JButton pesquisar = Navegacao.botaoPrimario("Filtrar");
        pesquisar.setBounds(875, 28, 60, 36);
        pesquisar.addActionListener(e -> aplicarFiltros());
        tabela.add(pesquisar);

        filtro.addActionListener(e -> aplicarFiltros());
        busca.addActionListener(e -> aplicarFiltros());
        data.addActionListener(e -> aplicarFiltros());

        desenharLista(filtrarAgendamentos());
    }

    private void desenharLista(List<AppDados.Agendamento> lista) {
        listaPanel.removeAll();

        tabela.add(data);
        tabela.add(filtro);
        tabela.add(busca);

        JButton pesquisar = Navegacao.botaoPrimario("Filtrar");
        pesquisar.setBounds(875, 28, 60, 36);
        pesquisar.addActionListener(e -> aplicarFiltros());
        tabela.add(pesquisar);

        cabecalho(listaPanel);

        int y = 24;
        for (AppDados.Agendamento agendamento : lista) {
            linha(listaPanel, agendamento, y);
            y += 56;
        }

        if (lista.isEmpty()) {
            JLabel vazio = Navegacao.label("Nenhum agendamento encontrado com esses filtros.", 13, Font.BOLD, Navegacao.TEXTO_SUAVE);
            vazio.setBounds(260, 120, 360, 24);
            listaPanel.add(vazio);
        }

        JLabel total = Navegacao.label(lista.size() + " resultado(s)", 12, Font.BOLD, Navegacao.TEXTO_SUAVE);
        total.setBounds(20, 445, 160, 22);
        tabela.add(total);

        JButton limpar = Navegacao.botaoSecundario("Limpar filtros");
        limpar.setBounds(780, 440, 130, 34);
        limpar.addActionListener(e -> limparFiltros());
        tabela.add(limpar);

        JButton novo = Navegacao.botaoPrimario("+ Novo Agendamento");
        novo.setBounds(720, 398, 190, 34);
        novo.addActionListener(e -> Navegacao.abrir(this, new NovoAgendamentoTela()));
        tabela.add(novo);

        listaPanel.setPreferredSize(new java.awt.Dimension(900, Math.max(180, lista.size() * 56 + 72)));
        listaPanel.revalidate();
        listaPanel.repaint();
        tabela.revalidate();
        tabela.repaint();
    }

    private void aplicarFiltros() {
        desenharLista(filtrarAgendamentos());
    }

    private void limparFiltros() {
        data.setText("");
        busca.setText("");
        filtro.setSelectedItem("Todos os status");
        desenharLista(filtrarAgendamentos());
    }

    private List<AppDados.Agendamento> filtrarAgendamentos() {
        List<AppDados.Agendamento> filtrados = new ArrayList<>();

        String textoBusca = limparTexto(busca.getText());
        String dataBusca = data.getText().trim();
        String statusBusca = filtro.getSelectedItem().toString();

        boolean buscaVazia = textoBusca.isEmpty() || textoBusca.equals("buscar agendamento...");
        boolean dataVazia = dataBusca.isEmpty() || dataBusca.equalsIgnoreCase("dd/mm/aaaa");
        boolean todosStatus = statusBusca.equals("Todos os status");

        for (AppDados.Agendamento agendamento : AppDados.agendamentos) {
            boolean bateTexto = buscaVazia
                    || limparTexto(agendamento.pet).contains(textoBusca)
                    || limparTexto(agendamento.cliente).contains(textoBusca)
                    || limparTexto(agendamento.servico).contains(textoBusca)
                    || limparTexto(agendamento.horario).contains(textoBusca);

            boolean bateData = dataVazia || agendamento.data.equals(dataBusca);
            boolean bateStatus = todosStatus || agendamento.status.equals(statusBusca);

            if (bateTexto && bateData && bateStatus) {
                filtrados.add(agendamento);
            }
        }

        return filtrados;
    }

    private String limparTexto(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase();
    }

    private void cabecalho(JPanel tabela) {
        String[] colunas = {"Horario", "Pet", "Servico", "Cliente", "Status", "Acoes"};
        int[] xs = {35, 150, 285, 460, 645, 820};
        for (int i = 0; i < colunas.length; i++) {
            JLabel c = Navegacao.label(colunas[i], 11, Font.BOLD, Navegacao.TEXTO);
            c.setBounds(xs[i], 0, 110, 20);
            tabela.add(c);
        }
    }

    private void linha(JPanel tabela, AppDados.Agendamento a, int y) {
        tabela.add(text(a.horario, 35, y, 70));
        JLabel avatar = Navegacao.circle(a.pet.substring(0, 1).toUpperCase(), 12, Color.WHITE, Navegacao.AZUL_2);
        avatar.setBounds(150, y - 8, 32, 32);
        tabela.add(avatar);
        tabela.add(text(a.pet, 190, y, 80));
        tabela.add(text(a.servico, 285, y, 130));
        tabela.add(text(a.cliente, 460, y, 130));
        JPanel status = status(a.status);
        status.setBounds(645, y - 4, 82, 24);
        tabela.add(status);

        JButton editar = Navegacao.botaoSecundario("Editar");
        editar.setBounds(795, y - 8, 65, 30);
        editar.addActionListener(e -> Navegacao.abrir(this, new NovoAgendamentoTela(a)));
        tabela.add(editar);

        JButton excluir = Navegacao.botaoSecundario("Excluir");
        excluir.setBounds(868, y - 8, 65, 30);
        excluir.addActionListener(e -> excluirAgendamento(a));
        tabela.add(excluir);
    }

    private JLabel text(String texto, int x, int y, int w) {
        JLabel label = Navegacao.label(texto, 11, Font.BOLD, Navegacao.TEXTO);
        label.setBounds(x, y, w, 18);
        return label;
    }

    private JPanel status(String status) {
        if ("Pendente".equals(status)) {
            return Navegacao.badge("Pendente", new Color(255, 240, 214), Navegacao.LARANJA);
        }
        if ("Cancelado".equals(status)) {
            return Navegacao.badge("Cancelado", new Color(255, 230, 225), Color.RED);
        }
        return Navegacao.badge("Confirmado", new Color(220, 248, 232), Navegacao.VERDE);
    }

    private void excluirAgendamento(AppDados.Agendamento agendamento) {
        int opcao = JOptionPane.showConfirmDialog(
                this,
                "Deseja excluir este agendamento?",
                "Confirmar exclusao",
                JOptionPane.YES_NO_OPTION
        );

        if (opcao == JOptionPane.YES_OPTION) {
            AppDados.excluirAgendamento(agendamento);
            Navegacao.abrir(this, new AgendamentosTela());
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new AgendamentosTela().setVisible(true));
    }
}
