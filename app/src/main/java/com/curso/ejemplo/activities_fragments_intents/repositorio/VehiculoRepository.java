package com.curso.ejemplo.activities_fragments_intents.repositorio;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.curso.ejemplo.activities_fragments_intents.modelo.Vehiculo;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class VehiculoRepository {

    private static final String TAG = "VehiculoRepository";
    private static final String BASE_URL = "https://10.0.2.2:7119/api/ServicioDeAutos/";
    private final String apiKey = "123456";

    public VehiculoRepository() {
    }

    public void getVehiculosAsync(Consumer<List<Vehiculo>> callback) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            List<Vehiculo> vehiculos = new ArrayList<>();

            try {
                UnsafeHttps.allowAllSSL();

                URL url = new URL(BASE_URL + "ObtengaLaLista");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("X-API-KEY", apiKey);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "GET ObtengaLaLista responseCode = " + responseCode);

                BufferedReader reader;
                if (responseCode >= 200 && responseCode < 300) {
                    reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                } else {
                    reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while (reader != null && (line = reader.readLine()) != null) {
                    response.append(line);
                }
                if (reader != null) {
                    reader.close();
                }

                Log.d(TAG, "GET ObtengaLaLista responseBody = " + response);

                if (responseCode >= 200 && responseCode < 300) {
                    JSONArray array = new JSONArray(response.toString());
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);
                        vehiculos.add(Vehiculo.fromJson(obj));
                    }
                }

            } catch (Exception e) {
                Log.e(TAG, "Error al listar vehiculos", e);
            }

            List<Vehiculo> finalVehiculos = vehiculos;
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(finalVehiculos));
        });
    }

    public void addVehiculoAsync(Vehiculo vehiculo, Runnable onComplete) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                UnsafeHttps.allowAllSSL();

                URL url = new URL(BASE_URL + "Agregue");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("X-API-KEY", apiKey);
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                String json = vehiculo.toJson().toString();
                Log.d(TAG, "POST Agregue requestBody = " + json);

                OutputStream os = conn.getOutputStream();
                os.write(json.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "POST Agregue responseCode = " + responseCode);

                BufferedReader reader;
                if (responseCode >= 200 && responseCode < 300) {
                    reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                } else {
                    reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while (reader != null && (line = reader.readLine()) != null) {
                    response.append(line);
                }
                if (reader != null) {
                    reader.close();
                }

                Log.d(TAG, "POST Agregue responseBody = " + response);

            } catch (Exception e) {
                Log.e(TAG, "Error al agregar vehiculo", e);
            }

            new Handler(Looper.getMainLooper()).post(onComplete);
        });
    }

    public void editVehiculoAsync(Vehiculo vehiculoEditado, Runnable onComplete) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                UnsafeHttps.allowAllSSL();

                URL url = new URL(BASE_URL + "EditeLaCarro");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("X-API-KEY", apiKey);
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                String json = vehiculoEditado.toJson().toString();
                Log.d(TAG, "PUT EditeLaCarro requestBody = " + json);

                OutputStream os = conn.getOutputStream();
                os.write(json.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "PUT EditeLaCarro responseCode = " + responseCode);

                BufferedReader reader;
                if (responseCode >= 200 && responseCode < 300) {
                    reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                } else {
                    reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while (reader != null && (line = reader.readLine()) != null) {
                    response.append(line);
                }
                if (reader != null) {
                    reader.close();
                }

                Log.d(TAG, "PUT EditeLaCarro responseBody = " + response);

            } catch (Exception e) {
                Log.e(TAG, "Error al editar vehiculo", e);
            }

            new Handler(Looper.getMainLooper()).post(onComplete);
        });
    }
}