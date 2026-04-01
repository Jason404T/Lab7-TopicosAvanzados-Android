package com.curso.ejemplo.activities_fragments_intents.vista;

import android.app.DatePickerDialog;
import android.os.Bundle;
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
import com.curso.ejemplo.activities_fragments_intents.modelo.Persona;
import com.curso.ejemplo.activities_fragments_intents.viewmodel.PersonaViewModel;
import com.curso.ejemplo.activities_fragments_intents.vista.adapter.PersonaAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ListaPersonaFragment extends Fragment {
    private PersonaAdapter adapter;
    private PersonaViewModel personaViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.lista_persona, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_personas);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PersonaAdapter(persona -> mostrarMenuPersona(persona));
        recyclerView.setAdapter(adapter);

        personaViewModel = new ViewModelProvider(this).get(PersonaViewModel.class);
        personaViewModel.getPersonas().observe(getViewLifecycleOwner(), personas -> {
            adapter.submitList(personas);
        });

        FloatingActionButton fabAgregar = view.findViewById(R.id.fab_agregar);
        fabAgregar.setOnClickListener(v -> mostrarDialogoPersona(null, false));
    }

    private void mostrarMenuPersona(Persona persona) {
        String[] opciones = {"Ver", "Editar"};

        new AlertDialog.Builder(getContext())
                .setTitle("Seleccione una opción")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        mostrarDialogoPersona(persona, true);
                    } else if (which == 1) {
                        mostrarDialogoPersona(persona, false);
                    }
                })
                .show();
    }

    private void mostrarDialogoPersona(@Nullable Persona personaExistente, boolean soloLectura) {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView = inflater.inflate(R.layout.dialog_persona, null);

        EditText etNombre = dialogView.findViewById(R.id.et_nombre);
        EditText etIdentificacion = dialogView.findViewById(R.id.et_identificacion);
        EditText etApellidos = dialogView.findViewById(R.id.et_apellidos);
        EditText etFechaNacimiento = dialogView.findViewById(R.id.et_fecha_nacimiento);
        Spinner spEstado = dialogView.findViewById(R.id.sp_estado);

        String[] estados = {"Activo", "Inactivo"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                estados
        );
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEstado.setAdapter(adapterSpinner);

        Calendar calendar = Calendar.getInstance();

        if (personaExistente != null) {
            etNombre.setText(personaExistente.getNombre());
            etIdentificacion.setText(personaExistente.getIdentificacion());
            etIdentificacion.setEnabled(false);
            etApellidos.setText(personaExistente.getApellidos());

            if (personaExistente.getFechaNacimiento() != null) {
                etFechaNacimiento.setText(
                        new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                                .format(personaExistente.getFechaNacimiento())
                );
                calendar.setTime(personaExistente.getFechaNacimiento());
            } else {
                calendar.setTime(new Date());
            }

            if (personaExistente.getEstado() == 1) {
                spEstado.setSelection(0);
            } else if (personaExistente.getEstado() == 2) {
                spEstado.setSelection(1);
            }
        } else {
            calendar.setTime(new Date());
        }

        if (soloLectura) {
            etNombre.setEnabled(false);
            etIdentificacion.setEnabled(false);
            etApellidos.setEnabled(false);
            etFechaNacimiento.setEnabled(false);
            spEstado.setEnabled(false);
        } else {
            etFechaNacimiento.setOnClickListener(v -> new DatePickerDialog(
                    getContext(),
                    (view1, year, month, dayOfMonth) -> {
                        String fecha = String.format(
                                Locale.getDefault(),
                                "%02d-%02d-%04d",
                                dayOfMonth,
                                month + 1,
                                year
                        );
                        etFechaNacimiento.setText(fecha);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show());
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        if (personaExistente == null) {
            builder.setTitle("Agregar Persona");
        } else if (soloLectura) {
            builder.setTitle("Ver Persona");
        } else {
            builder.setTitle("Editar Persona");
        }

        builder.setView(dialogView);

        if (!soloLectura) {
            builder.setPositiveButton("Guardar", (dialog, which) -> {
                String nombre = etNombre.getText().toString().trim();
                String identificacion = etIdentificacion.getText().toString().trim();
                String apellidos = etApellidos.getText().toString().trim();
                int estado = spEstado.getSelectedItemPosition() + 1;

                String fechaStr = etFechaNacimiento.getText().toString().trim();
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                Date fechaNacimiento;

                try {
                    fechaNacimiento = sdf.parse(fechaStr);
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }

                Persona persona = new Persona(
                        identificacion,
                        nombre,
                        apellidos,
                        fechaNacimiento,
                        estado
                );

                if (personaExistente == null) {
                    personaViewModel.addPersona(persona);
                } else {
                    persona.setId(personaExistente.getId());
                    personaViewModel.editPersona(personaExistente.getIdentificacion(), persona);
                }
            });

            builder.setNegativeButton("Cancelar", null);
        } else {
            builder.setPositiveButton("Cerrar", null);
        }

        builder.show();
    }
}