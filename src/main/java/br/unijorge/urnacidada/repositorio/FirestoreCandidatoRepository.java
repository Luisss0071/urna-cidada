package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.Candidato;
import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.Proposta;
import br.unijorge.urnacidada.dominio.ValidadorDominio;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public class FirestoreCandidatoRepository implements CandidatoRepository {

    private static final String COLECAO = "candidatos";
    private final Firestore db;

    public FirestoreCandidatoRepository(Firestore db) {
        this.db = ValidadorDominio.exigirNaoNulo(db, "Firestore não pode ser nulo.");
    }

    public void salvarTodos(List<Candidato> candidatos) {
        if (candidatos == null || candidatos.isEmpty()) {
            return;
        }
        try {
            for (Candidato cand : candidatos) {
                ValidadorDominio.exigirNaoNulo(cand, "Candidato não pode ser nulo.");
                Map<String, Object> dados = new HashMap<>();
                dados.put("numero", cand.getNumero());
                dados.put("nome", cand.getNome());
                dados.put("cargoId", cand.getCargoId());
                dados.put("partidoNumero", cand.getPartido().getNumero());
                dados.put("partidoSigla", cand.getPartido().getSigla());
                dados.put("partidoNome", cand.getPartido().getNome());
                dados.put("fotoCaminho", cand.getFotoCaminho());

                var propostasMap = cand.getPropostas().stream()
                        .map(p -> Map.of("tema", p.getTitulo(), "texto", p.getTexto()))
                        .toList();
                dados.put("propostas", propostasMap);

                String docId = cand.getCargoId() + "_" + cand.getNumero();
                db.collection(COLECAO).document(docId).set(dados).get();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação interrompida ao salvar candidatos.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erro ao salvar candidatos no Firestore.", e);
        }
    }

    @Override
    public Optional<Candidato> buscarPorNumero(String cargoId, String numero) {
        if (cargoId == null || cargoId.isBlank() || numero == null || numero.isBlank()) {
            return Optional.empty();
        }
        try {
            String docId = cargoId.trim() + "_" + numero.trim();
            DocumentSnapshot doc = db.collection(COLECAO).document(docId).get().get();
            if (!doc.exists()) {
                return Optional.empty();
            }
            return Optional.of(mapear(doc));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação interrompida ao buscar candidato.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erro ao buscar candidato no Firestore.", e);
        }
    }

    @Override
    public List<Candidato> listarPorCargo(String cargoId) {
        if (cargoId == null || cargoId.isBlank()) {
            return List.of();
        }
        try {
            List<QueryDocumentSnapshot> docs = db.collection(COLECAO)
                    .whereEqualTo("cargoId", cargoId.trim())
                    .get()
                    .get()
                    .getDocuments();

            List<Candidato> resultado = new ArrayList<>();
            for (DocumentSnapshot doc : docs) {
                resultado.add(mapear(doc));
            }
            return List.copyOf(resultado);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação interrompida ao listar candidatos.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erro ao listar candidatos no Firestore.", e);
        }
    }

    @SuppressWarnings("unchecked")
    private Candidato mapear(DocumentSnapshot doc) {
        Partido partido = new Partido(
                doc.getString("partidoNumero"),
                doc.getString("partidoSigla"),
                doc.getString("partidoNome")
        );

        List<Proposta> propostas = new ArrayList<>();
        Object rawPropostas = doc.get("propostas");
        if (rawPropostas instanceof List<?> lista) {
            for (Object item : lista) {
                if (item instanceof Map<?, ?> mapa) {
                    String tema = String.valueOf(mapa.get("tema"));
                    String texto = String.valueOf(mapa.get("texto"));
                    propostas.add(new Proposta(tema, texto));
                }
            }
        }

        return new Candidato(
                doc.getString("numero"),
                doc.getString("nome"),
                doc.getString("cargoId"),
                partido,
                doc.getString("fotoCaminho"),
                propostas
        );
    }
}