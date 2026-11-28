package br.unijorge.urnacidada.ui;

import br.unijorge.urnacidada.contrato.ApuracaoFacade;
import br.unijorge.urnacidada.contrato.ContagemCandidato;
import br.unijorge.urnacidada.contrato.ContagemPartido;
import br.unijorge.urnacidada.contrato.ResultadoApuracao;
import br.unijorge.urnacidada.dominio.Cargo;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class PainelApuracao extends JPanel {

    private final ApuracaoFacade apuracaoFacade;
    private final String sessaoId;
    private final List<Cargo> cargos;
    private final JPanel containerResultados = new JPanel();

    public PainelApuracao(ApuracaoFacade apuracaoFacade, String sessaoId, List<Cargo> cargos, Runnable aoVoltar) {
        this.apuracaoFacade = apuracaoFacade;
        this.sessaoId = sessaoId;
        this.cargos = cargos;

        setLayout(new BorderLayout(16, 16));
        setBackground(TemaUrna.FUNDO_GERAL);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JButton btnAtualizar = TemaUrna.botaoAcao("Atualizar Apuração", TemaUrna.DESTAQUE_DOURADO, Color.BLACK);
        btnAtualizar.addActionListener(e -> atualizarResultados());

        add(TemaUrna.criarCabecalhoTela(
                "Boletim de Urna — Apuração Oficial (Sessão: " + sessaoId + ")",
                aoVoltar,
                btnAtualizar
        ), BorderLayout.NORTH);

        containerResultados.setLayout(new BoxLayout(containerResultados, BoxLayout.Y_AXIS));
        containerResultados.setBackground(TemaUrna.FUNDO_GERAL);
        add(TemaUrna.envolverEmScroll(containerResultados), BorderLayout.CENTER);
    }

    public void atualizarResultados() {
        containerResultados.removeAll();
        for (Cargo cargo : cargos) {
            ResultadoApuracao res = apuracaoFacade.apurar(sessaoId, cargo.getId());
            containerResultados.add(criarSecaoCargo(res));
            containerResultados.add(Box.createVerticalStrut(18));
        }
        containerResultados.revalidate();
        containerResultados.repaint();
    }

    private JPanel criarSecaoCargo(ResultadoApuracao res) {
        JPanel secao = new JPanel(new BorderLayout(12, 12));
        secao.setBackground(TemaUrna.CARD_BRANCO);
        secao.setBorder(TemaUrna.bordaCard(16));

        JPanel topoCargo = new JPanel(new BorderLayout(8, 8));
        topoCargo.setOpaque(false);
        topoCargo.add(TemaUrna.rotulo("Cargo: " + res.cargo(), TemaUrna.FONTE_SUBTITULO, TemaUrna.CABECALHO_AZUL), BorderLayout.NORTH);

        long totalGeral = res.totalValidos() + res.brancos() + res.nulos();
        JPanel resumo = new JPanel(new GridLayout(1, 4, 12, 0));
        resumo.setOpaque(false);
        resumo.add(criarMiniCard("Total de Votos", totalGeral, TemaUrna.CABECALHO_AZUL));
        resumo.add(criarMiniCard("Votos Válidos", res.totalValidos(), TemaUrna.TECLA_CONFIRMA));
        resumo.add(criarMiniCard("Votos em Branco", res.brancos(), TemaUrna.TEXTO_SUAVE));
        resumo.add(criarMiniCard("Votos Nulos", res.nulos(), new Color(185, 28, 28)));
        topoCargo.add(resumo, BorderLayout.CENTER);
        secao.add(topoCargo, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);

        JTable tabelaCand = TemaUrna.criarTabelaSomenteLeitura(new String[]{"Número", "Candidato", "Partido", "Votos", "% dos Válidos"});
        DefaultTableModel modCand = (DefaultTableModel) tabelaCand.getModel();
        for (ContagemCandidato c : res.porCandidato()) {
            double pct = (res.totalValidos() > 0) ? (c.votos() * 100.0 / res.totalValidos()) : 0.0;
            modCand.addRow(new Object[]{c.numero(), c.nome(), c.siglaPartido(), c.votos(), String.format("%.1f%%", pct)});
        }
        centro.add(envolverTabela(tabelaCand, res.porCandidato().size()));

        if (!res.porPartido().isEmpty()) {
            centro.add(Box.createVerticalStrut(12));
            centro.add(TemaUrna.rotulo("Totalização por Partido (Nominais + Legenda):", TemaUrna.FONTE_CORPO_NEGRITO, TemaUrna.CABECALHO_AZUL));
            centro.add(Box.createVerticalStrut(6));

            JTable tabelaPart = TemaUrna.criarTabelaSomenteLeitura(new String[]{"Número", "Sigla", "Partido", "Votos Nominais", "Votos de Legenda", "Total Partido"});
            DefaultTableModel modPart = (DefaultTableModel) tabelaPart.getModel();
            for (ContagemPartido p : res.porPartido()) {
                modPart.addRow(new Object[]{p.numeroPartido(), p.sigla(), p.nome(), p.votosNominais(), p.votosLegenda(), p.totalVotos()});
            }
            centro.add(envolverTabela(tabelaPart, res.porPartido().size()));
        }

        secao.add(centro, BorderLayout.CENTER);
        return secao;
    }

    private JScrollPane envolverTabela(JTable tabela, int qtdLinhas) {
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setPreferredSize(new Dimension(600, Math.max(95, qtdLinhas * 28 + 34)));
        return scroll;
    }

    private JPanel criarMiniCard(String rotulo, long valor, Color corDestaque) {
        JPanel box = new JPanel(new GridLayout(2, 1));
        box.setBackground(new Color(248, 250, 252));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUrna.BORDA_SUAVE, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        box.add(TemaUrna.rotulo(rotulo, new Font("SansSerif", Font.PLAIN, 12), TemaUrna.TEXTO_SUAVE));
        box.add(TemaUrna.rotulo(String.valueOf(valor), new Font("SansSerif", Font.BOLD, 18), corDestaque));
        return box;
    }
}