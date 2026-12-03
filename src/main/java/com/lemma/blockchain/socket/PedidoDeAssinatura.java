package com.lemma.blockchain.socket;

/**
 * Primeiro comunicado do cliente (Core API).
 * Autentica a conexão e informa sua finalidade.
 */
public class PedidoDeAssinatura extends Comunicado {

    private static final long serialVersionUID = 1L;

    private final String serviceKey;
    private final boolean subscribe;

    /**
     * Construtor padrão: conexão para receber notificações.
     * Mantém compatibilidade com o cliente atual.
     */
    public PedidoDeAssinatura(String serviceKey) {
        this(serviceKey, true);
    }

    /**
     * Permite definir se a conexão receberá notificações.
     */
    public PedidoDeAssinatura(String serviceKey, boolean subscribe) {
        this.serviceKey = serviceKey;
        this.subscribe = subscribe;
    }

    public String getServiceKey() {
        return serviceKey;
    }

    public boolean isSubscribe() {
        return subscribe;
    }

    @Override
    public String toString() {
        return "PedidoDeAssinatura[serviceKey=***, subscribe=" + subscribe + "]";
    }
}
