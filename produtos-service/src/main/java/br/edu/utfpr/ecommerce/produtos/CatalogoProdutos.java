package br.edu.utfpr.ecommerce.produtos;

import br.edu.utfpr.ecommerce.comum.ItemCompra;
import br.edu.utfpr.ecommerce.comum.Json;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CatalogoProdutos {

    private static final Logger LOG = LoggerFactory.getLogger(CatalogoProdutos.class);

    private final Map<String, Produto> produtos = new LinkedHashMap<>();

    public CatalogoProdutos() {
        Json.lerListaDoRecurso("produtos.json", Produto.class).forEach(p -> produtos.put(p.id(), p));
        LOG.info("{} produtos carregados de produtos.json", produtos.size());
    }

    public synchronized List<Produto> listar() {
        return new ArrayList<>(produtos.values());
    }

    public synchronized Optional<Produto> buscar(String id) {
        return Optional.ofNullable(produtos.get(id));
    }

    public synchronized void baixarEstoque(ItemCompra item) {
        Produto produto = buscar(item.produtoId())
                .orElseThrow(() -> new IllegalArgumentException("Produto " + item.produtoId() + " não existe"));
        int restante = produto.estoque() - item.quantidade();
        if (restante < 0) {
            LOG.warn("Estoque insuficiente de {}: havia {}, pedido {}", produto.nome(), produto.estoque(), item.quantidade());
            restante = 0;
        }
        produtos.put(produto.id(), produto.comEstoque(restante));
        LOG.info("Estoque de {} baixado de {} para {}", produto.nome(), produto.estoque(), restante);
    }
}
