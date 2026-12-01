
 package com.mycompany.gestionlibros;

import Modelo.Libro;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class ManejadorCliente extends Thread{
    
     private Socket socket;
    private int numeroCliente;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;
    private LibroDAO dao;

    private static int numeroSiguiente = 1;
    private static ArrayList<ManejadorCliente> clientes = new ArrayList<>();
    public ManejadorCliente(Socket socket) {
        this.socket = socket;
        this.numeroCliente = numeroSiguiente++;
    }
    @Override
    public void run() {
        try {
            salida = new ObjectOutputStream(socket.getOutputStream());
            entrada = new ObjectInputStream(socket.getInputStream());
            dao = new LibroDAO();
            clientes.add(this);
            System.out.println("Numero de cliente: " + numeroCliente + " conectado al servidor.");
            enviar(numeroCliente);
            while (true) {                
                String accion = (String) entrada.readObject();
                if (accion.equals("LISTAR")) {
                    listar();
                } else if (accion.equals("AGREGAR")) {
                    agregar();
                } else if (accion.equals("EDITAR")) {
                    editar();
                } else if (accion.equals("ELIMINAR")) {
                    eliminar();
                } else {
                    enviar("ERROR_ACCION");
                }
            }
        } catch (Exception ex) {
            System.out.println("El cliente numero:" + numeroCliente + "desconectado");
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error cerrado socket");
            }
            clientes.remove(this);
        }
    }
    private void listar() {
        try {
            ArrayList<Libro> lista = dao.listarLibros();
            enviar(lista);
        } catch (Exception e) {
            enviar("ERROR_SQL");
        }
    }
    private void agregar() {
        try {
            Libro nuevo = (Libro) entrada.readObject();
            if (nuevo == null) {
                enviar("ERROR_DATOS");
                return;
            }
            if (dao.insertarLibro(nuevo)) {
                enviar("OK_AGREGADO");
                broadcast();
            } else {
                enviar("ERROR_SQL");
            }
        } catch (Exception e) {
            enviar("ERROR_DATOS");
        }
    }
    private void editar() {
        try {
            Libro editar = (Libro) entrada.readObject();
            if (editar == null) {
                enviar("ERROR_DATOS");
                return;
            }
            if (dao.editarLibro(editar)) {
                enviar("OK_EDITADO");
                broadcast();
            } else {
                enviar("ERROR_SQL");
            }
        } catch (Exception e) {
            enviar("ERROR_DATOS");
        }
    }
    private void eliminar() {
        try {
            int codigo = (int) entrada.readObject();
            if (dao.eliminarLibro(codigo)) {
                enviar("OK_ELIMINADO");
                broadcast();
            } else {
                enviar("ERROR_SQL");
            }
        } catch (Exception e) {
            enviar("ERROR_DATOS");
        }
    }
    private void enviar(Object obj) {
        try {
            salida.writeObject(obj);
            salida.flush();
        } catch (IOException ex) {
            System.out.println("Error enviando datos al cliente:" + numeroCliente);
        }
    }
    private static void broadcast() {
        for (ManejadorCliente c : clientes) {
            c.enviar("ACTUALIZAR");
        }
    }
}
