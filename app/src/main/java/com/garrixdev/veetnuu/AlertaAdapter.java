package com.garrixdev.veetnuu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AlertaAdapter extends RecyclerView.Adapter<AlertaAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(AlertaItem item);
    }

    private final List<AlertaItem> lista;
    private final OnItemClickListener listener;

    public AlertaAdapter(List<AlertaItem> lista, OnItemClickListener listener) {
        this.lista    = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_alerta, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AlertaItem item = lista.get(position);
        holder.tvNombre.setText(item.getNombre());
        holder.tvMensaje.setText(item.getMensaje());
        holder.tvHora.setText(item.getHora());
        holder.btnDetalle.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvMensaje, tvHora;
        ImageButton btnDetalle;

        ViewHolder(View itemView) {
            super(itemView);
            tvNombre   = itemView.findViewById(R.id.tvNombreAlerta);
            tvMensaje  = itemView.findViewById(R.id.tvMensajeAlerta);
            tvHora     = itemView.findViewById(R.id.tvHoraAlerta);
            btnDetalle = itemView.findViewById(R.id.btnVerDetalle);
        }
    }
}