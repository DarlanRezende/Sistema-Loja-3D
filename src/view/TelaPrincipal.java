package view;

import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        setTitle("Sistema de Precificação e Encomendas 3D");
        setSize(1080, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Instancia os painéis modulares
        PainelProducao painelProducao = new PainelProducao();
        PainelClientes painelClientes = new PainelClientes(painelProducao::atualizarTabela);
        PainelOrcamento painelOrcamento = new PainelOrcamento(() -> {
            painelProducao.atualizarTabela();
            painelClientes.atualizarTabela("");
        });

        // Monta as abas
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("1. Novo Orçamento & Pedido", painelOrcamento);
        abas.addTab("2. Painel de Produção", painelProducao);
        abas.addTab("3. Clientes Cadastrados", painelClientes);

        // Botão de Tema no canto direito da barra de abas
        JPanel painelTrailing = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        painelTrailing.setOpaque(false);

        boolean escuro = EstiloUI.isTemaEscuro();
        JButton btnTema = new JButton(
                escuro ? "Modo Claro" : "Modo Escuro",
                escuro ? EstiloUI.criarIconeSol() : EstiloUI.criarIconeLua()
        );
        btnTema.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnTema.putClientProperty("FlatLaf.style", "arc: 8; borderWidth: 0");
        btnTema.addActionListener(e -> EstiloUI.alternarTema(btnTema));

        painelTrailing.add(btnTema);
        abas.putClientProperty("JTabbedPane.trailingComponent", painelTrailing);

        add(abas);
    }

    public static void main(String[] args) {
        EstiloUI.aplicarTemaSalvo();
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));

        setTitle("Sistema de Precificação e Encomendas 3D - v" + util.Atualizador.VERSAO_ATUAL);
        setVisible(true);
        util.Atualizador.verificarEmSegundoPlano(this);

    }
}