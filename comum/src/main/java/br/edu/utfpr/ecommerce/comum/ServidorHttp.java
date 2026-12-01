package br.edu.utfpr.ecommerce.comum;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.util.Map;

public class ServidorHttp {

    private static final Logger LOG = LoggerFactory.getLogger(ServidorHttp.class);

    private final HttpServer servidor;

    public ServidorHttp(int porta) {
        try {
            this.servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        } catch (IOException e) {
            throw new UncheckedIOException("Porta " + porta + " indisponível", e);
        }
    }

    public ServidorHttp rota(String caminho, HttpHandler tratador) {
        servidor.createContext(caminho, troca -> {
            try {
                LOG.debug("{} {}", troca.getRequestMethod(), troca.getRequestURI());
                tratador.handle(troca);
            } catch (RuntimeException e) {
                LOG.error("Erro em {}: {}", troca.getRequestURI(), e.getMessage());
                responderJson(troca, 500, Map.of("erro", e.getMessage()));
            }
        });
        return this;
    }

    public void iniciar(String nomeServico) {
        servidor.start();
        LOG.info("{} ouvindo em http://localhost:{}", nomeServico, servidor.getAddress().getPort());
    }

    public static void responderJson(HttpExchange troca, int status, Object corpo) throws IOException {
        responder(troca, status, "application/json; charset=utf-8", Json.paraBytes(corpo));
    }

    public static void responder(HttpExchange troca, int status, String tipo, byte[] corpo) throws IOException {
        troca.getResponseHeaders().set("Content-Type", tipo);
        troca.sendResponseHeaders(status, corpo.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }

    public static String ultimoSegmento(HttpExchange troca) {
        String caminho = troca.getRequestURI().getPath();
        return caminho.substring(caminho.lastIndexOf('/') + 1);
    }
}
