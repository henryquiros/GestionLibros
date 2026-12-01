package com.mycompany.gestionlibros;

import Modelo.Libro;
import Modelo.Genero;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class LibroDAO {

    public ArrayList<Libro> listarLibros() {
        ArrayList<Libro> lista = new ArrayList<>();
        ConexionSQL conexionSQL = new ConexionSQL();

        try {
            String sql = "SELECT * FROM libros;";
            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Libro libro = new Libro(
                        rs.getInt("codigo"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getDouble("precio"),
                        Genero.valueOf(rs.getString("genero")),
                        rs.getString("descripcion"));

                lista.add(libro);
            }

        } catch (Exception ex) {
            System.out.println("Exception Listar Libros: " + ex.getMessage());
        } finally {
            conexionSQL.desconectarSQL();
        }

        return lista;
    }

    public boolean insertarLibro(Libro libro) {
        ConexionSQL conexionSQL = new ConexionSQL();

        try {
            String sql = "INSERT INTO libros (titulo, autor, precio, genero, descripcion) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setDouble(3, libro.getPrecio());
            ps.setString(4, libro.getGenero().toString());
            ps.setString(5, libro.getDescripcion());

            ps.executeUpdate();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception Insertar Libros: " + ex.getMessage());
            return false;
        } finally {
            conexionSQL.desconectarSQL();
        }
    }

    public boolean editarLibro(Libro libro) {
        ConexionSQL conexionSQL = new ConexionSQL();

        try {
            String sql = """
                         UPDATE libros SET
                         titulo = ?,
                         autor = ?,
                         precio = ?,
                         genero = ?,
                         descripcion = ?
                         WHERE codigo = ?""";

            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setDouble(3, libro.getPrecio());
            ps.setString(4, libro.getGenero().toString());
            ps.setString(5, libro.getDescripcion());
            ps.setInt(6, libro.getCodigo());

            ps.executeUpdate();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception Editar Libros: " + ex.getMessage());
            return false;
        } finally {
            conexionSQL.desconectarSQL();
        }
    }

    public boolean eliminarLibro(int codigo) {
        ConexionSQL conexionSQL = new ConexionSQL();

        try {
            String sql = "DELETE FROM libros WHERE codigo = ?";

            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);

            ps.setInt(1, codigo);

            ps.executeUpdate();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception Eliminar Libros: " + ex.getMessage());
            return false;
        } finally {
            conexionSQL.desconectarSQL();
        }
    }

}