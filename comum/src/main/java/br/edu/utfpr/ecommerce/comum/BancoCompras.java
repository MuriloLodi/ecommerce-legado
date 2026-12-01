package br.edu.utfpr.ecommerce.comum;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class BancoCompras {

    private static final Logger LOG = LoggerFactory.getLogger(BancoCompras.class);
    private static final String URI_PADRAO = "mongodb://localhost:27017/?directConnection=true";

    private final MongoCollection<Document> compras;

    public BancoCompras() {
        String uri = Optional.ofNullable(System.getenv("MONGO_URI")).orElse(URI_PADRAO);
        MongoClient cliente = MongoClients.create(uri);
        this.compras = cliente.getDatabase("ecommerce").getCollection("compras");
        LOG.info("Conectado ao MongoDB em {}", uri);
    }

    public String inserir(Pedido pedido) {
        ObjectId id = new ObjectId();
        compras.insertOne(new Document("_id", id)
                .append("cliente", pedido.cliente())
                .append("email", pedido.email())
                .append("cartaoFinal", pedido.cartaoFinal())
                .append("itens", pedido.itens().stream().map(BancoCompras::itemParaDocumento).toList())
                .append("endereco", enderecoParaDocumento(pedido.endereco()))
                .append("valorPagamento", new Decimal128(pedido.valorPagamento()))
                .append("status", StatusCompra.CRIADA.name())
                .append("historico", List.of(registro(StatusCompra.CRIADA, "Compra registrada pela Loja Web"))));
        return id.toHexString();
    }

    public void atualizarStatus(String compraId, StatusCompra status, String detalhe) {
        compras.updateOne(Filters.eq("_id", new ObjectId(compraId)), Updates.combine(
                Updates.set("status", status.name()),
                Updates.push("historico", registro(status, detalhe))));
        LOG.info("Compra {} atualizada para {}", compraId, status);
    }

    public Optional<Map<String, Object>> resumo(String compraId) {
        if (!ObjectId.isValid(compraId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(compras.find(Filters.eq("_id", new ObjectId(compraId))).first())
                .map(documento -> {
                    Map<String, Object> resumo = new LinkedHashMap<>();
                    resumo.put("id", compraId);
                    resumo.put("status", documento.getString("status"));
                    resumo.put("historico", documento.getList("historico", Document.class));
                    return resumo;
                });
    }

    public void observarNovasCompras(Consumer<Pedido> aoInserir) {
        LOG.info("Observando o change stream da coleção 'compras'");
        compras.watch(List.of(Aggregates.match(Filters.eq("operationType", "insert"))))
                .forEach(evento -> aoInserir.accept(paraPedido(evento.getFullDocument())));
    }

    private static Pedido paraPedido(Document documento) {
        Document endereco = documento.get("endereco", Document.class);
        return new Pedido(
                documento.getObjectId("_id").toHexString(),
                documento.getString("cliente"),
                documento.getString("email"),
                documento.getString("cartaoFinal"),
                documento.getList("itens", Document.class).stream()
                        .map(item -> new ItemCompra(
                                item.getString("produtoId"),
                                item.getString("nome"),
                                item.getInteger("quantidade"),
                                decimal(item, "precoUnitario")))
                        .toList(),
                new Endereco(
                        endereco.getString("cep"),
                        endereco.getString("logradouro"),
                        endereco.getString("numero"),
                        endereco.getString("bairro"),
                        endereco.getString("cidade"),
                        endereco.getString("uf")),
                decimal(documento, "valorPagamento"));
    }

    private static Document itemParaDocumento(ItemCompra item) {
        return new Document("produtoId", item.produtoId())
                .append("nome", item.nome())
                .append("quantidade", item.quantidade())
                .append("precoUnitario", new Decimal128(item.precoUnitario()));
    }

    private static Document enderecoParaDocumento(Endereco endereco) {
        return new Document("cep", endereco.cep())
                .append("logradouro", endereco.logradouro())
                .append("numero", endereco.numero())
                .append("bairro", endereco.bairro())
                .append("cidade", endereco.cidade())
                .append("uf", endereco.uf());
    }

    private static Document registro(StatusCompra status, String detalhe) {
        return new Document("status", status.name()).append("detalhe", detalhe).append("em", new Date());
    }

    private static BigDecimal decimal(Document documento, String campo) {
        return documento.get(campo, Decimal128.class).bigDecimalValue();
    }
}
