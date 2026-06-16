package com.petsync.telas;

import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

public class ClientesTela extends JFrame {

    private JPanel tabela;
    private JPanel listaPanel;
    private JTextField busca;

    public ClientesTela() {
        JPanel page = Navegacao.page(this, "Clientes e Pets", "Clientes e Pets", "Gerencie seus clientes e seus pets.");

        tabela = Navegacao.card();
        tabela.setBounds(28, 105, 944, 490);
        page.add(tabela);

        listaPanel = new JPanel(null);
        listaPanel.setBackground(java.awt.Color.WHITE);
        listaPanel.setPreferredSize(new java.awt.Dimension(900, 620));

        JScrollPane scroll = new JScrollPane(listaPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(java.awt.Color.WHITE);
        scroll.setBounds(0, 100, 944, 330);
        tabela.add(scroll);

        busca = Navegacao.campo("Buscar cliente ou pet...");
        busca.setBounds(20, 28, 430, 36);
        busca.addActionListener(e -> aplicarBusca());

        desenharLista(filtrarClientes());
    }

    private void desenharLista(List<AppDados.Cliente> lista) {
        listaPanel.removeAll();

        tabela.add(busca);

        JButton pesquisar = Navegacao.botaoPrimario("Buscar");
        pesquisar.setBounds(465, 28, 80, 36);
        pesquisar.addActionListener(e -> aplicarBusca());
        tabela.add(pesquisar);

        JButton limpar = Navegacao.botaoSecundario("Limpar");
        limpar.setBounds(555, 28, 80, 36);
        limpar.addActionListener(e -> limparBusca());
        tabela.add(limpar);

        cabecalho(listaPanel);

        int y = 24;
        for (AppDados.Cliente cliente : lista) {
            linha(listaPanel, cliente, y);
            y += 54;
        }

        if (lista.isEmpty()) {
            JLabel vazio = Navegacao.label("Nenhum cliente ou pet encontrado.", 13, Font.BOLD, Navegacao.TEXTO_SUAVE);
            vazio.setBounds(320, 120, 300, 24);
            listaPanel.add(vazio);
        }

        JLabel total = Navegacao.label(lista.size() + " resultado(s)", 12, Font.BOLD, Navegacao.TEXTO_SUAVE);
        total.setBounds(20, 445, 160, 22);
        tabela.add(total);

        JButton novo = Navegacao.botaoPrimario("+ Novo Cliente");
        novo.setBounds(740, 440, 170, 34);
        novo.addActionListener(e -> Navegacao.abrir(this, new NovoClienteTela()));
        tabela.add(novo);

        listaPanel.setPreferredSize(new java.awt.Dimension(900, Math.max(180, lista.size() * 54 + 60)));
        listaPanel.revalidate();
        listaPanel.repaint();
        tabela.revalidate();
        tabela.repaint();
    }

    private void aplicarBusca() {
        desenharLista(filtrarClientes());
    }

    private void limparBusca() {
        busca.setText("");
        desenharLista(filtrarClientes());
    }

    private List<AppDados.Cliente> filtrarClientes() {
        List<AppDados.Cliente> filtrados = new ArrayList<>();
        String termo = limparTexto(busca.getText());
        boolean buscaVazia = termo.isEmpty() || termo.equals("buscar cliente ou pet...");

        for (AppDados.Cliente cliente : AppDados.clientes) {
            boolean bateBusca = buscaVazia
                    || limparTexto(cliente.tutor).contains(termo)
                    || limparTexto(cliente.pet).contains(termo)
                    || limparTexto(cliente.raca).contains(termo)
                    || limparTexto(cliente.telefone).contains(termo)
                    || limparTexto(cliente.tipo).contains(termo);

            if (bateBusca) {
                filtrados.add(cliente);
            }
        }

        return filtrados;
    }

    private String limparTexto(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase();
    }

    private void cabecalho(JPanel tabela) {
        String[] colunas = {"Cliente", "Pet", "Contato", "Tipo", "Acoes"};
        int[] xs = {35, 250, 450, 640, 820};
        for (int i = 0; i < colunas.length; i++) {
            JLabel c = Navegacao.label(colunas[i], 11, Font.BOLD, Navegacao.TEXTO);
            c.setBounds(xs[i], 0, 120, 20);
            tabela.add(c);
        }
    }

    private void linha(JPanel tabela, AppDados.Cliente c, int y) {
        tabela.add(text(c.tutor, 35, y, 180));
        tabela.add(text(c.pet, 250, y, 130));
        tabela.add(text(c.telefone, 450, y, 140));
        tabela.add(text("Plano".equals(c.tipo) ? "Plano mensal" : "Avulso", 640, y, 120));

        JButton editar = Navegacao.botaoSecundario("Editar");
        editar.setBounds(795, y - 8, 65, 30);
        editar.addActionListener(e -> Navegacao.abrir(this, new NovoClienteTela(c)));
        tabela.add(editar);

        JButton excluir = Navegacao.botaoSecundario("Excluir");
        excluir.setBounds(868, y - 8, 65, 30);
        excluir.addActionListener(e -> excluirCliente(c));
        tabela.add(excluir);
    }

    private JLabel text(String texto, int x, int y, int w) {
        JLabel label = Navegacao.label(texto, 11, Font.BOLD, Navegacao.TEXTO);
        label.setBounds(x, y, w, 18);
        return label;
    }

    private void excluirCliente(AppDados.Cliente cliente) {
        int opcao = JOptionPane.showConfirmDialog(
                this,
                "Deseja excluir o cliente " + cliente.tutor + " e seus registros relacionados?",
                "Confirmar exclusao",
                JOptionPane.YES_NO_OPTION
        );

        if (opcao == JOptionPane.YES_OPTION) {
            AppDados.excluirCliente(cliente);
            Navegacao.abrir(this, new ClientesTela());
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new ClientesTela().setVisible(true));
    }
}
