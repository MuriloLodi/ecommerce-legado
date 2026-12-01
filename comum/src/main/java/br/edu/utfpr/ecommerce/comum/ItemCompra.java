package br.edu.utfpr.ecommerce.comum;

import java.math.BigDecimal;

public record ItemCompra(String produtoId, String nome, int quantidade, BigDecimal precoUnitario) {

    public BigDecimal subtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
