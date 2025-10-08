import java.io.*;
import java.util.ArrayList;

// Importaciones para XML DOM (Actividad 1.3)
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.*;
import javax.xml.transform.stream.*;
import org.w3c.dom.*;

public class InventarioApp {

    private static final String DIR_DATOS = "datos";
    private static final String FICHERO_BINARIO = DIR_DATOS + File.separator + "productos.dat";
    private static final String FICHERO_XML = DIR_DATOS + File.separator + "Inventario.xml";

    public static void main(String[] args) {

        // ----------------------------------------------------
        // APARTADO 2: Gestión de Directorio y Excepciones (Actividad 1.1)
        // ----------------------------------------------------
        File directorio = new File(DIR_DATOS);
        if (!directorio.exists()) {
            if (directorio.mkdirs()) {
                System.out.println("Directorio '" + DIR_DATOS + "' creado con éxito.");
            } else {
                System.err.println("Error al crear el directorio '" + DIR_DATOS + "'. Finalizando.");
                return;
            }
        }

        // ----------------------------------------------------
        // APARTADO 1: Generación y Persistencia Binaria (Actividad 1.2)
        // ----------------------------------------------------
        ArrayList<Producto> inventarioOriginal = generarDatosInventario();
        escribirFicheroBinario(inventarioOriginal);

        // ----------------------------------------------------
        // APARTADO 3: Lectura Binaria, Conversión XML (DOM) y Verificación (Actividad 1.2, 1.3, 1.1)
        // ----------------------------------------------------
        ArrayList<Producto> inventarioLeido = leerFicheroBinario();
        if (inventarioLeido != null && !inventarioLeido.isEmpty()) {
            crearXML_DOM(inventarioLeido);
            verificarFicheroXML();
        } else {
            System.err.println("No se pudieron leer los datos del fichero binario. No se crea el XML.");
        }
    }

    // =========================================================================
    // MÉTODOS DE LA APLICACIÓN
    // =========================================================================

    /**
     * Genera la colección inicial de objetos Producto.
     */
    private static ArrayList<Producto> generarDatosInventario() {
        ArrayList<Producto> lista = new ArrayList<>();
        lista.add(new Producto(101, "Monitor 27 Pulgadas", 299.99, 15));
        lista.add(new Producto(102, "Teclado Mecánico", 85.50, 40));
        lista.add(new Producto(103, "Disco SSD 1TB", 119.00, 22));
        lista.add(new Producto(104, "Webcam HD", 35.75, 55));
        return lista;
    }

    /**
     * Escribe la colección de objetos a un fichero binario. (Fase 1)
     */
    private static void escribirFicheroBinario(ArrayList<Producto> lista) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(FICHERO_BINARIO))) {
            
            // Escribe la colección completa al fichero
            oos.writeObject(lista); 
            System.out.println("Fichero binario 'productos.dat' escrito con " + lista.size() + " productos.");

        } catch (IOException e) {
            System.err.println("Error de E/S al escribir el fichero binario: " + e.getMessage());
        }
    }

    /**
     * Lee la colección de objetos desde el fichero binario. (Apartado 3 - Lectura)
     */
    @SuppressWarnings("unchecked") // Para la conversión de Object a ArrayList<Producto>
    private static ArrayList<Producto> leerFicheroBinario() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(FICHERO_BINARIO))) {

            ArrayList<Producto> lista = (ArrayList<Producto>) ois.readObject();
            System.out.println(lista.size() + " productos leídos correctamente desde 'productos.dat'.");
            return lista;

        } catch (FileNotFoundException e) {
            System.err.println("Error: Fichero '" + FICHERO_BINARIO + "' no encontrado.");
        } catch (IOException e) {
            System.err.println("Error de E/S al leer el fichero binario: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            // Requisito 1.2
            System.err.println("Error de clase: La clase del objeto no fue encontrada: " + e.getMessage()); 
        }
        return null;
    }

    /**
     * Crea el fichero XML 'Inventario.xml' a partir de la lista de productos usando DOM. (Apartado 3 - DOM)
     */
    private static void crearXML_DOM(ArrayList<Producto> lista) {
        try {
            // 1. Configuración del DocumentBuilderFactory y DocumentBuilder
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            DOMImplementation implementation = builder.getDOMImplementation();
            Document document = implementation.createDocument(null, "Inventario", null); // Raíz <Inventario>
            document.setXmlVersion("1.0");

            // 2. Iterar la lista y construir la estructura XML
            Element raiz = document.getDocumentElement();

            for (Producto p : lista) {
                Element productoElement = document.createElement("producto");
                raiz.appendChild(productoElement);

                // Elementos hijos del producto
                crearElemento(document, productoElement, "id", String.valueOf(p.getId()));
                crearElemento(document, productoElement, "nombre", p.getNombre());
                crearElemento(document, productoElement, "precio", String.format("%.2f", p.getPrecio()));
                crearElemento(document, productoElement, "stock", String.valueOf(p.getStock()));
            }

            // 3. Grabar el fichero XML (Transformación)
            Source source = new DOMSource(document);
            Result result = new StreamResult(new File(FICHERO_XML));
            Transformer transformer = TransformerFactory.newInstance().newTransformer();

            // Formato de salida bonito ;)
            transformer.setOutputProperty(OutputKeys.INDENT, "yes"); 
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

            transformer.transform(source, result);
            System.out.println("Fichero XML 'Inventario.xml' creado con éxito.");

        } catch (ParserConfigurationException | TransformerException e) {
            System.err.println("Error al crear o transformar el fichero XML: " + e.getMessage());
        }
    }

    /**
     * Función auxiliar para crear un elemento hijo con valor de texto.
     */
    private static void crearElemento(Document document, Element padre, String tag, String valor) {
        Element elemento = document.createElement(tag);
        Text nodoTexto = document.createTextNode(valor);
        elemento.appendChild(nodoTexto);
        padre.appendChild(elemento);
    }
    
    /**
     * Verifica la existencia y muestra propiedades del fichero XML. (Apartado 3 - Verificación 1.1)
     */
    private static void verificarFicheroXML() {
        System.out.println("\n--- Verificación del Fichero XML ---");
        File xmlFile = new File(FICHERO_XML);

        if (xmlFile.exists()) {
            System.out.println("Fichero encontrado. Propiedades:");
            
            // Propiedad 1: Nombre
            System.out.println("  - Nombre del archivo: " + xmlFile.getName()); 
            // Propiedad 2: Ruta Absoluta
            System.out.println("  - Ruta absoluta: " + xmlFile.getAbsolutePath()); 
            // Propiedad 3: Tamaño en bytes
            System.out.println("  - Tamaño (bytes): " + xmlFile.length());
            // Otras posibles propiedades: 
            // System.out.println("  - Es un directorio: " + xmlFile.isDirectory());
            // System.out.println("  - ¿Se puede escribir?: " + xmlFile.canWrite());

        } else {
            System.err.println("El fichero XML no existe en la ruta esperada.");
        }
    }
}