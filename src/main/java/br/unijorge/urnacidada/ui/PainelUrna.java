package br.unijorge.urnacidada.ui;

import br.unijorge.urnacidada.contrato.Aviso;
import br.unijorge.urnacidada.contrato.CandidatoDetalhe;
import br.unijorge.urnacidada.contrato.EstadoUrna;
import br.unijorge.urnacidada.contrato.PartidoDetalhe;
import br.unijorge.urnacidada.contrato.SituacaoUrna;
import br.unijorge.urnacidada.contrato.UrnaFacade;
import br.unijorge.urnacidada.dominio.TipoVoto;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.function.Supplier;

public class PainelUrna extends JPanel {

    private static final int LARGURA_FOTO = 310;
    private static final int ALTURA_FOTO = 355;
    private static final String MODO_VOTACAO = "VOTACAO";
    private static final String MODO_FIM = "FIM";

    private final Supplier<UrnaFacade> fabricaUrna;
    private final Runnable aoIrParaApuracao;
    private UrnaFacade urnaAtual;

    private final CardLayout layoutLcd = new CardLayout();
    private final JPanel painelLcd = new JPanel(layoutLcd);

    private final JLabel lblSeuVotoPara = TemaUrna.rotulo("SEU VOTO PARA", new Font("SansSerif", Font.BOLD, 16), TemaUrna.TEXTO_SUAVE);
    private final JLabel lblCargo = TemaUrna.rotulo("CARGO", new Font("SansSerif", Font.BOLD, 28), TemaUrna.TEXTO_ESCURO);
    private final JPanel painelCaixasDigitos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
    private final JLabel lblNomeCandidato = TemaUrna.rotulo(" ", new Font("SansSerif", Font.BOLD, 22), TemaUrna.TEXTO_ESCURO);
    private final JLabel lblPartido = TemaUrna.rotulo(" ", new Font("SansSerif", Font.PLAIN, 19), TemaUrna.TEXTO_ESCURO);
    private final JLabel lblAvisoCentral = TemaUrna.rotulo(" ", new Font("SansSerif", Font.BOLD, 28), new Color(185, 28, 28));
    private final JLabel lblFotoCandidato = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblRodapeInstrucoes = TemaUrna.rotulo(" ", new Font("SansSerif", Font.PLAIN, 15), TemaUrna.TEXTO_ESCURO);

    private final JButton btnBranco = criarTeclaEspecial("BRANCO", TemaUrna.TECLA_BRANCO);
    private final JButton btnCorrige = criarTeclaEspecial("CORRIGE", TemaUrna.TECLA_CORRIGE);
    private final JButton btnConfirma = criarTeclaEspecial("CONFIRMA", TemaUrna.TECLA_CONFIRMA);
    private final JButton btnNovoEleitor = TemaUrna.botaoAcao("Próximo Eleitor", TemaUrna.CABECALHO_AZUL, Color.WHITE);
    private final JButton btnVerApuracao = TemaUrna.botaoAcao("Ver Apuração", TemaUrna.DESTAQUE_DOURADO, Color.BLACK);

    public PainelUrna(Supplier<UrnaFacade> fabricaUrna, Runnable aoVoltar, Runnable aoIrParaApuracao) {
        this.fabricaUrna = fabricaUrna;
        this.aoIrParaApuracao = aoIrParaApuracao;

        setLayout(new BorderLayout(16, 16));
        setBackground(TemaUrna.FUNDO_GERAL);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        add(TemaUrna.criarCabecalhoTela("Cabine de Votação — Urna Cidadã", aoVoltar), BorderLayout.NORTH);
        add(montarGabineteUrna(), BorderLayout.CENTER);

        configurarEventos();
        iniciarNovaVotacao();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (urnaAtual != null) atualizarTela();
            }
        });
    }

    private Dimension calcularDimensaoFoto() {
        boolean telaCheia = getWidth() >= 1500;
        int largura = telaCheia ? (int) (LARGURA_FOTO * 1.20) : LARGURA_FOTO;
        int altura = telaCheia ? (int) (ALTURA_FOTO * 1.20) : ALTURA_FOTO;
        return new Dimension(largura, altura);
    }

    private JPanel montarGabineteUrna() {
        JPanel gabinete = new JPanel(new GridBagLayout());
        gabinete.setBackground(TemaUrna.CORPO_URNA);
        gabinete.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 176, 165), 2, true),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.61;
        gbc.insets = new Insets(0, 0, 0, 20);
        gabinete.add(montarTelaLcd(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.39;
        gbc.insets = new Insets(0, 0, 0, 0);
        gabinete.add(montarPainelDireito(), gbc);

        return gabinete;
    }

    private JPanel montarTelaLcd() {
        painelLcd.setBackground(TemaUrna.TELA_URNA);
        painelLcd.setBorder(BorderFactory.createLineBorder(new Color(140, 148, 158), 2));

        JPanel telaVotacao = new JPanel(new BorderLayout(12, 12));
        telaVotacao.setBackground(TemaUrna.TELA_URNA);
        telaVotacao.setBorder(BorderFactory.createEmptyBorder(22, 24, 16, 24));

        JPanel corpoPrincipal = new JPanel(new GridBagLayout());
        corpoPrincipal.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Coluna Esquerda: Cargo (X = 12px) -> Quadrados -> Nome e Partido (X + 50% = 18px)
        JPanel colunaDados = new JPanel();
        colunaDados.setLayout(new BoxLayout(colunaDados, BoxLayout.Y_AXIS));
        colunaDados.setOpaque(false);

        lblSeuVotoPara.setAlignmentX(LEFT_ALIGNMENT);
        lblCargo.setAlignmentX(LEFT_ALIGNMENT);

        painelCaixasDigitos.setOpaque(false);
        painelCaixasDigitos.setAlignmentX(LEFT_ALIGNMENT);
        painelCaixasDigitos.setMaximumSize(new Dimension(420, 82));

        lblNomeCandidato.setAlignmentX(LEFT_ALIGNMENT);
        lblPartido.setAlignmentX(LEFT_ALIGNMENT);
        lblAvisoCentral.setAlignmentX(LEFT_ALIGNMENT);

        colunaDados.add(lblSeuVotoPara);
        colunaDados.add(Box.createVerticalStrut(8));
        colunaDados.add(lblCargo);
        colunaDados.add(Box.createVerticalStrut(12));
        colunaDados.add(painelCaixasDigitos);
        colunaDados.add(Box.createVerticalStrut(18));
        colunaDados.add(lblNomeCandidato);
        colunaDados.add(Box.createVerticalStrut(10));
        colunaDados.add(lblPartido);
        colunaDados.add(Box.createVerticalStrut(20));
        colunaDados.add(lblAvisoCentral);
        colunaDados.add(Box.createVerticalGlue());

        gbc.gridx = 0;
        gbc.weightx = 0.50;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(0, 0, 0, 10);
        corpoPrincipal.add(colunaDados, gbc);

        // Coluna Direita: Imagem 50% maior (405x310) deslocada levemente para a esquerda
        JPanel containerFoto = new JPanel(new GridBagLayout());
        containerFoto.setOpaque(false);
        lblFotoCandidato.setPreferredSize(new Dimension(LARGURA_FOTO, ALTURA_FOTO));
        lblFotoCandidato.setMinimumSize(new Dimension(LARGURA_FOTO, ALTURA_FOTO));
        lblFotoCandidato.setMaximumSize(new Dimension(LARGURA_FOTO, ALTURA_FOTO));
        containerFoto.add(lblFotoCandidato);

        gbc.gridx = 1;
        gbc.weightx = 0.50;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(6, 0, 6, 60);
        corpoPrincipal.add(containerFoto, gbc);

        telaVotacao.add(corpoPrincipal, BorderLayout.CENTER);

        lblRodapeInstrucoes.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, Color.DARK_GRAY),
                BorderFactory.createEmptyBorder(10, 0, 0, 0)
        ));
        telaVotacao.add(lblRodapeInstrucoes, BorderLayout.SOUTH);

        JPanel telaFim = new JPanel(new GridBagLayout());
        telaFim.setBackground(TemaUrna.TELA_URNA);
        JLabel lblFim = new JLabel("FIM", SwingConstants.CENTER);
        lblFim.setFont(new Font("SansSerif", Font.BOLD, 145));
        lblFim.setForeground(TemaUrna.TEXTO_ESCURO);
        telaFim.add(lblFim);

        painelLcd.add(telaVotacao, MODO_VOTACAO);
        painelLcd.add(telaFim, MODO_FIM);
        return painelLcd;
    }

    private JPanel montarPainelDireito() {
        JPanel direita = new JPanel(new BorderLayout(10, 14));
        direita.setOpaque(false);

        JPanel placa = new JPanel(new GridLayout(2, 1));
        placa.setBackground(Color.WHITE);
        placa.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel lblJustica = TemaUrna.rotulo("JUSTIÇA ELEITORAL SIMULADA", new Font("SansSerif", Font.BOLD, 14), TemaUrna.CABECALHO_AZUL);
        lblJustica.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel lblUrna = TemaUrna.rotulo("URNA CIDADÃ • UNIJORGE", new Font("SansSerif", Font.PLAIN, 12), TemaUrna.TEXTO_SUAVE);
        lblUrna.setHorizontalAlignment(SwingConstants.CENTER);
        placa.add(lblJustica);
        placa.add(lblUrna);
        direita.add(placa, BorderLayout.NORTH);

        JPanel teclado = new JPanel(new BorderLayout(12, 14));
        teclado.setBackground(TemaUrna.PAINEL_TECLADO);
        teclado.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel grade = new JPanel(new GridLayout(4, 3, 12, 12));
        grade.setOpaque(false);
        for (int n = 1; n <= 9; n++) grade.add(criarTeclaNumerica(n));
        grade.add(new JLabel());
        grade.add(criarTeclaNumerica(0));
        grade.add(new JLabel());
        teclado.add(grade, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new GridLayout(1, 3, 10, 0));
        acoes.setOpaque(false);
        acoes.add(btnBranco);
        acoes.add(btnCorrige);
        acoes.add(btnConfirma);
        teclado.add(acoes, BorderLayout.SOUTH);
        direita.add(teclado, BorderLayout.CENTER);

        JPanel posVoto = new JPanel(new GridLayout(1, 2, 10, 0));
        posVoto.setOpaque(false);
        posVoto.add(btnNovoEleitor);
        posVoto.add(btnVerApuracao);
        direita.add(posVoto, BorderLayout.SOUTH);
        return direita;
    }

    private void configurarEventos() {
        btnBranco.addActionListener(e -> executar(() -> urnaAtual.branco()));
        btnCorrige.addActionListener(e -> executar(() -> urnaAtual.corrigir()));
        btnConfirma.addActionListener(e -> acaoConfirma());
        btnNovoEleitor.addActionListener(e -> iniciarNovaVotacao());
        btnVerApuracao.addActionListener(e -> aoIrParaApuracao.run());

        for (int n = 0; n <= 9; n++) {
            final int digito = n;
            TemaUrna.registrarAtalho(this, KeyEvent.VK_0 + n, "NUM_" + n, () -> executar(() -> urnaAtual.digitar(digito)));
            TemaUrna.registrarAtalho(this, KeyEvent.VK_NUMPAD0 + n, "PAD_" + n, () -> executar(() -> urnaAtual.digitar(digito)));
        }
        TemaUrna.registrarAtalho(this, KeyEvent.VK_ENTER, "CONFIRMA", this::acaoConfirma);
        TemaUrna.registrarAtalho(this, KeyEvent.VK_BACK_SPACE, "CORRIGE", () -> executar(() -> urnaAtual.corrigir()));
    }

    public void iniciarNovaVotacao() {
        urnaAtual = fabricaUrna.get();
        btnNovoEleitor.setVisible(false);
        btnVerApuracao.setVisible(false);
        atualizarTela();
        requestFocusInWindow();
    }

    private void executar(Runnable acaoUrna) {
        if (urnaAtual == null) return;
        SomUrna.tocarTecla();
        acaoUrna.run();
        atualizarTela();
    }

    private void acaoConfirma() {
        if (urnaAtual == null || !urnaAtual.estadoAtual().confirmaHabilitado()) return;
        try {
            urnaAtual.confirmar();
            if (urnaAtual.estadoAtual().situacao() == SituacaoUrna.FINALIZADA) {
                SomUrna.tocarFimVotacao();
            } else {
                SomUrna.tocarConfirmacaoIntermediaria();
            }
            atualizarTela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar voto no Firestore:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTela() {
        EstadoUrna estado = urnaAtual.estadoAtual();

        if (estado.situacao() == SituacaoUrna.FINALIZADA) {
            layoutLcd.show(painelLcd, MODO_FIM);
            btnBranco.setEnabled(false);
            btnCorrige.setEnabled(false);
            btnConfirma.setEnabled(false);
            btnNovoEleitor.setVisible(true);
            btnVerApuracao.setVisible(true);
            return;
        }

        layoutLcd.show(painelLcd, MODO_VOTACAO);
        lblNomeCandidato.setText(" ");
        lblPartido.setText(" ");
        lblAvisoCentral.setText(" ");
        lblFotoCandidato.setIcon(null);
        lblFotoCandidato.setBorder(null);

        lblCargo.setText(estado.nomesCargos().get(estado.indiceCargoAtual()).toUpperCase());
        desenharCaixasDigitos(estado);

        CandidatoDetalhe cand = estado.candidato();
        PartidoDetalhe part = estado.partido();

        if (estado.tipoPrevisto() == TipoVoto.BRANCO) {
            lblAvisoCentral.setForeground(TemaUrna.TEXTO_ESCURO);
            lblAvisoCentral.setText("VOTO EM BRANCO");
        } else if (estado.tipoPrevisto() == TipoVoto.NULO) {
            lblNomeCandidato.setText("NÚMERO ERRADO");
            lblAvisoCentral.setForeground(new Color(185, 28, 28));
            lblAvisoCentral.setText("VOTO NULO");
        } else if (cand != null) {
            lblNomeCandidato.setText("Nome: " + cand.nome());
            lblPartido.setText("Partido: " + cand.siglaPartido() + " - " + cand.nomePartido());

            Dimension dim = calcularDimensaoFoto();
            lblFotoCandidato.setPreferredSize(dim);
            lblFotoCandidato.setMinimumSize(dim);
            lblFotoCandidato.setMaximumSize(dim);

            ImageIcon foto = TemaUrna.carregarFoto(cand.fotoCaminho(), dim.width - 4, dim.height - 4);
            if (foto != null) {
                lblFotoCandidato.setIcon(foto);
                lblFotoCandidato.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            }
        } else if (estado.tipoPrevisto() == TipoVoto.LEGENDA && part != null) {
            lblPartido.setText("Partido: " + part.sigla() + " - " + part.nome());
            lblAvisoCentral.setForeground(TemaUrna.CABECALHO_AZUL);
            if (estado.aviso() == Aviso.CANDIDATO_INEXISTENTE) {
                lblNomeCandidato.setText("CANDIDATO INEXISTENTE");
                lblAvisoCentral.setText("VOTO DE LEGENDA");
            } else {
                lblAvisoCentral.setText("VOTO DE LEGENDA (PRÉVIA)");
            }
        }

        lblRodapeInstrucoes.setText(estado.confirmaHabilitado() || !estado.digitos().isEmpty()
                ? "<html>Aperte a tecla:<br><b>CONFIRMA</b> para CONFIRMAR este voto<br><b>CORRIGE</b> para REINICIAR este voto</html>"
                : "<html>Digite o número do seu candidato ou aperte <b>BRANCO</b> para votar em branco.</html>");

        btnBranco.setEnabled(estado.brancoHabilitado());
        btnConfirma.setEnabled(estado.confirmaHabilitado());
        btnCorrige.setEnabled(true);
    }

    private void desenharCaixasDigitos(EstadoUrna estado) {
        painelCaixasDigitos.removeAll();
        if (estado.tipoPrevisto() != TipoVoto.BRANCO) {
            String dig = estado.digitos();
            for (int i = 0; i < estado.quantidadeDigitos(); i++) {
                JLabel caixa = new JLabel(i < dig.length() ? String.valueOf(dig.charAt(i)) : "", SwingConstants.CENTER);
                caixa.setPreferredSize(new Dimension(56, 68));
                caixa.setFont(new Font("Monospaced", Font.BOLD, 36));
                caixa.setOpaque(true);
                caixa.setBackground(Color.WHITE);
                caixa.setBorder(i < dig.length()
                        ? BorderFactory.createLineBorder(TemaUrna.CABECALHO_AZUL, 2)
                        : i == dig.length()
                        ? BorderFactory.createLineBorder(TemaUrna.DESTAQUE_DOURADO, 3)
                        : BorderFactory.createLineBorder(Color.GRAY, 1));
                painelCaixasDigitos.add(caixa);
            }
        }
        painelCaixasDigitos.revalidate();
        painelCaixasDigitos.repaint();
    }

    private JButton criarTeclaNumerica(int numero) {
        JButton btn = new JButton(String.valueOf(numero));
        btn.setFont(new Font("SansSerif", Font.BOLD, 22));
        btn.setBackground(TemaUrna.TECLA_NUMERO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(64, 48));
        btn.setBorder(BorderFactory.createRaisedBevelBorder());
        btn.addActionListener(e -> executar(() -> urnaAtual.digitar(numero)));
        return btn;
    }

    private static JButton criarTeclaEspecial(String texto, Color fundo) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(fundo);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setMargin(new Insets(2, 2, 2, 2));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(88, 46));
        btn.setBorder(BorderFactory.createRaisedBevelBorder());
        return btn;
    }
}