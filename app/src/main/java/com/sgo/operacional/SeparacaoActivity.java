package com.sgo.operacional;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.sgo.operacional.adapter.ItemPedidoAdapter;
import com.sgo.operacional.database.BancoDados;
import com.sgo.operacional.model.ItemPedido;
import com.sgo.operacional.model.Pedido;
import com.sgo.operacional.repository.PedidoRepository;
import com.sgo.operacional.service.SeparacaoService;

public class SeparacaoActivity extends Activity {

    private int idPedido;

    private BancoDados bancoDados;
    private PedidoRepository pedidoRepository;
    private SeparacaoService separacaoService;

    private TextView txtPedido;
    private TextView txtStatus;
    private TextView txtProdutoDescricao;
    private TextView txtProdutoCodigo;
    private TextView txtResumoAtual;
    private TextView txtResultado;

    private EditText campoCodigo;
    private EditText campoQuantidadeSeparada;
    private EditText campoQuantidadeFaltante;

    private LinearLayout painelProduto;

    private ListView listaItens;

    private Button btnConferir;
    private Button btnRegistrar;
    private Button btnFinalizar;

    private String codigoProdutoSelecionado;
    private int idItemSelecionado = -1;
    private int quantidadeSolicitadaSelecionada = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_separacao);

        idPedido = getIntent().getIntExtra("idPedido", -1);

        inicializarComponentes();

        bancoDados = new BancoDados(this);
        pedidoRepository = new PedidoRepository(bancoDados);
        separacaoService = new SeparacaoService(pedidoRepository);

        if (idPedido == -1) {
            Toast.makeText(
                    this,
                    "Pedido não identificado.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        btnConferir.setOnClickListener(v -> identificarProduto());

        btnRegistrar.setOnClickListener(v -> registrarQuantidades());

        btnFinalizar.setOnClickListener(v -> finalizarPedido());

        // Recebe ENTER enviado pelo leitor de código de barras.
        campoCodigo.setOnEditorActionListener((v, actionId, event) -> {

            boolean teclaEnter =
                    event != null
                            && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            && event.getAction() == KeyEvent.ACTION_DOWN;

            if (actionId == EditorInfo.IME_ACTION_DONE || teclaEnter) {
                identificarProduto();
                return true;
            }

            return false;
        });

        btnRegistrar.setEnabled(false);

        atualizarTela();
    }

    // Liga os componentes Java aos elementos do XML.
    private void inicializarComponentes() {

        txtPedido = findViewById(R.id.txtPedido);
        txtStatus = findViewById(R.id.txtStatus);

        txtProdutoDescricao = findViewById(R.id.txtProdutoDescricao);
        txtProdutoCodigo = findViewById(R.id.txtProdutoCodigo);
        txtResumoAtual = findViewById(R.id.txtResumoAtual);

        txtResultado = findViewById(R.id.txtResultado);

        campoCodigo = findViewById(R.id.campoCodigo);

        campoQuantidadeSeparada =
                findViewById(R.id.campoQuantidadeSeparada);

        campoQuantidadeFaltante =
                findViewById(R.id.campoQuantidadeFaltante);

        painelProduto = findViewById(R.id.painelProduto);

        listaItens = findViewById(R.id.listaItens);

        btnConferir = findViewById(R.id.btnConferir);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnFinalizar = findViewById(R.id.btnFinalizar);
    }

    // Identifica o produto dentro do pedido.
    private void identificarProduto() {

        String codigo = campoCodigo.getText().toString().trim();

        limparProdutoSelecionado();

        if (codigo.isEmpty()) {
            mostrarMensagem("Informe ou leia o código de barras.");
            campoCodigo.requestFocus();
            return;
        }

        Pedido pedido = pedidoRepository.buscarPorId(idPedido);

        if (pedido == null) {
            mostrarMensagem("Não foi possível localizar o pedido.");
            return;
        }

        if (pedido.getStatus().equals("concluido")) {
            mostrarMensagem("Este pedido já foi finalizado.");
            return;
        }

        for (ItemPedido item : pedido.getItens()) {

            if (item.getProduto().getCodigoBarras().equals(codigo)) {

                codigoProdutoSelecionado = codigo;
                idItemSelecionado = item.getIdItem();

                quantidadeSolicitadaSelecionada =
                        item.getQuantidadeSolicitada();

                txtProdutoDescricao.setText(
                        item.getProduto().getDescricao()
                );

                txtProdutoCodigo.setText(
                        "Código: " + item.getProduto().getCodigoBarras()
                );

                txtResumoAtual.setText(
                        "Solicitada: " + item.getQuantidadeSolicitada()
                                + " | Já separada: " + item.getQuantidadeSeparada()
                                + " | Já faltante: " + item.getQuantidadeFaltante()
                );

                painelProduto.setVisibility(LinearLayout.VISIBLE);

                if (!item.possuiQuantidadePendente()) {

                    mostrarMensagem(
                            "Este item já está completamente contabilizado."
                    );

                    btnRegistrar.setEnabled(false);
                    return;
                }

                btnRegistrar.setEnabled(true);

                mostrarMensagem(
                        "Produto identificado. Informe as quantidades totais."
                );

                campoQuantidadeSeparada.requestFocus();

                return;
            }
        }

        mostrarMensagem(
                "Produto divergente: este código não pertence ao pedido."
        );

        campoCodigo.selectAll();
        campoCodigo.requestFocus();
    }

    // Registra as quantidades separadas e faltantes.
    private void registrarQuantidades() {

        if (codigoProdutoSelecionado == null || idItemSelecionado == -1) {
            mostrarMensagem("Primeiro identifique um produto.");
            return;
        }

        String textoSeparada =
                campoQuantidadeSeparada.getText().toString().trim();

        String textoFaltante =
                campoQuantidadeFaltante.getText().toString().trim();

        int quantidadeSeparada;
        int quantidadeFaltante;

        try {

            quantidadeSeparada = textoSeparada.isEmpty()
                    ? 0 : Integer.parseInt(textoSeparada);

            quantidadeFaltante = textoFaltante.isEmpty()
                    ? 0 : Integer.parseInt(textoFaltante);

        } catch (NumberFormatException e) {

            mostrarMensagem("Informe quantidades inteiras válidas.");
            return;
        }

        if (quantidadeSeparada < 0 || quantidadeFaltante < 0) {
            mostrarMensagem("As quantidades não podem ser negativas.");
            return;
        }

        if ((long) quantidadeSeparada + quantidadeFaltante == 0) {
            mostrarMensagem(
                    "Informe pelo menos uma quantidade separada ou faltante."
            );
            return;
        }

        long totalInformado =
                (long) quantidadeSeparada + quantidadeFaltante;

        if (totalInformado > quantidadeSolicitadaSelecionada) {

            mostrarMensagem(
                    "A soma das quantidades ultrapassa o solicitado."
            );

            return;
        }

        SeparacaoService.ResultadoLeitura resultado =
                separacaoService.registrarQuantidades(
                        idPedido,
                        codigoProdutoSelecionado,
                        quantidadeSeparada,
                        quantidadeFaltante
                );

        if (resultado ==
                SeparacaoService.ResultadoLeitura.QUANTIDADES_REGISTRADAS) {

            Toast.makeText(
                    this,
                    "Quantidades salvas no pedido.",
                    Toast.LENGTH_SHORT
            ).show();

            limparCampos();
            atualizarTela();

            mostrarMensagem("Quantidades registradas com sucesso!");

        } else if (resultado ==
                SeparacaoService.ResultadoLeitura.QUANTIDADE_COMPLETA) {

            mostrarMensagem("Este item já está contabilizado.");

        } else if (resultado ==
                SeparacaoService.ResultadoLeitura.PEDIDO_FINALIZADO) {

            mostrarMensagem("Este pedido já foi finalizado.");

        } else {

            mostrarMensagem(
                    "Não foi possível registrar. Confira as quantidades."
            );
        }
    }

    // Atualiza cabeçalho, status e lista de itens.
    private void atualizarTela() {

        Pedido pedido = pedidoRepository.buscarPorId(idPedido);

        if (pedido == null) {
            mostrarMensagem("Pedido não encontrado.");
            return;
        }

        txtPedido.setText("Pedido: " + pedido.getCodigoPedido());

        txtStatus.setText(
                "Status: " + formatarStatus(pedido.getStatus())
        );

        ItemPedidoAdapter adapter =
                new ItemPedidoAdapter(this, pedido.getItens());

        listaItens.setAdapter(adapter);

        boolean pedidoConcluido =
                pedido.getStatus().equals("concluido");

        btnConferir.setEnabled(!pedidoConcluido);

        btnRegistrar.setEnabled(
                !pedidoConcluido && codigoProdutoSelecionado != null
        );

        campoCodigo.setEnabled(!pedidoConcluido);

        campoQuantidadeSeparada.setEnabled(!pedidoConcluido);

        campoQuantidadeFaltante.setEnabled(!pedidoConcluido);

        btnFinalizar.setEnabled(!pedidoConcluido);
    }

    // Finaliza quando todos os itens estiverem contabilizados.
    private void finalizarPedido() {

        boolean finalizado =
                separacaoService.finalizarPedido(idPedido);

        if (finalizado) {

            Toast.makeText(
                    this,
                    "Pedido finalizado com sucesso!",
                    Toast.LENGTH_LONG
            ).show();

            finish();

        } else {

            mostrarMensagem(
                    "Ainda existem quantidades pendentes. "
                            + "Confira os itens antes de finalizar."
            );
        }
    }

    // Limpa a identificação atual do produto.
    private void limparProdutoSelecionado() {

        codigoProdutoSelecionado = null;
        idItemSelecionado = -1;
        quantidadeSolicitadaSelecionada = 0;

        painelProduto.setVisibility(LinearLayout.GONE);

        campoQuantidadeSeparada.setText("");
        campoQuantidadeFaltante.setText("");

        btnRegistrar.setEnabled(false);
    }

    // Limpa os campos depois de salvar.
    private void limparCampos() {

        limparProdutoSelecionado();

        campoCodigo.setText("");
        campoCodigo.requestFocus();
    }

    private void mostrarMensagem(String mensagem) {
        txtResultado.setText(mensagem);
    }

    private String formatarStatus(String status) {

        if (status.equals("pendente")) {
            return "Pendente";
        }

        if (status.equals("em_separacao")) {
            return "Em separação";
        }

        if (status.equals("concluido")) {
            return "Concluído";
        }

        return status;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (bancoDados != null) {
            bancoDados.close();
        }
    }
}