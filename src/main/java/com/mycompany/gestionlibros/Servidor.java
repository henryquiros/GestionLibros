package com.mycompany.gestionlibros;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {
      public static void main(String[] args) {
        try {
            ServerSocket servidor = new ServerSocket(5000);
            System.out.println("Servidor iniciado...");
            while (true) {                
                Socket cliente = servidor.accept();
                ManejadorCliente mc = new ManejadorCliente(cliente);
                mc.start();
            }
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
    
}