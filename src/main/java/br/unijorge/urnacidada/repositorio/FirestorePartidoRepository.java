package br.unijorge.urnacidada.repositorio;

import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.ValidadorDominio;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public class FirestorePartidoRepository implements PartidoRepository {

    private static final String COLECAO = "partidos";
    private final Firestore db;

    public FirestorePartidoRepository(Firestore db) {
        this.db = ValidadorDominio.exigirNaoNulo(db, "Firestore não pode ser nulo.");
    }

    public void salvarTodos(List<Partido> partidos) {
        if (partidos == null || partidos.isEmpty()) {
            return;
        }
        try {
            for (Partido partido : partidos) {
                ValidadorDominio.exigirNaoNulo(partido, "Partido não pode ser nulo.");
                Map<String, Object> dados = Map.of(
                        "numero", partido.getNumero(),
                        "sigla", partido.getSigla(),
                        "nome", partido.getNome()
                );
                db.collection(COLECAO).document(partido.getNumero()).set(dados).get();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação interrompida ao salvar partidos no Firestore.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erro ao salvar partidos no Firestore.", e);
        }
    }

    @Override
    public Optional<Partido> buscarPorNumero(String numero) {
        if (numero == null || numero.isBlank()) {
            return Optional.empty();
        }
        try {
            DocumentSnapshot doc = db.collection(COLECAO).document(numero.trim()).get().get();
            if (!doc.exists()) {
                return Optional.empty();
            }
            return Optional.of(mapear(doc));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação interrompida ao buscar partido.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erro ao buscar partido no Firestore.", e);
        }
    }

    @Override
    public List<Partido> listarTodos() {
        try {
            List<QueryDocumentSnapshot> docs = db.collection(COLECAO).get().get().getDocuments();
            List<Partido> resultado = new ArrayList<>();
            for (DocumentSnapshot doc : docs) {
                resultado.add(mapear(doc));
            }
            return List.copyOf(resultado);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação interrompida ao listar partidos.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erro ao listar partidos no Firestore.", e);
        }
    }

    private Partido mapear(DocumentSnapshot doc) {
        return new Partido(
                doc.getString("numero"),
                doc.getString("sigla"),
                doc.getString("nome")
        );
    }
}