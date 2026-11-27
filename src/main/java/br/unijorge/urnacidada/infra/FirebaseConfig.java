package br.unijorge.urnacidada.infra;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public final class FirebaseConfig {

    private FirebaseConfig() {
    }

    public static Firestore inicializar() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                Path credencial = localizarArquivoCredencial();
                try (FileInputStream serviceAccount = new FileInputStream(credencial.toFile())) {
                    FirebaseOptions options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .build();
                    FirebaseApp.initializeApp(options);
                }
            }
            return FirestoreClient.getFirestore();
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao inicializar o Firebase Firestore: " + e.getMessage(), e);
        }
    }

    private static Path localizarArquivoCredencial() throws IOException {
        Path padrao = Paths.get("firebase-credentials.json");
        if (Files.exists(padrao)) {
            return padrao;
        }
        try (Stream<Path> arquivos = Files.list(Paths.get("."))) {
            return arquivos
                    .filter(p -> {
                        String nome = p.getFileName().toString();
                        return nome.contains("firebase-adminsdk") && nome.endsWith(".json");
                    })
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Arquivo de credenciais do Firebase não encontrado na raiz do projeto."
                    ));
        }
    }
}