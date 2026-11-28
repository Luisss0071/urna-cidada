package br.unijorge.urnacidada;

import br.unijorge.urnacidada.contrato.ApuracaoFacade;
import br.unijorge.urnacidada.contrato.CatalogoFacade;
import br.unijorge.urnacidada.dominio.Cargo;
import br.unijorge.urnacidada.dominio.DeputadoFederal;
import br.unijorge.urnacidada.dominio.Presidente;
import br.unijorge.urnacidada.infra.FirebaseConfig;
import br.unijorge.urnacidada.repositorio.CandidatoRepository;
import br.unijorge.urnacidada.repositorio.FirestoreCandidatoRepository;
import br.unijorge.urnacidada.repositorio.FirestorePartidoRepository;
import br.unijorge.urnacidada.repositorio.FirestoreVotoRepository;
import br.unijorge.urnacidada.repositorio.PartidoRepository;
import br.unijorge.urnacidada.repositorio.VotoRepository;
import br.unijorge.urnacidada.servico.ApuracaoService;
import br.unijorge.urnacidada.servico.CatalogoService;
import br.unijorge.urnacidada.servico.Urna;
import br.unijorge.urnacidada.ui.JanelaPrincipal;
import com.google.cloud.firestore.Firestore;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.List;

public final class Main {

    private static final String SESSAO_ELEITORAL_PADRAO = "ELEICAO-2026-UNIJORGE";

    private Main() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            try {
                Firestore db = FirebaseConfig.inicializar();

                PartidoRepository partidoRepo = new FirestorePartidoRepository(db);
                CandidatoRepository candidatoRepo = new FirestoreCandidatoRepository(db);
                VotoRepository votoRepo = new FirestoreVotoRepository(db);

                // Ordem oficial da votação: primeiro Deputado Federal (4 dígitos), depois Presidente (2 dígitos)
                List<Cargo> cargos = List.of(
                        new DeputadoFederal(),
                        new Presidente()
                );

                CatalogoFacade catalogo = new CatalogoService(candidatoRepo, partidoRepo, cargos);
                ApuracaoFacade apuracao = new ApuracaoService(votoRepo, candidatoRepo, partidoRepo, cargos);

                JanelaPrincipal janela = new JanelaPrincipal(
                        catalogo,
                        apuracao,
                        () -> new Urna(cargos, SESSAO_ELEITORAL_PADRAO, candidatoRepo, partidoRepo, votoRepo),
                        SESSAO_ELEITORAL_PADRAO,
                        cargos
                );
                janela.setVisible(true);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Não foi possível conectar ao Cloud Firestore:\n" + ex.getMessage(),
                        "Erro de Inicialização",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}