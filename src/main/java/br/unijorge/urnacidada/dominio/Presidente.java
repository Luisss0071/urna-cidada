package br.unijorge.urnacidada.dominio;

    public class Presidente extends Cargo {

        public Presidente() {
            super("PRESIDENTE", "Presidente");
        }

        @Override
        public int quantidadeDigitos() {
            return 2;
        }

        @Override
        public TipoEleicao tipoEleicao() {
            return TipoEleicao.MAJORITARIA;
        }
    }

