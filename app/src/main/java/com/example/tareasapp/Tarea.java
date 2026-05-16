package com.example.tareasapp;

public class Tarea {

    private int    id;
    private int    idUsuario;
    private String titulo;
    private String descripcion;
    private String estado;

    public Tarea() {}

    public Tarea(int id, int idUsuario, String titulo,
                 String descripcion, String estado) {
        this.id          = id;
        this.idUsuario   = idUsuario;
        this.titulo      = titulo;
        this.descripcion = descripcion;
        this.estado      = estado;
    }

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public int    getIdUsuario()             { return idUsuario; }
    public void   setIdUsuario(int v)        { this.idUsuario = v; }

    public String getTitulo()                { return titulo; }
    public void   setTitulo(String v)        { this.titulo = v; }

    public String getDescripcion()           { return descripcion; }
    public void   setDescripcion(String v)   { this.descripcion = v; }

    public String getEstado()                { return estado; }
    public void   setEstado(String v)        { this.estado = v; }
}