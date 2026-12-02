package com.lemma.core.socket;

import com.lemma.blockchain.socket.Comunicado;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * A conexão do Core API com o Blockchain Service no canal de socket (CT27).
 */
public class Parceiro {

    public static final ObjectInputFilter INPUT_FILTER =
            ObjectInputFilter.Config.createFilter("maxdepth=5;com.lemma.blockchain.socket.*;java.lang.String;!*");

    private final Socket connection;
    private final ObjectInputStream receiver;
    private final ObjectOutputStream transmitter;

    public Parceiro(Socket connection) throws IOException {
        this.connection = connection;
        this.transmitter = new ObjectOutputStream(connection.getOutputStream());
        this.transmitter.flush();
        this.receiver = new ObjectInputStream(connection.getInputStream());
        this.receiver.setObjectInputFilter(INPUT_FILTER);
    }

    /** Envia um comunicado ao servidor. */
    public void send(Comunicado comunicado) throws IOException {
        transmitter.writeObject(comunicado);
        transmitter.flush();
    }

    /** Lê o próximo comunicado. */
    public Comunicado read() throws IOException, ClassNotFoundException {
        return (Comunicado) receiver.readObject();
    }

    public void close() {
        try {
            connection.close();
        } catch (IOException e) {
            // nada a fazer
        }
    }
}
