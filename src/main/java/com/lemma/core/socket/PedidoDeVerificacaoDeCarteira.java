package com.lemma.blockchain.socket;

public class PedidoDeVerificacaoDeCarteira extends Comunicado {

    private static final long serialVersionUID = 1L;

    private final String ethereumAddress;

    public PedidoDeVerificacaoDeCarteira(String ethereumAddress) {
        this.ethereumAddress = ethereumAddress;
    }

    public String getEthereumAddress() {
        return ethereumAddress;
    }
}