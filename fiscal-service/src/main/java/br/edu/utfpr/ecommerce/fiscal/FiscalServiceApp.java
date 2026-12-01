package br.edu.utfpr.ecommerce.fiscal;

import br.edu.utfpr.ecommerce.comum.Email;
import br.edu.utfpr.ecommerce.comum.Filas;
import br.edu.utfpr.ecommerce.comum.ItemCompra;
import br.edu.utfpr.ecommerce.comum.Mensageria;
import br.edu.utfpr.ecommerce.comum.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class FiscalServiceApp {

    private static final Logger LOG = LoggerFactory.getLogger(FiscalServiceApp.class);
    private static final AtomicInteger PROXIMA_NOTA = new AtomicInteger(1000);

    public static void main(String[] args) {
        Mensageria mensageria = new Mensageria("fiscal-service");

        mensageria.consumir(Filas.FISCAL, Pedido.class, pedido -> {
            int numeroNota = PROXIMA_NOTA.incrementAndGet();
            String itens = pedido.itens().stream()
                    .map(FiscalServiceApp::linha)
                    .collect(Collectors.joining("; "));
            LOG.info("NF-e {} emitida para a compra {} | total R$ {}", numeroNota, pedido.compraId(), pedido.totalItens());

            mensageria.publicar(Filas.EMAIL, new Email(pedido.compraId(), pedido.email(),
                    "Nota fiscal " + numeroNota,
                    "NF-e " + numeroNota + ": " + itens + ". Total R$ " + pedido.totalItens() + "."));
        });
    }

    private static String linha(ItemCompra item) {
        return item.quantidade() + "x " + item.nome() + " = R$ " + item.subtotal();
    }
}
