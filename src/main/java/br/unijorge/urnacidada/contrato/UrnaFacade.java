package br.unijorge.urnacidada.contrato;

public interface UrnaFacade {

    void digitar(int digito);

    void corrigir();

    void branco();

    void confirmar();

    EstadoUrna estadoAtual();
}