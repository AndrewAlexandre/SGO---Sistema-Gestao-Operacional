package com.sgo.operacional.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.sgo.operacional.R;
import com.sgo.operacional.model.ItemPedido;

import java.util.List;

public class ItemPedidoAdapter extends BaseAdapter {

    private final Context context;
    private final List<ItemPedido> itens;

    public ItemPedidoAdapter(Context context, List<ItemPedido> itens) {
        this.context = context;
        this.itens = itens;
    }

    @Override
    public int getCount() {
        return itens.size();
    }

    @Override
    public Object getItem(int position) {
        return itens.get(position);
    }

    @Override
    public long getItemId(int position) {
        return itens.get(position).getIdItem();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_produto, parent, false);
        }

        ItemPedido item = itens.get(position);

        TextView descricao = convertView.findViewById(R.id.txtDescricao);
        TextView endereco = convertView.findViewById(R.id.txtEndereco);
        TextView codigo = convertView.findViewById(R.id.txtCodigo);
        TextView quantidade = convertView.findViewById(R.id.txtQuantidade);

        descricao.setText(item.getProduto().getDescricao());

        endereco.setText("Endereço: " +
                item.getProduto().getEnderecoFormatado());

        codigo.setText("Código: " +
                item.getProduto().getCodigoBarras());

        quantidade.setText(
                "Solicitada: " + item.getQuantidadeSolicitada()
                        + " | Separada: " + item.getQuantidadeSeparada()
                        + " | Faltante: " + item.getQuantidadeFaltante()
        );

        return convertView;
    }
}