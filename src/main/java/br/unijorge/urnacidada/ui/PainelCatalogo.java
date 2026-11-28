package br.unijorge.urnacidada.ui;

import br.unijorge.urnacidada.contrato.CandidatoDetalhe;
import br.unijorge.urnacidada.contrato.CatalogoFacade;
import br.unijorge.urnacidada.dominio.Cargo;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

public class PainelCatalogo extends JPanel {

    private final CatalogoFacade catalogoFacade;
    private final JComboBox<CargoItem> comboCargos = new JComboBox<>();
    private final JPanel containerCards = new JPanel();

    public PainelCatalogo(CatalogoFacade catalogoFacade, List<Cargo> cargos, Runnable aoVoltar) {
        this.catalogoFacade = catalogoFacade;

        setLayout(new BorderLayout(16, 16));
        setBackground(TemaUrna.FUNDO_GERAL);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        comboCargos.setFont(TemaUrna.FONTE_CORPO);
        cargos.forEach(c -> comboCargos.addItem(new CargoItem(c.getId(), c.getNome())));
        comboCargos.addActionListener(e -> recarregar());

        add(TemaUrna.criarCabecalhoTela(
                "Catálogo Oficial de Candidatos e Propostas",
                aoVoltar,
                TemaUrna.rotulo("Filtrar Cargo:", TemaUrna.FONTE_CORPO_NEGRITO, TemaUrna.TEXTO_ESCURO),
                comboCargos
        ), BorderLayout.NORTH);

        containerCards.setLayout(new BoxLayout(containerCards, BoxLayout.Y_AXIS));
        containerCards.setBackground(TemaUrna.FUNDO_GERAL);
        add(TemaUrna.envolverEmScroll(containerCards), BorderLayout.CENTER);

        recarregar();
    }

    public void recarregar() {
        containerCards.removeAll();
        CargoItem selecionado = (CargoItem) comboCargos.getSelectedItem();
        if (selecionado == null) return;

        List<CandidatoDetalhe> candidatos = catalogoFacade.listarCandidatos(selecionado.id());
        if (candidatos.isEmpty()) {
            containerCards.add(TemaUrna.rotulo("Nenhum candidato cadastrado para este cargo.", TemaUrna.FONTE_SUBTITULO, TemaUrna.TEXTO_SUAVE));
        } else {
            for (CandidatoDetalhe cand : candidatos) {
                containerCards.add(criarCardCandidato(cand));
                containerCards.add(Box.createVerticalStrut(14));
            }
        }
        containerCards.revalidate();
        containerCards.repaint();
    }

    private JPanel criarCardCandidato(CandidatoDetalhe cand) {
        JPanel card = new JPanel(new BorderLayout(18, 12));
        card.setBackground(TemaUrna.CARD_BRANCO);
        card.setBorder(TemaUrna.bordaCard(16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        int larguraFoto = 140;
        int alturaFoto = "1899".equals(cand.numero()) ? 174 : 162;

        JLabel lblFoto = TemaUrna.rotulo("", TemaUrna.FONTE_CORPO, TemaUrna.TEXTO_SUAVE);
        lblFoto.setHorizontalAlignment(SwingConstants.CENTER);
        lblFoto.setBorder(BorderFactory.createLineBorder(TemaUrna.BORDA_SUAVE, 1));

        ImageIcon foto = TemaUrna.carregarFoto(cand.fotoCaminho(), larguraFoto, alturaFoto);
        if (foto != null) {
            lblFoto.setIcon(foto);
            // Tamanho exato da imagem + 2px (1px de borda de cada lado)
            lblFoto.setPreferredSize(new Dimension(larguraFoto + 2, alturaFoto + 2));
        } else {
            lblFoto.setText("Sem Foto");
            lblFoto.setPreferredSize(new Dimension(larguraFoto + 2, alturaFoto + 2));
        }

        // Wrapper impede que o BorderLayout.WEST estique a borda verticalmente
        JPanel wrapperFoto = new JPanel(new java.awt.GridBagLayout());
        wrapperFoto.setOpaque(false);
        wrapperFoto.add(lblFoto);
        card.add(wrapperFoto, BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout(8, 10));
        centro.setOpaque(false);

        JPanel topoCand = new JPanel(new GridLayout(2, 1, 2, 2));
        topoCand.setOpaque(false);
        topoCand.add(TemaUrna.rotulo(cand.nome() + "  •  Nº " + cand.numero(), TemaUrna.FONTE_SUBTITULO, TemaUrna.CABECALHO_AZUL));
        topoCand.add(TemaUrna.rotulo("Cargo: " + cand.cargo() + "   |   Partido: " + cand.siglaPartido() + " - " + cand.nomePartido(), TemaUrna.FONTE_CORPO_NEGRITO, TemaUrna.TEXTO_SUAVE));
        centro.add(topoCand, BorderLayout.NORTH);

        StringBuilder sb = new StringBuilder("PLANO DE AÇÃO:\n");
        for (int i = 0; i < cand.propostas().size(); i++) {
            sb.append(i + 1).append(". ").append(cand.propostas().get(i)).append("\n\n");
        }

        JTextArea area = new JTextArea(sb.toString().trim());
        area.setFont(TemaUrna.FONTE_CORPO);
        area.setForeground(TemaUrna.TEXTO_ESCURO);
        area.setBackground(new Color(249, 250, 252));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scrollProp = new JScrollPane(area);
        scrollProp.setBorder(BorderFactory.createLineBorder(TemaUrna.BORDA_SUAVE, 1));
        centro.add(scrollProp, BorderLayout.CENTER);

        card.add(centro, BorderLayout.CENTER);
        return card;
    }

    private record CargoItem(String id, String nome) {
        @Override
        public String toString() {
            return nome;
        }
    }
}