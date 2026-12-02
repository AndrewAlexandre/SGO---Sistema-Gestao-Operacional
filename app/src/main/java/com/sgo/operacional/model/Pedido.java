package com.sgo.operacional.model;

import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private int idPedido;
    private String codigoPedido;
    private String status;
    private List<ItemPedido> itens;

    public Pedido(int idPedido, String codigoPedido) {
        this.idPedido = idPedido;
        this.codigoPedido = codigoPedido;
        this.status = "pendente";
        this.itens = new ArrayList<>();
    }

    public int getIdPedido() {
        return idPedido;
    }

    public String getCodigoPedido() {
        return codigoPedido;
    }

    public String getStatus() {
        return status;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void adicionarItem(ItemPedido item) {
        itens.add(item);
    }

    public void adicionarItens(List<ItemPedido> novosItens) {
        itens.addAll(novosItens);
    }

    public void iniciarSeparacao() {
        if (status.equals("pendente")) {
            status = "em_separacao";
        }
    }

    public void restaurarStatus(String novoStatus) {
        if (novoStatus.equals("pendente")
                || novoStatus.equals("em_separacao")
                || novoStatus.equals("concluido")) {
            status = novoStatus;
        }
    }

    // Verifica se todas as quantidades foram contabilizadas
    public boolean todosItensSeparados() {

        if (itens.isEmpty()) {
            return false;
        }

        for (ItemPedido item : itens) {

            if (item.possuiQuantidadePendente()) {
                return false;
            }
        }

        return true;
    }

    // Finaliza o pedido somente quando todos os itens
    // estiverem completamente contabilizados
    public boolean finalizarPedido() {

        if (!todosItensSeparados()) {
            return false;
        }

        status = "concluido";

        return true;
    }
}