package br.edu.utfpr.ecommerce.pagamento;

import br.edu.utfpr.ecommerce.comum.Email;
import br.edu.utfpr.ecommerce.comum.Filas;
import br.edu.utfpr.ecommerce.comum.Mensageria;
import br.edu.utfpr.ecommerce.comum.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class PagamentoServiceApp {

    private static final Logger LOG = LoggerFactory.getLogger(PagamentoServiceApp.class);

    public static void main(String[] args) {
        Mensageria mensageria = new Mensageria("pagamento-service");

        mensageria.consumir(Filas.PAGAMENTO, Pedido.class, pedido -> {
            LOG.info("Processando pagamento da compra {}: R$ {} no cartão final {}",
                    pedido.compraId(), pedido.valorPagamento(), pedido.cartaoFinal());

            if (pedido.valorPagamento().signum() < 0) {
                throw new IllegalArgumentException("Valor negativo (R$ " + pedido.valorPagamento() + ") na compra " + pedido.compraId());
            }

            String transacao = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            LOG.info("Pagamento da compra {} aprovado, transação {}", pedido.compraId(), transacao);

            mensageria.publicar(Filas.EMAIL, new Email(pedido.compraId(), pedido.email(),
                    "Pagamento aprovado",
                    "Pagamento de R$ " + pedido.valorPagamento() + " aprovado. Transação " + transacao + "."));
            mensageria.publicar(Filas.FISCAL, pedido);
            mensageria.publicar(Filas.ESTOQUE, pedido);
            mensageria.publicar(Filas.ENTREGA, pedido);
        });
    }
}
