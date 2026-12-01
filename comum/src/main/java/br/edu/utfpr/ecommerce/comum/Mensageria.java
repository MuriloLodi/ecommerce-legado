package br.edu.utfpr.ecommerce.comum;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Delivery;
import com.rabbitmq.client.MessageProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

public class Mensageria {

    private static final Logger LOG = LoggerFactory.getLogger(Mensageria.class);

    private final Connection conexao;
    private final Channel canalPublicacao;

    public Mensageria(String nomeServico) {
        ConnectionFactory fabrica = new ConnectionFactory();
        fabrica.setHost(variavel("RABBIT_HOST", "localhost"));
        fabrica.setUsername(variavel("RABBIT_USER", "guest"));
        fabrica.setPassword(variavel("RABBIT_PASS", "guest"));
        fabrica.setAutomaticRecoveryEnabled(true);
        try {
            this.conexao = fabrica.newConnection(nomeServico);
            this.canalPublicacao = conexao.createChannel();
            Filas.declarar(canalPublicacao);
            LOG.info("{} conectado ao RabbitMQ em {}", nomeServico, fabrica.getHost());
        } catch (IOException | TimeoutException e) {
            throw new IllegalStateException("Não foi possível conectar ao RabbitMQ", e);
        }
    }

    public synchronized void publicar(String fila, Object mensagem) {
        try {
            canalPublicacao.basicPublish("", fila, MessageProperties.PERSISTENT_TEXT_PLAIN, Json.paraBytes(mensagem));
            LOG.debug("Mensagem publicada em '{}': {}", fila, mensagem);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao publicar em " + fila, e);
        }
    }

    public <T> void consumir(String fila, Class<T> tipo, Consumer<T> processador) {
        try {
            Channel canal = conexao.createChannel();
            canal.basicQos(1);
            canal.basicConsume(fila, false,
                    (tag, entrega) -> tratar(canal, fila, entrega, tipo, processador),
                    tag -> LOG.warn("Consumo da fila '{}' cancelado", fila));
            LOG.info("Escutando a fila '{}'", fila);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao consumir " + fila, e);
        }
    }

    private <T> void tratar(Channel canal, String fila, Delivery entrega, Class<T> tipo, Consumer<T> processador) throws IOException {
        long tag = entrega.getEnvelope().getDeliveryTag();
        try {
            processador.accept(Json.ler(entrega.getBody(), tipo));
            canal.basicAck(tag, false);
        } catch (RuntimeException e) {
            LOG.error("Mensagem rejeitada na fila '{}': {}", fila, e.getMessage());
            canal.basicReject(tag, false);
        }
    }

    private static String variavel(String nome, String padrao) {
        return Optional.ofNullable(System.getenv(nome)).filter(v -> !v.isBlank()).orElse(padrao);
    }
}
