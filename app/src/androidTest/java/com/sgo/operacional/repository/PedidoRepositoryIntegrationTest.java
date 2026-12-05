package com.sgo.operacional.repository;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.sgo.operacional.database.BancoDados;
import com.sgo.operacional.model.ItemPedido;
import com.sgo.operacional.model.Pedido;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class PedidoRepositoryIntegrationTest {

    private static final String BANCO_TESTE =
            "sgo_teste_integracao.db";

    private Context context;
    private BancoDados bancoDados;
    private PedidoRepository repository;

    @Before
    public void prepararTeste() {

        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Remove somente o banco exclusivo de testes.
        context.deleteDatabase(BANCO_TESTE);

        // Abre o banco isolado.
        bancoDados = new BancoDados(context, BANCO_TESTE);

        repository = new PedidoRepository(bancoDados);
    }

    @After
    public void finalizarTeste() {

        if (bancoDados != null) {
            bancoDados.close();
        }

        // Limpa somente o banco de testes.
        context.deleteDatabase(BANCO_TESTE);
    }

    @Test
    public void deveConsultarPedidoNoBancoDeDados() {

        Pedido pedido = repository.buscarPorId(1);

        assertNotNull("O pedido deveria existir", pedido);

        assertEquals("0248", pedido.getCodigoPedido());

        assertEquals(2, pedido.getItens().size());
    }

    @Test
    public void deveAtualizarEManterQuantidadesGravadas() {

        Pedido pedido = repository.buscarPorId(1);

        assertNotNull(pedido);

        ItemPedido item = pedido.getItens().get(0);

        boolean atualizado = repository.atualizarQuantidades(
                item.getIdItem(),
                6,
                4
        );

        assertTrue("A atualização deveria ser realizada", atualizado);

        // Fecha a conexão anterior.
        bancoDados.close();

        // Reabre o mesmo banco de testes.
        bancoDados = new BancoDados(context, BANCO_TESTE);

        repository = new PedidoRepository(bancoDados);

        Pedido pedidoReaberto = repository.buscarPorId(1);

        assertNotNull(pedidoReaberto);

        ItemPedido itemReaberto = pedidoReaberto.getItens().get(0);

        assertEquals(6, itemReaberto.getQuantidadeSeparada());

        assertEquals(4, itemReaberto.getQuantidadeFaltante());
    }

    @Test
    public void deveListarOsDezPedidosCadastrados() {

        assertEquals(10, repository.listarPedidos().size());
    }

    @Test
    public void deveRejeitarQuantidadeAcimaDoSolicitado() {

        Pedido pedido = repository.buscarPorId(1);

        assertNotNull(pedido);

        ItemPedido item = pedido.getItens().get(0);

        boolean atualizado = repository.atualizarQuantidades(
                item.getIdItem(),
                8,
                3
        );

        assertFalse(
                "O sistema não deve aceitar mais unidades do que o solicitado",
                atualizado
        );
    }
}