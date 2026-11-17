package br.unijorge.urnacidada.dominio;

public enum TipoVoto {
    VALIDO(true),
    LEGENDA(true),
    BRANCO(false),
    NULO(false);

    private final boolean valido;

    TipoVoto(boolean valido) {
        this.valido = valido;
    }

    public boolean contaComoValido() {
        return valido;
    }
}