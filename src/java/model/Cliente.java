package com.controlstock.model;

/**
 * Modelo: Cliente
 */
public class Cliente {
    private int    id;
    private String nombre;
    private String documento;
    private String email;
    private String telefono;

    public Cliente() {}

    public Cliente(int id, String nombre, String documento, String email, String telefono) {
        this.id        = id;
        this.nombre    = nombre;
        this.documento = documento;
        this.email     = email;
        this.telefono  = telefono;
    }

    public int    getId()               { return id; }
    public void   setId(int id)         { this.id = id; }

    public String getNombre()           { return nombre; }
    public void   setNombre(String n)   { this.nombre = n; }

    public String getDocumento()        { return documento; }
    public void   setDocumento(String d){ this.documento = d; }

    public String getEmail()            { return email; }
    public void   setEmail(String e)    { this.email = e; }

    public String getTelefono()         { return telefono; }
    public void   setTelefono(String t) { this.telefono = t; }
}
