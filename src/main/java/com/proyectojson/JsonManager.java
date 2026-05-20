package com.proyectojson;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JsonManager {
  private static final String FILE_PATH = "rutinas.json";
  private final Gson gson;

  public JsonManager() {
    this.gson = new GsonBuilder().setPrettyPrinting().create();
  }

  public void guardarDatos(List<Rutina> rutinas) {
    try (FileWriter writer = new FileWriter(FILE_PATH)) {
      gson.toJson(rutinas, writer);
    } catch (IOException e) {
      System.err.println("Error al guardar los datos: " + e.getMessage());
    }
  }

  public List<Rutina> cargarDatos() {
    File file = new File(FILE_PATH);
    if (!file.exists()) {
      return new ArrayList<>();
    }

    try (FileReader reader = new FileReader(FILE_PATH)) {
      Type listType = new TypeToken<ArrayList<Rutina>>() {}.getType();
      List<Rutina> lista = gson.fromJson(reader, listType);
      return (lista != null) ? lista : new ArrayList<>();
    } catch (IOException e) {
      System.err.println("Error al cargar los datos: " + e.getMessage());
      return new ArrayList<>();
    }
  }
}
