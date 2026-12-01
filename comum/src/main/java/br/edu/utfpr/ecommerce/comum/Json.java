package br.edu.utfpr.ecommerce.comum;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

public final class Json {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private Json() {
    }

    public static byte[] paraBytes(Object objeto) {
        try {
            return MAPPER.writeValueAsBytes(objeto);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static <T> T ler(byte[] conteudo, Class<T> tipo) {
        try {
            return MAPPER.readValue(conteudo, tipo);
        } catch (IOException e) {
            throw new IllegalArgumentException("JSON inválido para " + tipo.getSimpleName(), e);
        }
    }

    public static <T> List<T> lerListaDoRecurso(String recurso, Class<T> tipo) {
        CollectionType tipoLista = MAPPER.getTypeFactory().constructCollectionType(List.class, tipo);
        try (InputStream entrada = Json.class.getClassLoader().getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new IllegalStateException("Arquivo " + recurso + " não encontrado no classpath");
            }
            return MAPPER.readValue(entrada, tipoLista);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
