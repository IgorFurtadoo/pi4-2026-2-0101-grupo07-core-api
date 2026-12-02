package com.lemma.blockchain.socket;

/**
 * Primeiro comunicado do cliente (Core API): pede para receber os avisos de task
 * concluída, provando que conhece a SERVICE_KEY (CT27). Arquivo idêntico no Core API.
 */
public class PedidoDeAssinatura extends Comunicado {

    private static final long serialVersionUID = 1L;

    private final String serviceKey;

    public PedidoDeAssinatura(String serviceKey) {
        this.serviceKey = serviceKey;
    }

    public String getServiceKey() {
        return serviceKey;
    }

    /** Nunca imprime a chave. */
    @Override
    public String toString() {
        return "PedidoDeAssinatura[serviceKey=***]";
    }
}
