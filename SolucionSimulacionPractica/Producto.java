import java.io.Serializable;

/**
 * Clase Producto: Implementa Serializable para persistencia en binario.
 */
public class Producto implements Serializable {

    // Se requiere un serialVersionUID para evitar problemas de compatibilidad
    private static final long serialVersionUID = 1L; 

    private int id;
    private String nombre;
    private double precio;
    private int stock;

    // Constructor completo
    public Producto(int id, String nombre, double precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    // Getters y Setters (solo se muestran los Getters por brevedad)
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    // Nota: El ejercicio no requiere el método toString(), pero es útil para depuración.
}