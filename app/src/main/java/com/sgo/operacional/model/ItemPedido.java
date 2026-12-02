package com.sgo.operacional.model;

public class ItemPedido {

    private int idItem;
    private Produto produto;
    private int quantidadeSolicitada;
    private int quantidadeSeparada;
    private int quantidadeFaltante;

    // Construtor original, mantido para compatibilidade
    public ItemPedido(
            int idItem,
            Produto produto,
            int quantidadeSolicitada) {

        this(idItem, produto, quantidadeSolicitada, 0, 0);
    }

    // Novo construtor com as quantidades já registradas
    public ItemPedido(
            int idItem,
            Produto produto,
            int quantidadeSolicitada,
            int quantidadeSeparada,
            int quantidadeFaltante) {

        this.idItem = idItem;
        this.produto = produto;
        this.quantidadeSolicitada = quantidadeSolicitada;

        restaurarQuantidades(
                quantidadeSeparada,
                quantidadeFaltante
        );
    }

    public int getIdItem() {
        return idItem;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidadeSolicitada() {
        return quantidadeSolicitada;
    }

    public int getQuantidadeSeparada() {
        return quantidadeSeparada;
    }

    public int getQuantidadeFaltante() {
        return quantidadeFaltante;
    }

    // Calcula o que ainda precisa ser contabilizado
    public int getQuantidadePendente() {
        return Math.max(
                0,
                quantidadeSolicitada
                        - quantidadeSeparada
                        - quantidadeFaltante
        );
    }

    // Verifica se ainda existe quantidade pendente
    public boolean possuiQuantidadePendente() {
        return getQuantidadePendente() > 0;
    }

    // Mantido para compatibilidade com a lógica anterior
    public boolean incrementarQuantidade() {

        if (!possuiQuantidadePendente()) {
            return false;
        }

        quantidadeSeparada++;

        return true;
    }

    // Restaura somente a quantidade separada
    public void restaurarQuantidade(int quantidade) {

        restaurarQuantidades(
                quantidade,
                quantidadeFaltante
        );
    }

    // Restaura as duas quantidades
    public void restaurarQuantidades(
            int separada,
            int faltante) {

        if (separada < 0 || faltante < 0) {
            return;
        }

        long total = (long) separada + faltante;

        if (total <= quantidadeSolicitada) {
            quantidadeSeparada = separada;
            quantidadeFaltante = faltante;
        }
    }
}