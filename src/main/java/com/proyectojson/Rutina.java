package com.proyectojson;

import java.util.List;

public class Rutina {
  private int id;
  private String nombre;
  private String dificultad;
  private Creador creador;
  private List<String> ejercicios;

  public Rutina(int id, String nombre, String dificultad, Creador creador, List<String> ejercicios) {
    this.id = id;
    this.nombre = nombre;
    this.dificultad = dificultad;
    this.creador = creador;
    this.ejercicios = ejercicios;
  }

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getDificultad() {
    return dificultad;
  }

  public void setDificultad(String dificultad) {
    this.dificultad = dificultad;
  }

  public Creador getCreador() {
    return creador;
  }

  public void setCreador(Creador creador) {
    this.creador = creador;
  }

  public List<String> getEjercicios() {
    return ejercicios;
  }

  public void setEjercicios(List<String> ejercicios) {
    this.ejercicios = ejercicios;
  }
}
