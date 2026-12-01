package br.edu.utfpr.ecommerce.comum;

public record Endereco(String cep, String logradouro, String numero, String bairro, String cidade, String uf) {

    public String formatado() {
        return "%s, %s - %s, %s/%s - CEP %s".formatted(logradouro, numero, bairro, cidade, uf, cep);
    }
}
