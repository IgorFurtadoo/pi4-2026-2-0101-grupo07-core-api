package com.lemma.blockchain.socket;

public class RespostaDeVerificacaoDeCarteira extends Comunicado {

    private static final long serialVersionUID = 1L;

    private final boolean exists;

    public RespostaDeVerificacaoDeCarteira(boolean exists) {
        this.exists = exists;
    }

    public boolean exists() {
        return exists;
    }
}