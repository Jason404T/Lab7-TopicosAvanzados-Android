package com.curso.ejemplo.activities_fragments_intents.vista.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.curso.ejemplo.activities_fragments_intents.R;
import com.curso.ejemplo.activities_fragments_intents.modelo.Vehiculo;

import java.util.ArrayList;
import java.util.List;

public class VehiculoAdapter extends RecyclerView.Adapter<VehiculoAdapter.VehiculoViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Vehiculo vehiculo);
    }

    private final List<Vehiculo> vehiculos = new ArrayList<>();
    private final OnItemClickListener listener;

    public VehiculoAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Vehiculo> nuevaLista) {
        vehiculos.clear();
        if (nuevaLista != null) {
            vehiculos.addAll(nuevaLista);
        }
        notifyDataSetChanged();
    }

    @Override
    public VehiculoViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehiculo, parent, false);
        return new VehiculoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(VehiculoViewHolder holder, int position) {
        holder.bind(vehiculos.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return vehiculos.size();
    }

    public static class VehiculoViewHolder extends RecyclerView.ViewHolder {

        TextView placa, modelo, estado;

        public VehiculoViewHolder(View itemView) {
            super(itemView);
            placa = itemView.findViewById(R.id.text_placa);
            modelo = itemView.findViewById(R.id.text_modelo);
            estado = itemView.findViewById(R.id.text_estado_vehiculo);
        }

        public void bind(final Vehiculo vehiculo, final OnItemClickListener listener) {
            placa.setText(vehiculo.getPlaca());
            modelo.setText(vehiculo.getModelo());
            estado.setText(vehiculo.getEstadoDescripcion());
            itemView.setOnClickListener(v -> listener.onItemClick(vehiculo));
        }
    }
}