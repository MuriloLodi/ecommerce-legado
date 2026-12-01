package br.edu.utfpr.ecommerce.loja;

import br.edu.utfpr.ecommerce.comum.Endereco;

import java.math.BigDecimal;
import java.util.List;

public record SolicitacaoCompra(String cliente, String email, String cartao, List<ItemEscolhido> itens,
                                Endereco endereco, BigDecimal valorPagamento) {

    public record ItemEscolhido(String produtoId, int quantidade) {
    }
}
