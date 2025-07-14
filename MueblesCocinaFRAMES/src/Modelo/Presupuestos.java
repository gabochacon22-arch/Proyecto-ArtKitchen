
package Modelo;
public class Presupuestos {
    private String nombre;
    private double precioMetro;

    public Presupuestos(String nombre, double precioMetro) {
        this.nombre = nombre;
        this.precioMetro = precioMetro;
    }
    
    public Presupuestos() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioMetro() {
        return precioMetro;
    }

    public void setPrecioMetro(double precioMetro) {
        this.precioMetro = precioMetro;
    }

    @Override
    public String toString() {
        return "Presupuestos{" + "nombre=" + nombre + ", precioMetro=" + precioMetro + '}';
    } 
}
