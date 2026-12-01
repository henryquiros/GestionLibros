package Modelo;

import java.io.Serializable;

public class Libro implements Serializable {

    private int codigo;
    private String titulo;
    private String autor;
    private double precio;
    private Genero genero;
    private String descripcion;

    public Libro() {
    }

    public Libro(int codigo, String titulo, String autor, double precio, Genero genero, String descripcion) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.precio = precio;
        this.genero = genero;
        this.descripcion = descripcion;
    }

    public Libro(String titulo, String autor, double precio, Genero genero, String descripcion) {
        this.titulo = titulo;
        this.autor = autor;
        this.precio = precio;
        this.genero = genero;
        this.descripcion = descripcion;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}