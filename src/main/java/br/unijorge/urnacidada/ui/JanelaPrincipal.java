package br.unijorge.urnacidada.ui;

import br.unijorge.urnacidada.contrato.ApuracaoFacade;
import br.unijorge.urnacidada.contrato.CatalogoFacade;
import br.unijorge.urnacidada.contrato.UrnaFacade;
import br.unijorge.urnacidada.dominio.Cargo;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Supplier;

public class JanelaPrincipal extends JFrame {

    private static final String TELA_INICIO = "INICIO";
    private static final String TELA_CATALOGO = "CATALOGO";
    private static final String TELA_URNA = "URNA";
    private static final String TELA_APURACAO = "APURACAO";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel containerTelas = new JPanel(cardLayout);

    private final PainelCatalogo painelCatalogo;
    private final PainelUrna painelUrna;
    private final PainelApuracao painelApuracao;

    public JanelaPrincipal(CatalogoFacade catalogoFacade,
                           ApuracaoFacade apuracaoFacade,
                           Supplier<UrnaFacade> fabricaUrna,
                           String sessaoId,
                           List<Cargo> cargos) {
        super("Urna Cidadã — Simulador Eleitoral Interativo (UNIJORGE)");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1340, 820);
        setMinimumSize(new Dimension(1220, 760));
        setLocationRelativeTo(null);

        JPanel telaInicio = criarTelaInicial(sessaoId);

        painelCatalogo = new PainelCatalogo(
                catalogoFacade,
                cargos,
                () -> mostrarTela(TELA_INICIO)
        );

        painelApuracao = new PainelApuracao(
                apuracaoFacade,
                sessaoId,
                cargos,
                () -> mostrarTela(TELA_INICIO)
        );

        painelUrna = new PainelUrna(
                fabricaUrna,
                () -> mostrarTela(TELA_INICIO),
                () -> {
                    painelApuracao.atualizarResultados();
                    mostrarTela(TELA_APURACAO);
                }
        );

        containerTelas.add(telaInicio, TELA_INICIO);
        containerTelas.add(painelCatalogo, TELA_CATALOGO);
        containerTelas.add(painelUrna, TELA_URNA);
        containerTelas.add(painelApuracao, TELA_APURACAO);

        add(containerTelas);
        mostrarTela(TELA_INICIO);
    }

    private record CardReferencia(JPanel painel, JLabel titulo, JLabel descricao, String textoDescricao, JButton botao) {
    }

    private JPanel criarTelaInicial(String sessaoId) {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(TemaUrna.FUNDO_GERAL);

        // Banner superior (mantido intacto)
        JPanel banner = new JPanel();
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBackground(TemaUrna.CABECALHO_AZUL);
        banner.setBorder(BorderFactory.createEmptyBorder(34, 40, 34, 40));

        JLabel titulo = new JLabel("URNA CIDADÃ");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 34));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Plataforma Educacional de Educação Política, Consulta de Propostas e Votação Simulada");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitulo.setForeground(new Color(210, 222, 238));
        subtitulo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel badgeSessao = new JLabel("Conectado ao Cloud Firestore  •  Sessão Eleitoral: " + sessaoId);
        badgeSessao.setFont(new Font("SansSerif", Font.BOLD, 13));
        badgeSessao.setForeground(TemaUrna.DESTAQUE_DOURADO);
        badgeSessao.setAlignmentX(CENTER_ALIGNMENT);

        banner.add(titulo);
        banner.add(Box.createVerticalStrut(8));
        banner.add(subtitulo);
        banner.add(Box.createVerticalStrut(14));
        banner.add(badgeSessao);
        raiz.add(banner, BorderLayout.NORTH);

        // Grade dos 3 cartões
        JPanel gradeCards = new JPanel(new GridLayout(1, 3, 24, 0));
        gradeCards.setOpaque(false);

        CardReferencia card1 = criarCartaoMenu(
                "1. Conhecer Candidatos",
                "Consulte a foto oficial, partido e o plano de ação detalhado de cada candidato antes de votar.",
                "Abrir Catálogo",
                TemaUrna.CABECALHO_AZUL,
                Color.WHITE,
                () -> {
                    painelCatalogo.recarregar();
                    mostrarTela(TELA_CATALOGO);
                }
        );

        CardReferencia card2 = criarCartaoMenu(
                "2. Iniciar Votação",
                "Acesse a cabine eletrônica simulada para votar para Deputado Federal e Presidente com registro em nuvem.",
                "Entrar na Urna",
                TemaUrna.TECLA_CONFIRMA,
                Color.WHITE,
                () -> {
                    painelUrna.iniciarNovaVotacao();
                    mostrarTela(TELA_URNA);
                }
        );

        CardReferencia card3 = criarCartaoMenu(
                "3. Boletim de Urna",
                "Acompanhe a apuração oficial em tempo real com votos válidos, brancos, nulos e totalização por partido.",
                "Ver Apuração",
                TemaUrna.DESTAQUE_DOURADO,
                Color.BLACK,
                () -> {
                    painelApuracao.atualizarResultados();
                    mostrarTela(TELA_APURACAO);
                }
        );

        gradeCards.add(card1.painel());
        gradeCards.add(card2.painel());
        gradeCards.add(card3.painel());

        // Wrapper centraliza os cartões sem deixar buraco vertical em tela cheia
        JPanel centroWrapper = new JPanel(new java.awt.GridBagLayout());
        centroWrapper.setBackground(TemaUrna.FUNDO_GERAL);
        centroWrapper.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        centroWrapper.add(gradeCards, gbc);
        raiz.add(centroWrapper, BorderLayout.CENTER);

        // Rodapé (mantido intacto)
        JLabel rodape = new JLabel("Projeto Acadêmico UNIJORGE • Engenharia de Software / POO em Java 21", SwingConstants.CENTER);
        rodape.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rodape.setForeground(TemaUrna.TEXTO_SUAVE);
        rodape.setBorder(BorderFactory.createEmptyBorder(8, 0, 22, 0));
        raiz.add(rodape, BorderLayout.SOUTH);

        // Aumenta em 20% apenas título, descrição e botão dos cartões quando maximizado
        java.util.List<CardReferencia> cards = java.util.List.of(card1, card2, card3);
        Runnable ajustarEscalaCards = () -> {
            boolean telaCheia = raiz.getWidth() >= 1500;
            int tamTitulo = telaCheia ? 26 : 22;
            int tamDesc = telaCheia ? 19 : 16;
            int larguraHtml = telaCheia ? 330 : 250;
            int tamBotao = telaCheia ? 17 : 14;
            int padVerticalBotao = telaCheia ? 14 : 10;

            gradeCards.setPreferredSize(new Dimension(980, telaCheia ? 320 : 275));

            for (CardReferencia c : cards) {
                c.titulo().setFont(new Font("SansSerif", Font.BOLD, tamTitulo));
                c.descricao().setFont(new Font("SansSerif", Font.PLAIN, tamDesc));
                c.descricao().setText("<html><div style='width: " + larguraHtml + "px; text-align: center;'>" + c.textoDescricao() + "</div></html>");
                c.botao().setFont(new Font("SansSerif", Font.BOLD, tamBotao));
                c.botao().setBorder(BorderFactory.createEmptyBorder(padVerticalBotao, 22, padVerticalBotao, 22));
            }
            centroWrapper.revalidate();
            centroWrapper.repaint();
        };

        ajustarEscalaCards.run();
        raiz.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                ajustarEscalaCards.run();
            }
        });

        return raiz;
    }

    private CardReferencia criarCartaoMenu(String titulo,
                                           String descricao,
                                           String textoBotao,
                                           Color corBotao,
                                           Color corTextoBotao,
                                           Runnable acao) {
        JPanel card = new JPanel(new BorderLayout(12, 18));
        card.setBackground(TemaUrna.CARD_BRANCO);
        card.setBorder(TemaUrna.bordaCard(24));

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(TemaUrna.CABECALHO_AZUL);

        JLabel lblDesc = new JLabel("<html><div style='width: 250px; text-align: center;'>" + descricao + "</div></html>", SwingConstants.CENTER);
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblDesc.setForeground(TemaUrna.TEXTO_SUAVE);
        lblDesc.setVerticalAlignment(SwingConstants.CENTER);

        JButton btn = TemaUrna.botaoAcao(textoBotao, corBotao, corTextoBotao);
        btn.addActionListener(e -> acao.run());

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblDesc, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return new CardReferencia(card, lblTitulo, lblDesc, descricao, btn);
    }

    private void mostrarTela(String nomeTela) {
        cardLayout.show(containerTelas, nomeTela);
    }
}