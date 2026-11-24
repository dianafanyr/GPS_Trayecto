package com.example.holamundo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.holamundo.R;
import com.example.holamundo.dto.Trayecto;

import java.util.List;

public class TrayectoAdapter extends RecyclerView.Adapter<TrayectoAdapter.TrayectoViewHolder> {

    private final List<Trayecto> listaTrayectos;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Trayecto trayecto);
    }

    public TrayectoAdapter(List<Trayecto> listaTrayectos, OnItemClickListener listener) {
        this.listaTrayectos = listaTrayectos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TrayectoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false); // Asegúrate de tener este XML de ítem
        return new TrayectoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrayectoViewHolder holder, int position) {
        Trayecto trayecto = listaTrayectos.get(position);
        holder.bind(trayecto, listener);
    }

    @Override
    public int getItemCount() {
        return listaTrayectos != null ? listaTrayectos.size() : 0;
    }

    public static class TrayectoViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNombre;
        private final TextView tvFecha;

        public TrayectoViewHolder(@NonNull View itemView) {
            super(itemView);
            // Reemplaza estos IDs según tu layout de ítem
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvFecha = itemView.findViewById(R.id.tvDetalle);
        }

        public void bind(final Trayecto trayecto, final OnItemClickListener listener) {
            if (tvNombre != null) tvNombre.setText(trayecto.getNombre());
            if (tvFecha != null) tvFecha.setText(trayecto.getCreadoEn());

            itemView.setOnClickListener(v -> listener.onItemClick(trayecto));
        }
    }
}