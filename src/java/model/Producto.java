package com.controlstock.model;

/**
 * Modelo: Producto
 */
public class Producto {
    private int id;
    private String nombre;
    private String categoria;
    private int stock;
    private double precio;
    private String estado;

    public Producto() {}

    public Producto(int id, String nombre, String categoria, int stock, double precio, String estado) {
        this.id        = id;
        this.nombre    = nombre;
        this.categoria = categoria;
        this.stock     = stock;
        this.precio    = precio;
        this.estado    = estado;
    }

    // ── Getters y Setters ──────────────────────────────────────────────────
    public int    getId()        { return id; }
    public void   setId(int id)  { this.id = id; }

    public String getNombre()            { return nombre; }
    public void   setNombre(String n)    { this.nombre = n; }

    public String getCategoria()         { return categoria; }
    public void   setCategoria(String c) { this.categoria = c; }

    public int    getStock()             { return stock; }
    public void   setStock(int s)        { this.stock = s; }

    public double getPrecio()            { return precio; }
    public void   setPrecio(double p)    { this.precio = p; }

    public String getEstado()            { return estado; }
    public void   setEstado(String e)    { this.estado = e; }
}
