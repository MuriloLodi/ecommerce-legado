package br.edu.utfpr.ecommerce.gerenciador;

import br.edu.utfpr.ecommerce.comum.BancoCompras;
import br.edu.utfpr.ecommerce.comum.Email;
import br.edu.utfpr.ecommerce.comum.Filas;
import br.edu.utfpr.ecommerce.comum.Mensageria;
import br.edu.utfpr.ecommerce.comum.Pedido;
import br.edu.utfpr.ecommerce.comum.StatusCompra;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GerenciadorEventosApp {

    private static final Logger LOG = LoggerFactory.getLogger(GerenciadorEventosApp.class);

    private final BancoCompras banco = new BancoCompras();
    private final Mensageria mensageria = new Mensageria("gerenciador-eventos");

    public static void main(String[] args) {
        new GerenciadorEventosApp().iniciar();
    }

    private void iniciar() {
        mensageria.consumir(Filas.PAGAMENTO_DLQ, Pedido.class, this::pagamentoRecusado);
        mensageria.consumir(Filas.COMPRA_CONCLUIDA, Pedido.class, this::compraConcluida);
        banco.observarNovasCompras(this::novaCompra);
    }

    private void novaCompra(Pedido pedido) {
        LOG.info("Evento do MongoDB: nova compra {} de {} no valor de R$ {}",
                pedido.compraId(), pedido.cliente(), pedido.valorPagamento());
        mensageria.publicar(Filas.EMAIL, new Email(pedido.compraId(), pedido.email(),
                "Recebemos sua compra",
                "Olá, " + pedido.cliente() + "! Sua compra com " + pedido.itens().size() + " item(ns) foi recebida."));
        banco.atualizarStatus(pedido.compraId(), StatusCompra.AGUARDANDO_PAGAMENTO, "Enviada para o Pagamento Service");
        mensageria.publicar(Filas.PAGAMENTO, pedido);
    }

    private void pagamentoRecusado(Pedido pedido) {
        LOG.warn("Compra {} veio da DLQ: pagamento recusado", pedido.compraId());
        banco.atualizarStatus(pedido.compraId(), StatusCompra.PAGAMENTO_RECUSADO,
                "Pagamento de R$ " + pedido.valorPagamento() + " recusado");
        mensageria.publicar(Filas.EMAIL, new Email(pedido.compraId(), pedido.email(),
                "Pagamento recusado",
                "Não conseguimos aprovar o pagamento de R$ " + pedido.valorPagamento() + "."));
    }

    private void compraConcluida(Pedido pedido) {
        banco.atualizarStatus(pedido.compraId(), StatusCompra.CONCLUIDA, "Nota fiscal emitida e estoque baixado");
    }
}
