package com.sgo.operacional;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import com.sgo.operacional.database.BancoDados;
import com.sgo.operacional.model.Pedido;
import com.sgo.operacional.repository.PedidoRepository;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private BancoDados bancoDados;
    private PedidoRepository pedidoRepository;
    private List<Pedido> pedidos;
    private ListView listaPedidos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bancoDados = new BancoDados(this);
        pedidoRepository = new PedidoRepository(bancoDados);

        listaPedidos = findViewById(R.id.listaPedidos);

        listaPedidos.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Pedido pedidoSelecionado = pedidos.get(position);

                    Intent intent = new Intent(
                            MainActivity.this,
                            SeparacaoActivity.class
                    );

                    intent.putExtra(
                            "idPedido",
                            pedidoSelecionado.getIdPedido()
                    );

                    startActivity(intent);
                }
        );

        carregarPedidos();
    }

    private void carregarPedidos() {

        pedidos = pedidoRepository.listarPedidos();

        List<String> descricoes = new ArrayList<>();

        for (Pedido pedido : pedidos) {

            String status = pedido.getStatus();

            if (status.equals("em_separacao")) {
                status = "Em separação";
            } else if (status.equals("concluido")) {
                status = "Concluído";
            } else {
                status = "Pendente";
            }

            descricoes.add(
                    "Pedido " + pedido.getCodigoPedido()
                    + "\nStatus: " + status
                    + "\nItens: " + pedido.getItens().size()
            );
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                descricoes
        );

        listaPedidos.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (pedidoRepository != null && listaPedidos != null) {
            carregarPedidos();
        }
    }

    @Override
    protected void onDestroy() {
        if (bancoDados != null) {
            bancoDados.close();
        }

        super.onDestroy();
    }
}