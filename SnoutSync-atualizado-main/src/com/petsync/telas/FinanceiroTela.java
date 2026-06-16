package com.petsync.telas;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class FinanceiroTela extends JFrame {

    private JPanel tabela;
    private JPanel listaPanel;
    private JTextField busca;
    private JComboBox<String> categoria;

    public FinanceiroTela() {
        JPanel page = Navegacao.page(this, "Financeiro", "Financeiro", "Acompanhe receitas, despesas e relatorios.");

        JButton relatorio = Navegacao.botaoSecundario("Relatorio");
        relatorio.setBounds(730, 28, 105, 34);
        relatorio.addActionListener(e -> mostrarRelatorio());
        page.add(relatorio);

        int receitas = AppDados.faturamentoEstimado();
        int despesas = AppDados.despesasEstimadas();
        int lucro = AppDados.lucroEstimado();
        int aberto = AppDados.totalEmAberto();

        page.add(metric("Receitas (mes)", moeda(receitas), AppDados.servicosRealizados() + " servicos", Navegacao.VERDE, 28, 105,
                () -> editarParametrosFinanceiros("Editar Receitas")));
        page.add(metric("Despesas (mes)", moeda(despesas), "Estimativa operacional", Color.RED, 238, 105,
                () -> editarParametrosFinanceiros("Editar Despesas")));
        page.add(metric("Lucro (mes)", moeda(lucro), lucro >= 0 ? "Resultado positivo" : "Resultado negativo", lucro >= 0 ? Navegacao.VERDE : Color.RED, 448, 105,
                () -> editarParametrosFinanceiros("Editar Lucro")));
        page.add(metric("Total em aberto", moeda(aberto), AppDados.totalPorStatus("Pendente") + " pendentes", Navegacao.LARANJA, 658, 105,
                this::abrirPendentes));

        JPanel fluxo = Navegacao.card();
        fluxo.setBounds(28, 220, 500, 220);
        page.add(fluxo);
        JLabel ft = Navegacao.label("Fluxo de Caixa (mes)", 14, Font.BOLD, Navegacao.TEXTO);
        ft.setBounds(18, 18, 220, 22);
        fluxo.add(ft);
        for (int i = 0; i < 8; i++) {
            JPanel barra = new JPanel();
            barra.setBackground(Navegacao.VERDE);
            int alturaReceita = Math.max(18, (receitas / 20) % 95 + (i % 3) * 8);
            barra.setBounds(45 + i * 52, 185 - alturaReceita, 20, alturaReceita);
            fluxo.add(barra);

            JPanel despesa = new JPanel();
            despesa.setBackground(new Color(255, 111, 86));
            int alturaDespesa = Math.max(12, (despesas / 25) % 55 + (i % 2) * 5);
            despesa.setBounds(70 + i * 52, 185 - alturaDespesa, 12, alturaDespesa);
            fluxo.add(despesa);
        }

        JPanel categorias = Navegacao.card();
        categorias.setBounds(550, 220, 422, 220);
        page.add(categorias);
        JLabel ct = Navegacao.label("Categorias de Despesas", 14, Font.BOLD, Navegacao.TEXTO);
        ct.setBounds(18, 18, 260, 22);
        categorias.add(ct);
        JLabel donut = Navegacao.circle(percentualDespesas(receitas, despesas) + "%", 24, Navegacao.AZUL, Navegacao.AZUL_CLARO);
        donut.setBounds(45, 64, 112, 112);
        categorias.add(donut);
        categorias.add(info("Operacional", "45%", 190, 64, Navegacao.AZUL));
        categorias.add(info("Produtos", "30%", 190, 94, Navegacao.VERDE));
        categorias.add(info("Aluguel", "15%", 190, 124, Navegacao.LARANJA));
        categorias.add(info("Outros", "10%", 190, 154, Navegacao.TEXTO_SUAVE));

        tabela = Navegacao.card();
        tabela.setBounds(28, 465, 944, 210);
        page.add(tabela);

        listaPanel = new JPanel(null);
        listaPanel.setBackground(Color.WHITE);
        listaPanel.setPreferredSize(new java.awt.Dimension(900, 260));

        JScrollPane scroll = new JScrollPane(listaPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBounds(0, 100, 944, 108);
        tabela.add(scroll);

        busca = Navegacao.campo("Buscar lancamento...");
        busca.setBounds(640, 16, 230, 34);
        busca.addActionListener(e -> aplicarFiltros());

        categoria = new JComboBox<>(new String[]{"Todas as categorias", "Servicos", "Receitas", "Cancelados", "Em aberto"});
        categoria.setBounds(420, 16, 190, 34);
        categoria.addActionListener(e -> aplicarFiltros());

        desenharLancamentos(filtrarLancamentos());
    }

    private void desenharLancamentos(List<Lancamento> lancamentos) {
        listaPanel.removeAll();

        JLabel titulo = Navegacao.label("Lancamentos", 15, Font.BOLD, Navegacao.TEXTO);
        titulo.setBounds(18, 16, 160, 22);
        tabela.add(titulo);

        tabela.add(categoria);
        tabela.add(busca);

        JButton filtrar = Navegacao.botaoPrimario("Filtrar");
        filtrar.setBounds(880, 16, 55, 34);
        filtrar.addActionListener(e -> aplicarFiltros());
        tabela.add(filtrar);

        cabecalho(listaPanel);
        int y = 20;
        for (Lancamento lancamento : lancamentos) {
            linha(listaPanel, lancamento.data, lancamento.descricao, lancamento.categoria, lancamento.tipo, lancamento.valor, lancamento.status, y);
            y += 30;
        }

        if (lancamentos.isEmpty()) {
            JLabel vazio = Navegacao.label("Nenhum lancamento encontrado.", 12, Font.BOLD, Navegacao.TEXTO_SUAVE);
            vazio.setBounds(350, 35, 240, 20);
            listaPanel.add(vazio);
        }

        JLabel total = Navegacao.label(lancamentos.size() + " resultado(s)", 11, Font.BOLD, Navegacao.TEXTO_SUAVE);
        total.setBounds(18, 178, 140, 18);
        tabela.add(total);

        JButton limpar = Navegacao.botaoSecundario("Limpar");
        limpar.setBounds(850, 172, 80, 28);
        limpar.addActionListener(e -> limparFiltros());
        tabela.add(limpar);

        listaPanel.setPreferredSize(new java.awt.Dimension(900, Math.max(90, lancamentos.size() * 30 + 35)));
        listaPanel.revalidate();
        listaPanel.repaint();
        tabela.revalidate();
        tabela.repaint();
    }

    private void aplicarFiltros() {
        desenharLancamentos(filtrarLancamentos());
    }

    private void limparFiltros() {
        busca.setText("");
        categoria.setSelectedItem("Todas as categorias");
        desenharLancamentos(filtrarLancamentos());
    }

    private List<Lancamento> filtrarLancamentos() {
        List<Lancamento> resultado = new ArrayList<>();
        String termo = limparTexto(busca.getText());
        String filtroCategoria = categoria.getSelectedItem().toString();
        boolean buscaVazia = termo.isEmpty() || termo.equals("buscar lancamento...");

        for (Lancamento lancamento : montarLancamentos()) {
            boolean bateBusca = buscaVazia
                    || limparTexto(lancamento.data).contains(termo)
                    || limparTexto(lancamento.descricao).contains(termo)
                    || limparTexto(lancamento.categoria).contains(termo)
                    || limparTexto(lancamento.tipo).contains(termo)
                    || limparTexto(lancamento.valor).contains(termo)
                    || limparTexto(lancamento.status).contains(termo);

            boolean bateCategoria = filtroCategoria.equals("Todas as categorias")
                    || lancamento.categoria.equals(filtroCategoria)
                    || lancamento.tipo.equals(filtroCategoria)
                    || lancamento.status.equals(filtroCategoria.replace("Em aberto", "Aberto"));

            if (bateBusca && bateCategoria) {
                resultado.add(lancamento);
            }
        }

        return resultado;
    }

    private List<Lancamento> montarLancamentos() {
        List<Lancamento> lancamentos = new ArrayList<>();
        for (AppDados.Agendamento agendamento : AppDados.agendamentos) {
            boolean cancelado = "Cancelado".equals(agendamento.status);
            String status = "Pendente".equals(agendamento.status) ? "Aberto" : "Confirmado".equals(agendamento.status) ? "Pago" : "Cancelado";
            String tipo = cancelado ? "Cancelados" : "Receitas";
            int valor = cancelado ? 0 : AppDados.valorAgendamento(agendamento);

            lancamentos.add(new Lancamento(
                    agendamento.data,
                    agendamento.servico + " - " + agendamento.pet,
                    "Servicos",
                    tipo,
                    moeda(valor),
                    status
            ));
        }
        return lancamentos;
    }

    private String limparTexto(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase();
    }

    private JPanel metric(String titulo, String valor, String detalhe, Color cor, int x, int y, Runnable acao) {
        JPanel card = Navegacao.card();
        card.setBounds(x, y, 190, 88);
        card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tornarClicavel(card, acao);
        JLabel t = Navegacao.label(titulo, 11, Font.BOLD, Navegacao.TEXTO_SUAVE);
        t.setBounds(18, 16, 150, 18);
        card.add(t);
        JLabel v = Navegacao.label(valor, 17, Font.BOLD, Navegacao.TEXTO);
        v.setBounds(18, 38, 160, 24);
        card.add(v);
        JLabel d = Navegacao.label(detalhe, 10, Font.BOLD, cor);
        d.setBounds(18, 62, 160, 16);
        card.add(d);
        return card;
    }

    private void tornarClicavel(JPanel card, Runnable acao) {
        java.awt.event.MouseAdapter adapter = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                acao.run();
            }
        };
        card.addMouseListener(adapter);
        for (Component component : card.getComponents()) {
            component.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            component.addMouseListener(adapter);
        }
    }

    private JLabel info(String nome, String valor, int x, int y, Color cor) {
        JLabel label = Navegacao.label(nome + "    " + valor, 13, Font.BOLD, cor);
        label.setBounds(x, y, 210, 20);
        return label;
    }

    private void cabecalho(JPanel tabela) {
        String[] colunas = {"Data", "Descricao", "Categoria", "Tipo", "Valor", "Status"};
        int[] xs = {20, 135, 405, 570, 695, 815};
        for (int i = 0; i < colunas.length; i++) {
            JLabel c = Navegacao.label(colunas[i], 11, Font.BOLD, Navegacao.TEXTO);
            c.setBounds(xs[i], 0, 120, 18);
            tabela.add(c);
        }
    }

    private void linha(JPanel tabela, String data, String desc, String categoria, String tipo, String valor, String status, int y) {
        tabela.add(text(data, 20, y, 95));
        tabela.add(text(desc, 135, y, 230));
        tabela.add(text(categoria, 405, y, 115));
        tabela.add(text(tipo, 570, y, 100));
        tabela.add(text(valor, 695, y, 110));
        JPanel b = Navegacao.badge(status, new Color(220, 248, 232), Navegacao.VERDE);
        b.setBounds(815, y - 3, 82, 24);
        tabela.add(b);
    }

    private JLabel text(String texto, int x, int y, int w) {
        JLabel label = Navegacao.label(texto, 11, Font.BOLD, Navegacao.TEXTO);
        label.setBounds(x, y, w, 18);
        return label;
    }

    private String moeda(int valor) {
        return "R$ " + valor + ",00";
    }

    private int percentualDespesas(int receitas, int despesas) {
        if (receitas <= 0) {
            return 0;
        }
        return Math.min(99, (int) Math.round((despesas * 100.0) / receitas));
    }

    private void editarParametrosFinanceiros(String titulo) {
        JTextField plano = new JTextField(String.valueOf(AppDados.getValorPlanoMensal()));
        JTextField percentual = new JTextField(String.valueOf(AppDados.getPercentualDespesas()));
        JTextField minimo = new JTextField(String.valueOf(AppDados.getDespesaMinima()));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(Navegacao.label("Valor do plano mensal", 12, Font.BOLD, Navegacao.TEXTO));
        form.add(plano);
        form.add(Navegacao.label("Percentual de despesas", 12, Font.BOLD, Navegacao.TEXTO));
        form.add(percentual);
        form.add(Navegacao.label("Despesa minima", 12, Font.BOLD, Navegacao.TEXTO));
        form.add(minimo);

        int opcao = JOptionPane.showConfirmDialog(this, form, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            AppDados.setValorPlanoMensal(Integer.parseInt(plano.getText().trim()));
            AppDados.setPercentualDespesas(Integer.parseInt(percentual.getText().trim()));
            AppDados.setDespesaMinima(Integer.parseInt(minimo.getText().trim()));
            Navegacao.abrir(this, new FinanceiroTela());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Use apenas numeros inteiros nos campos financeiros.");
        }
    }

    private void abrirPendentes() {
        Navegacao.abrir(this, new AgendamentosTela("Pendente"));
    }

    private void mostrarRelatorio() {
        JTextArea area = new JTextArea(AppDados.relatorioFinanceiro());
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new java.awt.Dimension(560, 360));
        JOptionPane.showMessageDialog(this, scroll, "Relatorio Financeiro", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new FinanceiroTela().setVisible(true));
    }

    private static class Lancamento {
        String data;
        String descricao;
        String categoria;
        String tipo;
        String valor;
        String status;

        Lancamento(String data, String descricao, String categoria, String tipo, String valor, String status) {
            this.data = data;
            this.descricao = descricao;
            this.categoria = categoria;
            this.tipo = tipo;
            this.valor = valor;
            this.status = status;
        }
    }
}
