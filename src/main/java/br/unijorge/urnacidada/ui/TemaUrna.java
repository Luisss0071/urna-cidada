package br.unijorge.urnacidada.ui;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.net.URL;

public final class TemaUrna {

    public static final Color FUNDO_GERAL = new Color(241, 244, 249);
    public static final Color CABECALHO_AZUL = new Color(18, 43, 73);
    public static final Color DESTAQUE_DOURADO = new Color(212, 160, 23);
    public static final Color CARD_BRANCO = Color.WHITE;
    public static final Color BORDA_SUAVE = new Color(215, 222, 232);

    public static final Color CORPO_URNA = new Color(226, 224, 216);
    public static final Color TELA_URNA = new Color(248, 250, 252);
    public static final Color PAINEL_TECLADO = new Color(42, 45, 50);
    public static final Color TECLA_NUMERO = new Color(28, 30, 34);
    public static final Color TECLA_BRANCO = Color.WHITE;
    public static final Color TECLA_CORRIGE = new Color(230, 108, 34);
    public static final Color TECLA_CONFIRMA = new Color(34, 153, 84);

    public static final Color TEXTO_ESCURO = new Color(28, 35, 45);
    public static final Color TEXTO_SUAVE = new Color(95, 108, 123);

    public static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONTE_CORPO = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONTE_CORPO_NEGRITO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONTE_DIGITO = new Font("Monospaced", Font.BOLD, 30);

    private TemaUrna() {
    }

    public static Border bordaCard(int padding) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_SUAVE, 1, true),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)
        );
    }

    public static JLabel rotulo(String texto, Font fonte, Color cor) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(fonte);
        lbl.setForeground(cor);
        return lbl;
    }

    public static JButton botaoAcao(String texto, Color fundo, Color textoCor) {
        JButton btn = new JButton(texto);
        btn.setFont(FONTE_CORPO_NEGRITO);
        btn.setBackground(fundo);
        btn.setForeground(textoCor);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        return btn;
    }

    public static JPanel criarCabecalhoTela(String tituloTexto, Runnable aoVoltar, Component... extrasDireita) {
        JPanel topo = new JPanel(new BorderLayout(12, 12));
        topo.setOpaque(false);
        topo.add(rotulo(tituloTexto, FONTE_TITULO, CABECALHO_AZUL), BorderLayout.WEST);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.setOpaque(false);
        for (Component extra : extrasDireita) {
            direita.add(extra);
        }
        JButton btnVoltar = botaoAcao("← Voltar ao Início", CABECALHO_AZUL, Color.WHITE);
        btnVoltar.addActionListener(e -> aoVoltar.run());
        direita.add(btnVoltar);

        topo.add(direita, BorderLayout.EAST);
        return topo;
    }

    public static JScrollPane envolverEmScroll(Component conteudo) {
        JScrollPane scroll = new JScrollPane(conteudo);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(FUNDO_GERAL);
        return scroll;
    }

    public static JTable criarTabelaSomenteLeitura(String[] colunas) {
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabela = new JTable(modelo);
        tabela.setFont(FONTE_CORPO);
        tabela.setRowHeight(26);
        tabela.getTableHeader().setFont(FONTE_CORPO_NEGRITO);
        tabela.getTableHeader().setBackground(CABECALHO_AZUL);
        tabela.getTableHeader().setForeground(Color.WHITE);
        return tabela;
    }

    public static void registrarAtalho(JComponent alvo, int keyCode, String nomeAcao, Runnable acao) {
        alvo.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), nomeAcao);
        alvo.getActionMap().put(nomeAcao, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acao.run();
            }
        });
    }

    public static ImageIcon carregarFoto(String caminhoResource, int largura, int altura) {
        if (caminhoResource == null || caminhoResource.isBlank()) {
            return null;
        }
        String caminho = caminhoResource.startsWith("/") ? caminhoResource : "/" + caminhoResource;
        URL url = TemaUrna.class.getResource(caminho);
        if (url == null) {
            return null;
        }
        ImageIcon original = new ImageIcon(url);
        if (original.getIconWidth() <= 0) {
            return null;
        }
        return new ImageIcon(original.getImage().getScaledInstance(largura, altura, Image.SCALE_SMOOTH));
    }
}