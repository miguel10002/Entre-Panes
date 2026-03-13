package com.entrepanes.myapplication.model;

/**
 * MODELO: Product
 * Representa un producto del menú de Entre Panes.
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL (actual):
 *   Los productos se crean directamente en
 *   ProductRepository.java con datos hardcodeados.
 *
 * CUANDO CONECTES LA API:
 *   Este mismo modelo se usará para parsear el JSON
 *   que devuelva tu servidor. Solo necesitas agregar
 *   anotaciones de Gson o Retrofit, por ejemplo:
 *
 *   @SerializedName("nombre") private String nombre;
 *
 *   El resto del código NO cambia.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class Product {

    // ── Campos del producto ──────────────────────
    private int id;            // ID único del producto
    private String nombre;     // Nombre visible al cliente
    private String categoria;  // Sánguches, Tacos, Papas, etc.
    private double precio;     // Precio en soles (S/)
    private String descripcion;// Descripción corta del producto
    private int imagenRes;     // R.drawable.img_xxx (local)
    private boolean disponible;// true = se puede agregar al carrito

    // ── Constructor completo ─────────────────────
    public Product(int id, String nombre, String categoria,
                   double precio, String descripcion,
                   int imagenRes, boolean disponible) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.descripcion = descripcion;
        this.imagenRes = imagenRes;
        this.disponible = disponible;
    }

    // ── Getters ──────────────────────────────────
    public int getId()            { return id; }
    public String getNombre()     { return nombre; }
    public String getCategoria()  { return categoria; }
    public double getPrecio()     { return precio; }
    public String getDescripcion(){ return descripcion; }
    public int getImagenRes()     { return imagenRes; }
    public boolean isDisponible() { return disponible; }

    // ── Setters (usados cuando llega data de la API) ──
    public void setId(int id)                  { this.id = id; }
    public void setNombre(String nombre)       { this.nombre = nombre; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setPrecio(double precio)       { this.precio = precio; }
    public void setDescripcion(String d)       { this.descripcion = d; }
    public void setImagenRes(int imagenRes)    { this.imagenRes = imagenRes; }
    public void setDisponible(boolean d)       { this.disponible = d; }
}
