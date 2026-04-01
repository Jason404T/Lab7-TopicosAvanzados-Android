package com.curso.ejemplo.activities_fragments_intents.modelo;

import org.json.JSONException;
import org.json.JSONObject;

public class Vehiculo {
    private int id;
    private String placa;
    private String modelo;
    private int estado; // 1 Activo, 2 Inactivo

    public Vehiculo(String placa, String modelo, int estado) {
        this.placa = placa;
        this.modelo = modelo;
        this.estado = estado;
    }

    public Vehiculo() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public String getEstadoDescripcion() {
        switch (estado) {
            case 1:
                return "Activo";
            case 2:
                return "Inactivo";
            default:
                return "Desconocido";
        }
    }

    public static Vehiculo fromJson(JSONObject obj) throws JSONException {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.id = obj.optInt("id", 0);
        vehiculo.placa = obj.optString("placa", "");
        vehiculo.modelo = obj.optString("modelo", "");
        vehiculo.estado = obj.optInt("estado", 0);
        return vehiculo;
    }

    public JSONObject toJson() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("id", id);
            obj.put("placa", placa);
            obj.put("modelo", modelo);
            obj.put("estado", estado);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return obj;
    }
}