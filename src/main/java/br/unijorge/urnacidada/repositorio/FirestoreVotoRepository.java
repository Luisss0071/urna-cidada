package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.TipoVoto;
import br.unijorge.urnacidada.dominio.ValidadorDominio;
import br.unijorge.urnacidada.dominio.Voto;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.WriteBatch;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class FirestoreVotoRepository implements VotoRepository {

    private static final String COLECAO = "votos";
    private final Firestore db;

    public FirestoreVotoRepository(Firestore db) {
        this.db = ValidadorDominio.exigirNaoNulo(db, "Firestore não pode ser nulo.");
    }

    @Override
    public void salvarTodos(List<Voto> votos) {
        if (votos == null || votos.isEmpty()) {
            return;
        }
        try {
            WriteBatch batch = db.batch();
            for (Voto voto : votos) {
                ValidadorDominio.exigirNaoNulo(voto, "Voto não pode ser nulo.");
                DocumentReference ref = db.collection(COLECAO).document();

                Map<String, Object> dados = new HashMap<>();
                dados.put("cargoId", voto.getCargoId());
                dados.put("sessaoId", voto.getSessaoId());
                dados.put("tipo", voto.getTipo().name());
                dados.put("numeroCandidato", voto.getNumeroCandidato());
                dados.put("numeroPartido", voto.getNumeroPartido());
                dados.put("momento", voto.getMomento().toString());

                batch.set(ref, dados);
            }
            batch.commit().get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação interrompida ao salvar votos no Firestore.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erro ao salvar votos no Firestore.", e);
        }
    }

    @Override
    public List<Voto> listarPorSessao(String sessaoId) {
        if (sessaoId == null || sessaoId.isBlank()) {
            return List.of();
        }
        try {
            List<QueryDocumentSnapshot> docs = db.collection(COLECAO)
                    .whereEqualTo("sessaoId", sessaoId.trim())
                    .get()
                    .get()
                    .getDocuments();

            List<Voto> resultado = new ArrayList<>();
            for (DocumentSnapshot doc : docs) {
                resultado.add(mapear(doc));
            }
            return List.copyOf(resultado);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação interrompida ao listar votos no Firestore.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erro ao listar votos no Firestore.", e);
        }
    }

    private Voto mapear(DocumentSnapshot doc) {
        return Voto.reconstituir(
                TipoVoto.valueOf(doc.getString("tipo")),
                doc.getString("cargoId"),
                doc.getString("sessaoId"),
                Instant.parse(doc.getString("momento")),
                doc.getString("numeroCandidato"),
                doc.getString("numeroPartido")
        );
    }
}