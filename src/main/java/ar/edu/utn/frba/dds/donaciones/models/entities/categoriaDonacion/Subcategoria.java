package ar.edu.utn.frba.dds.donaciones.models.entities.categoriaDonacion;

public class Subcategoria {

    private String nombre;
    private Categoria categoria;

    //---------------------------------- GETTERS Y SETTERS ----------------------------

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
