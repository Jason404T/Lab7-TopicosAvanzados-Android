package com.curso.ejemplo.activities_fragments_intents.vista;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.curso.ejemplo.activities_fragments_intents.R;
import com.curso.ejemplo.activities_fragments_intents.modelo.Vehiculo;
import com.curso.ejemplo.activities_fragments_intents.viewmodel.VehiculoViewModel;
import com.curso.ejemplo.activities_fragments_intents.vista.adapter.VehiculoAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ListaVehiculoFragment extends Fragment {

    private VehiculoAdapter adapter;
    private VehiculoViewModel vehiculoViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.lista_vehiculo, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_vehiculos);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new VehiculoAdapter(vehiculo -> mostrarMenuVehiculo(vehiculo));
        recyclerView.setAdapter(adapter);

        vehiculoViewModel = new ViewModelProvider(this).get(VehiculoViewModel.class);
        vehiculoViewModel.getVehiculos().observe(getViewLifecycleOwner(), vehiculos -> {
            adapter.submitList(vehiculos);
        });

        FloatingActionButton fabAgregar = view.findViewById(R.id.fab_agregar_vehiculo);
        fabAgregar.setOnClickListener(v -> mostrarDialogoVehiculo(null, false));
    }

    private void mostrarMenuVehiculo(Vehiculo vehiculo) {
        String[] opciones = {"Ver", "Editar"};

        new AlertDialog.Builder(getContext())
                .setTitle("Seleccione una opción")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        mostrarDialogoVehiculo(vehiculo, true);
                    } else if (which == 1) {
                        mostrarDialogoVehiculo(vehiculo, false);
                    }
                })
                .show();
    }

    private void mostrarDialogoVehiculo(@Nullable Vehiculo vehiculoExistente, boolean soloLectura) {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView = inflater.inflate(R.layout.dialog_vehiculo, null);

        EditText etPlaca = dialogView.findViewById(R.id.et_placa);
        EditText etModelo = dialogView.findViewById(R.id.et_modelo);
        Spinner spEstado = dialogView.findViewById(R.id.sp_estado_vehiculo);

        String[] estados = {"Activo", "Inactivo"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                estados
        );
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEstado.setAdapter(adapterSpinner);

        if (vehiculoExistente != null) {
            etPlaca.setText(vehiculoExistente.getPlaca());
            etPlaca.setEnabled(false);
            etModelo.setText(vehiculoExistente.getModelo());

            if (vehiculoExistente.getEstado() == 1) {
                spEstado.setSelection(0);
            } else if (vehiculoExistente.getEstado() == 2) {
                spEstado.setSelection(1);
            }
        }

        if (soloLectura) {
            etPlaca.setEnabled(false);
            etModelo.setEnabled(false);
            spEstado.setEnabled(false);
        }

        etPlaca.setInputType(InputType.TYPE_CLASS_TEXT);
        etModelo.setInputType(InputType.TYPE_CLASS_TEXT);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        if (vehiculoExistente == null) {
            builder.setTitle("Agregar Vehículo");
        } else if (soloLectura) {
            builder.setTitle("Ver Vehículo");
        } else {
            builder.setTitle("Editar Vehículo");
        }

        builder.setView(dialogView);

        if (!soloLectura) {
            builder.setPositiveButton("Guardar", (dialog, which) -> {
                String placa = etPlaca.getText().toString().trim();
                String modelo = etModelo.getText().toString().trim();
                int estado = spEstado.getSelectedItemPosition() + 1;

                Vehiculo vehiculo = new Vehiculo(placa, modelo, estado);

                if (vehiculoExistente == null) {
                    vehiculoViewModel.addVehiculo(vehiculo);
                } else {
                    vehiculo.setId(vehiculoExistente.getId());
                    vehiculoViewModel.editVehiculo(vehiculo);
                }
            });

            builder.setNegativeButton("Cancelar", null);
        } else {
            builder.setPositiveButton("Cerrar", null);
        }

        builder.show();
    }
}