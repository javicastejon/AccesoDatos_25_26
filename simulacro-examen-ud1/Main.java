
//import org.w3c.dom.*;
//import javax.xml.parsers.*;
//import javax.xml.transform.*;
//import javax.xml.transform.dom.*;
//import javax.xml.transform.stream.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class Main {
	public static void main(String[] args) {
		File dirDatos = new File("datos");
		if (!dirDatos.exists()) {
			System.out.println("Creando el directorio \"datos\"");
			dirDatos.mkdir();
		}
		File archivoBin = new File(dirDatos, "productos");

		System.out.println("Escribiendo los productos al archivo " + archivoBin.getPath());
		createBinFile(archivoBin);

		System.out.println("Leyendo los contenidos del archivo " + archivoBin.getPath());
		ArrayList<Producto> productos = new ArrayList<Producto>();
		try {
			FileInputStream fis = new FileInputStream(archivoBin);
			ObjectInputStream ois = new ObjectInputStream(fis);
			while (true) {
				if (!(fis.available() > 0)) {
					break;
				}
				Object obj = ois.readObject();
				if (!obj.getClass().equals(Producto.class)) {
					classNotFound(archivoBin.getPath());
				}
				
				productos.add((Producto) obj);
			}
			
			ois.close();
		} catch (FileNotFoundException e) {
			notFoundDueToPermissions(archivoBin.getPath());
		} catch (IOException e) {
			ioExceptionExit(e);
		} catch (ClassNotFoundException e) {
			classNotFound(archivoBin.getPath());
		}
		
		File archivoXml = new File(dirDatos, "Inventario.xml");
		System.out.println("Escribiendo los productos en el archivo " + archivoXml.getPath() + " en formato XML");

		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			DOMImplementation implementation = builder.getDOMImplementation();
			Document document = implementation.createDocument(null, "Inventario", null);
			
			document.setXmlVersion("1.0");
			// Element root = document.createElement("productos");
			//document.getDocumentElement().appendChild(root);
            Element root = document.getDocumentElement();
			
			for (Producto producto : productos) {
//				root.appendChild(document.createElement("id").appendChild(document.createTextNode(String.valueOf(producto.getId()))));
//				root.appendChild(document.createElement("nombre").appendChild(document.createTextNode(producto.getNombre())));
//				root.appendChild(document.createElement("precio").appendChild(document.createTextNode(String.valueOf(producto.getPrecio()))));
//				root.appendChild(document.createElement("stock").appendChild(document.createTextNode(String.valueOf(producto.getStock()))));
				Element element = document.createElement("producto");
				addElement(document, element, "id", String.valueOf(producto.getId()));
				addElement(document, element, "nombre", producto.getNombre());
				addElement(document, element, "precio", String.valueOf(producto.getPrecio()));
				addElement(document, element, "stock", String.valueOf(producto.getStock()));
				root.appendChild(element);
			}
			
			Source source = new DOMSource(document);
			Result result = new StreamResult(archivoXml);
			Transformer transformer = TransformerFactory.newInstance().newTransformer();
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.transform(source, result);
		} catch (ParserConfigurationException e) {
			e.printStackTrace();
			System.exit(1);
		} catch (TransformerConfigurationException e) {
			e.printStackTrace();
			System.exit(1);
		} catch (TransformerException e) {
			e.printStackTrace();
			System.exit(1);
		}
	}

	private static void createBinFile(File archivoBin) {
		ArrayList<Producto> productos = new ArrayList<Producto>();
		productos.add(new Producto(1, "producto 1", 1.3, 3));
		productos.add(new Producto(2, "producto 2", 2.4, 30));
		productos.add(new Producto(3, "producto 3", 0.8, 10));
		productos.add(new Producto(4, "producto 4", 4.5, 8));

		try {
			FileOutputStream fos = new FileOutputStream(archivoBin);
			ObjectOutputStream oos = new ObjectOutputStream(fos);
			for (Producto producto : productos) {
				oos.writeObject(producto);
			}
			oos.close();
		} catch (FileNotFoundException e) {
			notFoundDueToPermissions(archivoBin.getPath());
		} catch (IOException e) {
			ioExceptionExit(e);
		}
	}

	private static void notFoundDueToPermissions(String path) {
		System.err.println(
				"El archivo " + path + " (o el directorio que lo contiene) existe y no tienes permisos de escritura");
		System.exit(1);
	}

	private static void ioExceptionExit(IOException e) {
		System.err.println("Error de entrada/salida: " + e.getMessage());
		System.exit(1);
	}
	
	private static void classNotFound(String path) {
		System.err.println("El archivo " + path + " contiene un objeto de una clase desconocida");
		System.exit(1);
	}
	
	private static void addElement(Document document, Element root, String key, String value) {
		Element element = document.createElement(key);
		element.appendChild(document.createTextNode(value));
		root.appendChild(element);
	}
}
