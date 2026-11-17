package br.unijorge.urnacidada.dominio;

public class DeputadoFederal extends Cargo {

    public DeputadoFederal() {
        super("DEPUTADO_FEDERAL", "Deputado Federal");
    }

    @Override
    public int quantidadeDigitos() {
        return 4;
    }

    @Override
    public TipoEleicao tipoEleicao() {
        return TipoEleicao.PROPORCIONAL;
    }
}