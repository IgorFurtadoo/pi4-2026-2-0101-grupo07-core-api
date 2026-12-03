package com.lemma.core.socket;

import com.lemma.blockchain.socket.Comunicado;
import com.lemma.blockchain.socket.PedidoDeAssinatura;
import com.lemma.blockchain.socket.PedidoDeVerificacaoDeCarteira;
import com.lemma.blockchain.socket.RespostaDeVerificacaoDeCarteira;

import java.io.IOException;
import java.net.Socket;

/**
 * Cliente responsável por solicitar ao Blockchain
 * a verificação de existência de uma carteira via TCP Socket.
 */
public class WalletSocketClient {

    private final String host;
    private final int port;
    private final String serviceKey;

    public WalletSocketClient(String host, int port, String serviceKey) {
        this.host = host;
        this.port = port;
        this.serviceKey = serviceKey;
    }

    public boolean walletExists(String ethereumAddress)
            throws IOException, ClassNotFoundException {

        try (Socket connection = new Socket(host, port)) {
            Parceiro partner = new Parceiro(connection);

            // Autentica a conexão sem solicitar notificações.
            partner.send(new PedidoDeAssinatura(serviceKey, false));

            // Solicita a verificação da carteira.
            partner.send(new PedidoDeVerificacaoDeCarteira(ethereumAddress));

            // Recebe e interpreta a resposta.
            Comunicado response = partner.read();

            if (response instanceof RespostaDeVerificacaoDeCarteira result) {
                return result.exists();
            }

            throw new IOException("Resposta inesperada do Blockchain.");
        }
    }
}
