package com.curso.ejemplo.activities_fragments_intents.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.curso.ejemplo.activities_fragments_intents.modelo.Vehiculo;
import com.curso.ejemplo.activities_fragments_intents.repositorio.VehiculoRepository;

import java.util.List;

public class VehiculoViewModel extends ViewModel {

    private final VehiculoRepository repositorio;
    private final MutableLiveData<List<Vehiculo>> vehiculos = new MutableLiveData<>();

    public VehiculoViewModel() {
        repositorio = new VehiculoRepository();
        cargarVehiculos();
    }

    private void cargarVehiculos() {
        repositorio.getVehiculosAsync(vehiculos::setValue);
    }

    public LiveData<List<Vehiculo>> getVehiculos() {
        return vehiculos;
    }

    public void addVehiculo(Vehiculo vehiculo) {
        repositorio.addVehiculoAsync(vehiculo, this::cargarVehiculos);
    }

    public void editVehiculo(Vehiculo vehiculo) {
        repositorio.editVehiculoAsync(vehiculo, this::cargarVehiculos);
    }
}