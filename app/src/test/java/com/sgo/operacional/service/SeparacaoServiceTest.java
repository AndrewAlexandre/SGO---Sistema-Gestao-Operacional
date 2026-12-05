package com.sgo.operacional.service;

import com.sgo.operacional.model.ItemPedido;
import com.sgo.operacional.model.Pedido;
import com.sgo.operacional.model.Produto;
import com.sgo.operacional.repository.PedidoRepository;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class SeparacaoServiceTest {

    private SeparacaoService service;
    private FakePedidoRepository repositorio;
    private Pedido pedido;

    private static final String CODIGO = "789100000012";

    @Before
    public void configurar() {

        Produto produto = new Produto(
                1,
                CODIGO,
                "Parafuso sextavado 8mm"
        );

        ItemPedido item = new ItemPedido(
                1,
                produto,
                10
        );

        pedido = new Pedido(1, "PED001");
        pedido.adicionarItem(item);

        repositorio = new FakePedidoRepository(pedido);
        service = new SeparacaoService(repositorio);
    }

    @Test
    public void deveAceitarCodigoValido() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.PRODUTO_VALIDO,
                service.conferirCodigo(1, CODIGO)
        );
    }

    @Test
    public void deveRejeitarCodigoVazio() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.CODIGO_INVALIDO,
                service.conferirCodigo(1, " ")
        );
    }

    @Test
    public void deveRejeitarPedidoInexistente() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.CODIGO_INVALIDO,
                service.conferirCodigo(99, CODIGO)
        );
    }

    @Test
    public void deveIdentificarProdutoDivergente() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.PRODUTO_DIVERGENTE,
                service.conferirCodigo(1, "CODIGO-ERRADO")
        );
    }

    @Test
    public void deveAtualizarStatusAoIniciarSeparacao() {

        service.conferirCodigo(1, CODIGO);

        assertEquals("em_separacao", pedido.getStatus());
    }

    @Test
    public void deveRejeitarQuantidadeNegativa() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.QUANTIDADE_INVALIDA,
                service.registrarQuantidades(1, CODIGO, -1, 2)
        );
    }

    @Test
    public void deveRejeitarQuantidadesZeradas() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.QUANTIDADE_INVALIDA,
                service.registrarQuantidades(1, CODIGO, 0, 0)
        );
    }

    @Test
    public void deveRejeitarTotalAcimaDoSolicitado() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.QUANTIDADE_INVALIDA,
                service.registrarQuantidades(1, CODIGO, 8, 3)
        );
    }

    @Test
    public void deveRegistrarQuantidadesCorretamente() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.QUANTIDADES_REGISTRADAS,
                service.registrarQuantidades(1, CODIGO, 6, 4)
        );

        ItemPedido item = pedido.getItens().get(0);

        assertEquals(6, item.getQuantidadeSeparada());
        assertEquals(4, item.getQuantidadeFaltante());
    }

    @Test
    public void deveRejeitarPedidoFinalizado() {

        pedido.restaurarStatus("concluido");

        assertEquals(
                SeparacaoService.ResultadoLeitura.PEDIDO_FINALIZADO,
                service.registrarQuantidades(1, CODIGO, 5, 5)
        );
    }

    @Test
    public void deveRejeitarCodigoNulo() {

        assertEquals(
                SeparacaoService.ResultadoLeitura.CODIGO_INVALIDO,
                service.registrarQuantidades(1, null, 5, 5)
        );
    }

    @Test
    public void naoDeveFinalizarPedidoComPendencias() {

        assertFalse(service.finalizarPedido(1));
        assertEquals("pendente", pedido.getStatus());
    }

    @Test
    public void deveFinalizarPedidoQuandoTodosItensEstiveremContabilizados() {

        pedido.getItens().get(0).restaurarQuantidades(7, 3);

        assertTrue(service.finalizarPedido(1));
        assertEquals("concluido", pedido.getStatus());
    }

    @Test
    public void naoDeveFinalizarPedidoInexistente() {

        assertFalse(service.finalizarPedido(99));
    }

    // Repositório falso utilizado somente nos testes
    private static class FakePedidoRepository extends PedidoRepository {

        private final Pedido pedido;
        private boolean permitirAtualizacao = true;

        FakePedidoRepository(Pedido pedido) {
            super(null);
            this.pedido = pedido;
        }

        @Override
        public Pedido buscarPorId(int idPedido) {
            return pedido.getIdPedido() == idPedido ? pedido : null;
        }

        @Override
        public boolean atualizarQuantidades(
                int idItem,
                int separada,
                int faltante) {

            if (!permitirAtualizacao
                    || separada < 0
                    || faltante < 0) {
                return false;
            }

            for (ItemPedido item : pedido.getItens()) {

                if (item.getIdItem() == idItem) {

                    if ((long) separada + faltante
                            > item.getQuantidadeSolicitada()) {
                        return false;
                    }

                    item.restaurarQuantidades(separada, faltante);
                    return true;
                }
            }

            return false;
        }

        @Override
        public void atualizarStatus(int idPedido, String status) {
            pedido.restaurarStatus(status);
        }
    }
}