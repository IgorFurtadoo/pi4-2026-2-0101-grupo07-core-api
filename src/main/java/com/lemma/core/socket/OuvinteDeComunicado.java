package com.lemma.core.socket;

import com.lemma.core.dto.TaskCompletedRequest;
import com.lemma.core.exception.ApiException;
import com.lemma.core.service.TransactionService;
import com.lemma.blockchain.socket.AvisoDeTaskConcluida;
import com.lemma.blockchain.socket.Comunicado;
import com.lemma.blockchain.socket.ComunicadoDeDesligamento;
import com.lemma.blockchain.socket.PedidoDeAssinatura;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.Duration;

/**
 * Thread que ouve o canal de socket do Blockchain Service (CT27).
 */
public class OuvinteDeComunicado extends Thread {

    private static final Logger log = LoggerFactory.getLogger(OuvinteDeComunicado.class);

    public static final Duration RETRY_DELAY = Duration.ofSeconds(5);

    private static final int CONNECT_TIMEOUT_MILLIS = 5000;

    private final String host;
    private final int port;
    private final String serviceKey;
    private final TransactionService transactionService;
    private final Duration retryDelay;

    private volatile boolean running = true;
    private volatile Socket socket;

    public OuvinteDeComunicado(String host, int port, String serviceKey,
                              TransactionService transactionService, Duration retryDelay) {
        super("task-notice-listener");
        setDaemon(true);
        this.host = host;
        this.port = port;
        this.serviceKey = serviceKey;
        this.transactionService = transactionService;
        this.retryDelay = retryDelay;
    }

    @Override
    public void run() {
        boolean warned = false;

        while (running) {
            boolean connected = false;

            try {
                Socket connection = new Socket();
                socket = connection;

                if (!running) {
                    break;
                }

                connection.connect(
                        new InetSocketAddress(host, port),
                        CONNECT_TIMEOUT_MILLIS
                );

                Parceiro server = new Parceiro(connection);
                server.send(new PedidoDeAssinatura(serviceKey));

                connected = true;
                warned = false;

                log.info("socket: conectado ao Blockchain Service; assinatura enviada");

                listen(server);

                log.info("socket: o Blockchain Service avisou que vai desligar; desconectado");

            } catch (IOException | ClassNotFoundException | RuntimeException e) {

                if (!running) {
                    break;
                }

                if (connected) {
                    log.info("socket: desconectado ({})",
                            e.getClass().getSimpleName());
                }

                if (!warned) {
                    log.warn("socket indisponível; tentando de novo a cada {} s",
                            retryDelay.toSeconds());
                    warned = true;
                }

            } finally {
                closeSocket();
            }

            pause();
        }
    }

    /** Lê comunicados até chegar o aviso de desligamento. */
    private void listen(Parceiro server) throws IOException, ClassNotFoundException {

        while (running) {

            Comunicado comunicado = server.read();

            if (comunicado instanceof AvisoDeTaskConcluida aviso) {

                apply(aviso);

            } else if (comunicado instanceof ComunicadoDeDesligamento) {

                return;

            } else {

                log.warn("socket: comunicado inesperado ignorado ({})",
                        comunicado == null
                                ? "null"
                                : comunicado.getClass().getSimpleName());
            }
        }
    }

    /** Aplica o aviso de conclusão da task. */
    private void apply(AvisoDeTaskConcluida aviso) {

        try {

            transactionService.notifyTaskCompleted(
                    new TaskCompletedRequest(
                            aviso.getTaskId(),
                            aviso.getStatus(),
                            aviso.getTransactionHash(),
                            aviso.getFailureReason(),
                            aviso.getUpdatedAt()
                    )
            );

            log.info("socket: aviso aplicado (taskId={}, status={})",
                    aviso.getTaskId(), aviso.getStatus());

        } catch (ApiException e) {

            log.warn("socket: aviso ignorado (taskId={}, status={}, {})",
                    aviso.getTaskId(), aviso.getStatus(), e.getCode());

        } catch (RuntimeException e) {

            log.warn("socket: aviso ignorado (taskId={}, status={}, {})",
                    aviso.getTaskId(), aviso.getStatus(),
                    e.getClass().getSimpleName());
        }
    }

    private void pause() {
        try {
            Thread.sleep(retryDelay);
        } catch (InterruptedException e) {
            running = false;
        }
    }

    /** Interrompe a thread e fecha o socket. */
    public void shutdown() {
        running = false;
        interrupt();
        closeSocket();
    }

    private void closeSocket() {
        Socket current = socket;

        if (current != null) {
            try {
                current.close();
            } catch (IOException e) {
                // nada a fazer
            }
        }
    }
}
