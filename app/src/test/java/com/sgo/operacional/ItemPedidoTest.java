package com.sgo.operacional;

import com.sgo.operacional.model.ItemPedido;

import org.junit.Test;

import static org.junit.Assert.*;

public class ItemPedidoTest {

    @Test
    public void deveCalcularQuantidadePendente() {
        ItemPedido item = new ItemPedido(1, null, 10);
        item.restaurarQuantidades(4, 2);

        assertEquals(4, item.getQuantidadePendente());
    }

    @Test
    public void deveIncrementarQuantidadeSeparada() {
        ItemPedido item = new ItemPedido(1, null, 10);

        assertTrue(item.incrementarQuantidade());
        assertEquals(1, item.getQuantidadeSeparada());
    }

    @Test
    public void naoDeveIncrementarQuandoNaoHouverPendente() {
        ItemPedido item = new ItemPedido(1, null, 5);
        item.restaurarQuantidades(3, 2);

        assertFalse(item.incrementarQuantidade());
        assertEquals(3, item.getQuantidadeSeparada());
    }

    @Test
    public void naoDeveAceitarQuantidadesNegativas() {
        ItemPedido item = new ItemPedido(1, null, 10);
        item.restaurarQuantidades(-2, 3);

        assertEquals(0, item.getQuantidadeSeparada());
        assertEquals(0, item.getQuantidadeFaltante());
    }

    @Test
    public void naoDeveUltrapassarQuantidadeSolicitada() {
        ItemPedido item = new ItemPedido(1, null, 10);
        item.restaurarQuantidades(6, 2);
        item.restaurarQuantidades(8, 3);

        assertEquals(6, item.getQuantidadeSeparada());
        assertEquals(2, item.getQuantidadeFaltante());
    }

    @Test
    public void deveRestaurarQuantidadeSeparada() {
        ItemPedido item = new ItemPedido(1, null, 10);
        item.restaurarQuantidade(5);

        assertEquals(5, item.getQuantidadeSeparada());
        assertEquals(0, item.getQuantidadeFaltante());
    }

    @Test
    public void deveIdentificarSeExisteQuantidadePendente() {
        ItemPedido item = new ItemPedido(1, null, 10);

        assertTrue(item.possuiQuantidadePendente());

        item.restaurarQuantidades(7, 3);

        assertFalse(item.possuiQuantidadePendente());
    }
}