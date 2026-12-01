package br.edu.utfpr.ecommerce.entrega;

import br.edu.utfpr.ecommerce.comum.Email;
import br.edu.utfpr.ecommerce.comum.Filas;
import br.edu.utfpr.ecommerce.comum.Mensageria;
import br.edu.utfpr.ecommerce.comum.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public class EntregaServiceApp {

    private static final Logger LOG = LoggerFactory.getLogger(EntregaServiceApp.class);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        Mensageria mensageria = new Mensageria("entrega-service");

        mensageria.consumir(Filas.ENTREGA, Pedido.class, pedido -> {
            String rastreio = "BR" + ThreadLocalRandom.current().nextInt(100_000_000, 999_999_999) + "TL";
            String previsao = LocalDate.now().plusDays(pedido.endereco().uf().equals("PR") ? 3 : 7).format(DATA);
            LOG.info("Compra {} liberada para entrega em {} | rastreio {}", pedido.compraId(), pedido.endereco().cidade(), rastreio);

            mensageria.publicar(Filas.EMAIL, new Email(pedido.compraId(), pedido.email(),
                    "Seu pedido está a caminho",
                    "Entrega em " + pedido.endereco().formatado() + ". Rastreio " + rastreio + ", previsão " + previsao + "."));
        });
    }
}
