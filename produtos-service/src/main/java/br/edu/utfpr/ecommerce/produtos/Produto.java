package br.edu.utfpr.ecommerce.produtos;

import java.math.BigDecimal;

public record Produto(String id, String nome, BigDecimal preco, int estoque) {

    public Produto comEstoque(int novoEstoque) {
        return new Produto(id, nome, preco, novoEstoque);
    }
}
