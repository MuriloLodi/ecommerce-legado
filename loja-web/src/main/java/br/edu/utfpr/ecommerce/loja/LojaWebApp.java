package br.edu.utfpr.ecommerce.loja;

import br.edu.utfpr.ecommerce.comum.BancoCompras;
import br.edu.utfpr.ecommerce.comum.ItemCompra;
import br.edu.utfpr.ecommerce.comum.Json;
import br.edu.utfpr.ecommerce.comum.Pedido;
import br.edu.utfpr.ecommerce.comum.ServidorHttp;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public class LojaWebApp {

    private static final Logger LOG = LoggerFactory.getLogger(LojaWebApp.class);
    private static final int PORTA = 8080;

    private final BancoCompras banco = new BancoCompras();
    private final ClienteServicos servicos = new ClienteServicos();

    public static void main(String[] args) {
        new LojaWebApp().iniciar();
    }

    private void iniciar() {
        new ServidorHttp(PORTA)
                .rota("/", this::pagina)
                .rota("/api/produtos", troca -> ServidorHttp.responder(troca, 200, "application/json", servicos.catalogo()))
                .rota("/api/cep", this::buscarCep)
                .rota("/api/compras", this::compras)
                .iniciar("Loja Web (legado)");
    }

    private void pagina(HttpExchange troca) throws IOException {
        try (InputStream html = getClass().getResourceAsStream("/index.html")) {
            ServidorHttp.responder(troca, 200, "text/html; charset=utf-8", html.readAllBytes());
        }
    }

    private void buscarCep(HttpExchange troca) throws IOException {
        var endereco = servicos.endereco(ServidorHttp.ultimoSegmento(troca));
        if (endereco.isPresent()) {
            ServidorHttp.responder(troca, 200, "application/json", endereco.get());
        } else {
            ServidorHttp.responderJson(troca, 404, Map.of("erro", "CEP não encontrado"));
        }
    }

    private void compras(HttpExchange troca) throws IOException {
        if (troca.getRequestMethod().equals("POST")) {
            registrarCompra(troca);
            return;
        }
        var resumo = banco.resumo(ServidorHttp.ultimoSegmento(troca));
        if (resumo.isPresent()) {
            ServidorHttp.responderJson(troca, 200, resumo.get());
        } else {
            ServidorHttp.responderJson(troca, 404, Map.of("erro", "Compra não encontrada"));
        }
    }

    private void registrarCompra(HttpExchange troca) throws IOException {
        SolicitacaoCompra solicitacao = Json.ler(troca.getRequestBody().readAllBytes(), SolicitacaoCompra.class);
        if (solicitacao.itens() == null || solicitacao.itens().isEmpty() || solicitacao.email() == null || solicitacao.valorPagamento() == null) {
            LOG.warn("Compra recusada por dados incompletos");
            ServidorHttp.responderJson(troca, 400, Map.of("erro", "Escolha produtos e preencha os dados de pagamento"));
            return;
        }

        List<ItemCompra> itens = solicitacao.itens().stream().map(servicos::item).toList();
        Pedido pedido = new Pedido(null, solicitacao.cliente(), solicitacao.email(), finalDoCartao(solicitacao.cartao()),
                itens, solicitacao.endereco(), solicitacao.valorPagamento());

        String id = banco.inserir(pedido);
        LOG.info("Compra {} gravada no MongoDB com status CRIADA (R$ {})", id, pedido.valorPagamento());
        ServidorHttp.responderJson(troca, 201, Map.of("id", id));
    }

    private static String finalDoCartao(String cartao) {
        String digitos = cartao == null ? "" : cartao.replaceAll("\\D", "");
        return digitos.length() <= 4 ? digitos : digitos.substring(digitos.length() - 4);
    }
}
