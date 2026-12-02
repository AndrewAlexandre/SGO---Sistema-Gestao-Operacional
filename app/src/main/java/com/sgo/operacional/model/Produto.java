package com.sgo.operacional.model;

public class Produto {

    private int idProduto;
    private String codigoBarras;
    private String descricao;

    // Endereço de armazenagem
    private String rua;
    private String lado;
    private int posicao;
    private int andar;

    // Construtor original: mantido para compatibilidade
    public Produto(int idProduto, String codigoBarras, String descricao) {

        this.idProduto = idProduto;
        this.codigoBarras = codigoBarras;
        this.descricao = descricao;
    }

    // Novo construtor: produto com endereço
    public Produto(int idProduto, String codigoBarras, String descricao,
                   String rua, String lado, int posicao, int andar) {

        this.idProduto = idProduto;
        this.codigoBarras = codigoBarras;
        this.descricao = descricao;
        this.rua = rua;
        this.lado = lado;
        this.posicao = posicao;
        this.andar = andar;
    }

    public int getIdProduto() {
        return idProduto;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getRua() {
        return rua;
    }

    public String getLado() {
        return lado;
    }

    public int getPosicao() {
        return posicao;
    }

    public int getAndar() {
        return andar;
    }

    // Retorna o endereço em formato compacto
    public String getEnderecoFormatado() {

        if (rua == null || lado == null) {
            return "Endereço não cadastrado";
        }

        String identificacaoLado = lado.equals("impar") ? "I" : "P";

        return String.format(
                java.util.Locale.ROOT,
                "%s-%s-%02d-%02d",
                rua,
                identificacaoLado,
                posicao,
                andar
        );
    }
}