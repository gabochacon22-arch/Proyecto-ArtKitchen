
package modelo.despieces;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Despieces {
    private String modulo;
    private String grosor;
    private String color;
    private int ancho;
    private int altura;
    private int profundidad;
    private int riel;
    private List <String>descripcion;
    private Map<String, Integer> cantidades;
    private Map<String, Integer> largos = new HashMap<>();
    private Map<String, Integer> anchos = new HashMap<>();

    public Despieces() {
    }

    public Despieces(String modulo, String grosor, String color, int ancho, int altura, int profundidad, int riel, List<String> descripcion, Map<String, Integer> cantidades) {
        this.modulo = modulo;
        this.grosor = grosor;
        this.color = color;
        this.ancho = ancho;
        this.altura = altura;
        this.profundidad = profundidad;
        this.riel = riel;
        this.descripcion = descripcion;
        this.cantidades = cantidades;
    }

    public String getModulo() {
        return modulo;
    }

    public void setModulo(String modulo) {
        this.modulo = modulo;
    }

    public String getGrosor() {
        return grosor;
    }

    public void setGrosor(String grosor) {
        this.grosor = grosor;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getAncho() {
        return ancho;
    }

    public void setAncho(int ancho) {
        this.ancho = ancho;
    }

    public int getAltura() {
        return altura;
    }

    public void setAltura(int altura) {
        this.altura = altura;
    }

    public int getProfundidad() {
        return profundidad;
    }

    public void setProfundidad(int profundidad) {
        this.profundidad = profundidad;
    }

    public int getRiel() {
        return riel;
    }

    public void setRiel(int riel) {
        this.riel = riel;
    }

    public List<String> getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(List<String> descripcion) {
        this.descripcion = descripcion;
    }

    public Map<String, Integer> getCantidades() {
        return cantidades;
    }

    public void setCantidades(Map<String, Integer> cantidades) {
        this.cantidades = cantidades;
    }

    public Map<String, Integer> getLargos() {
        return largos;
    }

    public void setLargos(Map<String, Integer> largos) {
        this.largos = largos;
    }

    public Map<String, Integer> getAnchos() {
        return anchos;
    }

    public void setAnchos(Map<String, Integer> anchos) {
        this.anchos = anchos;
    } 
}