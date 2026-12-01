package br.edu.utfpr.ecommerce.loja;

import br.edu.utfpr.ecommerce.comum.ItemCompra;
import br.edu.utfpr.ecommerce.comum.Json;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

public class ClienteServicos {

    private static final Logger LOG = LoggerFactory.getLogger(ClienteServicos.class);
    private static final String PRODUTOS = "http://localhost:8081/produtos";
    private static final String CEP = "http://localhost:8082/cep/";

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

    public byte[] catalogo() {
        return get(PRODUTOS).map(HttpResponse::body)
                .orElseThrow(() -> new IllegalStateException("Produtos Service indisponível"));
    }

    public Optional<byte[]> endereco(String cep) {
        return get(CEP + cep).map(HttpResponse::body);
    }

    public ItemCompra item(SolicitacaoCompra.ItemEscolhido escolhido) {
        byte[] corpo = get(PRODUTOS + "/" + escolhido.produtoId()).map(HttpResponse::body)
                .orElseThrow(() -> new IllegalArgumentException("Produto " + escolhido.produtoId() + " não encontrado"));
        ProdutoCatalogo produto = Json.ler(corpo, ProdutoCatalogo.class);
        return new ItemCompra(produto.id(), produto.nome(), escolhido.quantidade(), produto.preco());
    }

    private Optional<HttpResponse<byte[]>> get(String url) {
        try {
            HttpResponse<byte[]> resposta = http.send(HttpRequest.newBuilder(URI.create(url)).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            LOG.debug("GET {} -> {}", url, resposta.statusCode());
            return resposta.statusCode() == 200 ? Optional.of(resposta) : Optional.empty();
        } catch (IOException e) {
            LOG.error("Falha ao chamar {}: {}", url, e.getMessage());
            return Optional.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }

    private record ProdutoCatalogo(String id, String nome, BigDecimal preco) {
    }
}
