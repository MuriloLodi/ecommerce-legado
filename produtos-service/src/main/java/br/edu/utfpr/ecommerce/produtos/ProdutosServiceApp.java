package br.edu.utfpr.ecommerce.produtos;

import br.edu.utfpr.ecommerce.comum.Filas;
import br.edu.utfpr.ecommerce.comum.Mensageria;
import br.edu.utfpr.ecommerce.comum.Pedido;
import br.edu.utfpr.ecommerce.comum.ServidorHttp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class ProdutosServiceApp {

    private static final Logger LOG = LoggerFactory.getLogger(ProdutosServiceApp.class);
    private static final int PORTA = 8081;

    public static void main(String[] args) {
        CatalogoProdutos catalogo = new CatalogoProdutos();
        Mensageria mensageria = new Mensageria("produtos-service");

        new ServidorHttp(PORTA)
                .rota("/produtos", troca -> {
                    String id = ServidorHttp.ultimoSegmento(troca);
                    if (id.equals("produtos")) {
                        ServidorHttp.responderJson(troca, 200, catalogo.listar());
                        return;
                    }
                    var produto = catalogo.buscar(id);
                    if (produto.isPresent()) {
                        ServidorHttp.responderJson(troca, 200, produto.get());
                    } else {
                        ServidorHttp.responderJson(troca, 404, Map.of("erro", "Produto não encontrado"));
                    }
                })
                .iniciar("Produtos Service");

        mensageria.consumir(Filas.ESTOQUE, Pedido.class, pedido -> {
            LOG.info("Baixando estoque da compra {}", pedido.compraId());
            pedido.itens().forEach(catalogo::baixarEstoque);
            mensageria.publicar(Filas.COMPRA_CONCLUIDA, pedido);
        });
    }
}
