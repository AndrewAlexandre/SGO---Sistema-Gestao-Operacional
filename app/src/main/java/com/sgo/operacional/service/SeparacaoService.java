package com.sgo.operacional.service;

import com.sgo.operacional.model.ItemPedido;
import com.sgo.operacional.model.Pedido;
import com.sgo.operacional.repository.PedidoRepository;

public class SeparacaoService {

    public enum ResultadoLeitura {
        PRODUTO_VALIDO,
        PRODUTO_DIVERGENTE,
        QUANTIDADE_COMPLETA,
        PEDIDO_FINALIZADO,
        CODIGO_INVALIDO,
        QUANTIDADES_REGISTRADAS,
        QUANTIDADE_INVALIDA
    }

    private final PedidoRepository pedidoRepository;

    public SeparacaoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    // Método antigo mantido para compatibilidade
    public ResultadoLeitura conferirCodigo(
            int idPedido, String codigoBarras) {

        if (codigoBarras == null || codigoBarras.trim().isEmpty()) {
            return ResultadoLeitura.CODIGO_INVALIDO;
        }

        Pedido pedido = pedidoRepository.buscarPorId(idPedido);

        if (pedido == null) {
            return ResultadoLeitura.CODIGO_INVALIDO;
        }

        if (pedido.getStatus().equals("concluido")) {
            return ResultadoLeitura.PEDIDO_FINALIZADO;
        }

        for (ItemPedido item : pedido.getItens()) {

            if (item.getProduto().getCodigoBarras()
                    .equals(codigoBarras.trim())) {

                if (!item.possuiQuantidadePendente()) {
                    return ResultadoLeitura.QUANTIDADE_COMPLETA;
                }

                int novaQuantidade =
                        item.getQuantidadeSeparada() + 1;

                boolean atualizado = pedidoRepository.atualizarQuantidades(
                        item.getIdItem(),
                        novaQuantidade,
                        item.getQuantidadeFaltante()
                );

                if (!atualizado) {
                    return ResultadoLeitura.QUANTIDADE_INVALIDA;
                }

                if (pedido.getStatus().equals("pendente")) {
                    pedidoRepository.atualizarStatus(
                            idPedido, "em_separacao");
                }

                return ResultadoLeitura.PRODUTO_VALIDO;
            }
        }

        return ResultadoLeitura.PRODUTO_DIVERGENTE;
    }

    // Novo método: registra as quantidades separadas e faltantes
    public ResultadoLeitura registrarQuantidades(
            int idPedido,
            String codigoBarras,
            int quantidadeSeparada,
            int quantidadeFaltante) {

        if (codigoBarras == null || codigoBarras.trim().isEmpty()) {
            return ResultadoLeitura.CODIGO_INVALIDO;
        }

        if (quantidadeSeparada < 0 || quantidadeFaltante < 0) {
            return ResultadoLeitura.QUANTIDADE_INVALIDA;
        }

        if ((long) quantidadeSeparada + quantidadeFaltante == 0) {
            return ResultadoLeitura.QUANTIDADE_INVALIDA;
        }

        Pedido pedido = pedidoRepository.buscarPorId(idPedido);

        if (pedido == null) {
            return ResultadoLeitura.CODIGO_INVALIDO;
        }

        if (pedido.getStatus().equals("concluido")) {
            return ResultadoLeitura.PEDIDO_FINALIZADO;
        }

        for (ItemPedido item : pedido.getItens()) {

            if (item.getProduto().getCodigoBarras()
                    .equals(codigoBarras.trim())) {

                if (!item.possuiQuantidadePendente()) {
                    return ResultadoLeitura.QUANTIDADE_COMPLETA;
                }

                long totalInformado =
                        (long) quantidadeSeparada + quantidadeFaltante;

                if (totalInformado > item.getQuantidadeSolicitada()) {
                    return ResultadoLeitura.QUANTIDADE_INVALIDA;
                }

                boolean atualizado = pedidoRepository.atualizarQuantidades(
                        item.getIdItem(),
                        quantidadeSeparada,
                        quantidadeFaltante
                );

                if (!atualizado) {
                    return ResultadoLeitura.QUANTIDADE_INVALIDA;
                }

                if (pedido.getStatus().equals("pendente")) {
                    pedidoRepository.atualizarStatus(
                            idPedido, "em_separacao");
                }

                return ResultadoLeitura.QUANTIDADES_REGISTRADAS;
            }
        }

        return ResultadoLeitura.PRODUTO_DIVERGENTE;
    }

    // Finaliza o pedido quando todos os itens estiverem contabilizados
    public boolean finalizarPedido(int idPedido) {

        Pedido pedido = pedidoRepository.buscarPorId(idPedido);

        if (pedido == null || !pedido.todosItensSeparados()) {
            return false;
        }

        pedidoRepository.atualizarStatus(idPedido, "concluido");

        return true;
    }
}