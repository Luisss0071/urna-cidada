package br.unijorge.urnacidada.dominio;

import java.time.Instant;
import java.util.Objects;

public class Voto {

    private final TipoVoto tipo;
    private final String cargoId;
    private final String sessaoId;
    private final Instant momento;
    private final String numeroCandidato;
    private final String numeroPartido;

    private Voto(TipoVoto tipo,
                 String cargoId,
                 String sessaoId,
                 Instant momento,
                 String numeroCandidato,
                 String numeroPartido) {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo de voto é obrigatório.");
        }
        if (cargoId == null || cargoId.isBlank()) {
            throw new IllegalArgumentException("O cargoId é obrigatório.");
        }
        if (sessaoId == null || sessaoId.isBlank()) {
            throw new IllegalArgumentException("A sessaoId é obrigatória.");
        }
        this.tipo = tipo;
        this.cargoId = cargoId;
        this.sessaoId = sessaoId;
        this.momento = (momento == null) ? Instant.now() : momento;
        this.numeroCandidato = numeroCandidato;
        this.numeroPartido = numeroPartido;
    }

    public static Voto valido(String cargoId, String sessaoId, String numeroCandidato) {
        if (numeroCandidato == null || numeroCandidato.isBlank()) {
            throw new IllegalArgumentException("Voto válido exige o número do candidato.");
        }
        return new Voto(TipoVoto.VALIDO, cargoId, sessaoId, Instant.now(), numeroCandidato, null);
    }

    public static Voto legenda(String cargoId, String sessaoId, String numeroPartido) {
        if (numeroPartido == null || numeroPartido.isBlank()) {
            throw new IllegalArgumentException("Voto de legenda exige o número do partido.");
        }
        return new Voto(TipoVoto.LEGENDA, cargoId, sessaoId, Instant.now(), null, numeroPartido);
    }

    public static Voto branco(String cargoId, String sessaoId) {
        return new Voto(TipoVoto.BRANCO, cargoId, sessaoId, Instant.now(), null, null);
    }

    public static Voto nulo(String cargoId, String sessaoId) {
        return new Voto(TipoVoto.NULO, cargoId, sessaoId, Instant.now(), null, null);
    }

    public static Voto reconstituir(TipoVoto tipo,
                                    String cargoId,
                                    String sessaoId,
                                    Instant momento,
                                    String numeroCandidato,
                                    String numeroPartido) {
        return new Voto(tipo, cargoId, sessaoId, momento, numeroCandidato, numeroPartido);
    }

    public TipoVoto getTipo() {
        return tipo;
    }

    public String getCargoId() {
        return cargoId;
    }

    public String getSessaoId() {
        return sessaoId;
    }

    public Instant getMomento() {
        return momento;
    }

    public String getNumeroCandidato() {
        return numeroCandidato;
    }

    public String getNumeroPartido() {
        return numeroPartido;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Voto voto)) return false;
        return tipo == voto.tipo
                && Objects.equals(cargoId, voto.cargoId)
                && Objects.equals(sessaoId, voto.sessaoId)
                && Objects.equals(momento, voto.momento)
                && Objects.equals(numeroCandidato, voto.numeroCandidato)
                && Objects.equals(numeroPartido, voto.numeroPartido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipo, cargoId, sessaoId, momento, numeroCandidato, numeroPartido);
    }
}