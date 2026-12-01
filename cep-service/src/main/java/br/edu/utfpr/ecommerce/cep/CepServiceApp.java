package br.edu.utfpr.ecommerce.cep;

import br.edu.utfpr.ecommerce.comum.Endereco;
import br.edu.utfpr.ecommerce.comum.Json;
import br.edu.utfpr.ecommerce.comum.ServidorHttp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CepServiceApp {

    private static final Logger LOG = LoggerFactory.getLogger(CepServiceApp.class);
    private static final int PORTA = 8082;

    public static void main(String[] args) {
        Map<String, Endereco> enderecos = Json.lerListaDoRecurso("enderecos.json", Endereco.class).stream()
                .collect(Collectors.toMap(Endereco::cep, Function.identity()));
        LOG.info("{} endereços carregados de enderecos.json", enderecos.size());

        new ServidorHttp(PORTA)
                .rota("/cep", troca -> {
                    String cep = ServidorHttp.ultimoSegmento(troca).replaceAll("\\D", "");
                    Endereco endereco = enderecos.get(cep);
                    if (endereco == null) {
                        LOG.warn("CEP {} não encontrado", cep);
                        ServidorHttp.responderJson(troca, 404, Map.of("erro", "CEP não encontrado"));
                        return;
                    }
                    LOG.info("CEP {} -> {}, {}", cep, endereco.logradouro(), endereco.cidade());
                    ServidorHttp.responderJson(troca, 200, endereco);
                })
                .iniciar("CEP Service");
    }
}
