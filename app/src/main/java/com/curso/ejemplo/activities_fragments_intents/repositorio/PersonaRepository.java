package com.curso.ejemplo.activities_fragments_intents.repositorio;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.curso.ejemplo.activities_fragments_intents.modelo.Persona;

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

public class PersonaRepository {

    private static final String TAG = "PersonaRepository";
    private static final String BASE_URL = "https://10.0.2.2:7119/api/ServicioDePersonas/";
    private final String apiKey = "123456";

    public PersonaRepository() {
    }

    public void getPersonasAsync(Consumer<List<Persona>> callback) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            List<Persona> personas = new ArrayList<>();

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
                        personas.add(Persona.fromJson(obj));
                    }
                }

            } catch (Exception e) {
                Log.e(TAG, "Error al listar personas", e);
            }

            List<Persona> finalPersonas = personas;
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(finalPersonas));
        });
    }

    public void addPersonaAsync(Persona persona, Runnable onComplete) {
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

                String json = persona.toJson().toString();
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
                Log.e(TAG, "Error al agregar persona", e);
            }

            new Handler(Looper.getMainLooper()).post(onComplete);
        });
    }

    public void editPersonaAsync(String identificacion, Persona personaEditada, Runnable onComplete) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                UnsafeHttps.allowAllSSL();

                URL url = new URL(BASE_URL + "EditeLaPersona");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("X-API-KEY", apiKey);
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                String json = personaEditada.toJson().toString();
                Log.d(TAG, "PUT EditeLaPersona requestBody = " + json);

                OutputStream os = conn.getOutputStream();
                os.write(json.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "PUT EditeLaPersona responseCode = " + responseCode);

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

                Log.d(TAG, "PUT EditeLaPersona responseBody = " + response);

            } catch (Exception e) {
                Log.e(TAG, "Error al editar persona", e);
            }

            new Handler(Looper.getMainLooper()).post(onComplete);
        });
    }

    public Persona getPersonaByIdentificacion(String identificacion) {
        try {
            UnsafeHttps.allowAllSSL();

            URL url = new URL(BASE_URL + "ObtengaLaPersona?id=" + identificacion);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("X-API-KEY", apiKey);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "GET ObtengaLaPersona responseCode = " + responseCode);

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

            Log.d(TAG, "GET ObtengaLaPersona responseBody = " + response);

            if (responseCode >= 200 && responseCode < 300) {
                JSONObject obj = new JSONObject(response.toString());
                return Persona.fromJson(obj);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error al obtener persona por identificación", e);
        }

        return null;
    }
}