package br.edu.utfpr.ecommerce.comum;

import java.math.BigDecimal;
import java.util.List;

public record Pedido(String compraId, String cliente, String email, String cartaoFinal,
                     List<ItemCompra> itens, Endereco endereco, BigDecimal valorPagamento) {

    public BigDecimal totalItens() {
        return itens.stream().map(ItemCompra::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
