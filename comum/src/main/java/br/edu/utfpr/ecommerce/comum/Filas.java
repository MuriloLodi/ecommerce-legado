package br.edu.utfpr.ecommerce.comum;

import com.rabbitmq.client.Channel;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public final class Filas {

    public static final String PAGAMENTO = "fila.pagamento";
    public static final String PAGAMENTO_DLQ = "fila.pagamento.dlq";
    public static final String ESTOQUE = "fila.estoque";
    public static final String ENTREGA = "fila.entrega";
    public static final String FISCAL = "fila.fiscal";
    public static final String EMAIL = "fila.email";
    public static final String COMPRA_CONCLUIDA = "fila.compra.concluida";

    private static final List<String> FILAS_SIMPLES = List.of(PAGAMENTO_DLQ, ESTOQUE, ENTREGA, FISCAL, EMAIL, COMPRA_CONCLUIDA);

    private Filas() {
    }

    public static void declarar(Channel canal) throws IOException {
        for (String fila : FILAS_SIMPLES) {
            canal.queueDeclare(fila, true, false, false, null);
        }
        canal.queueDeclare(PAGAMENTO, true, false, false, Map.of(
                "x-dead-letter-exchange", "",
                "x-dead-letter-routing-key", PAGAMENTO_DLQ));
    }
}
