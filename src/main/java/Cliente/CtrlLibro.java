package Cliente;

import Modelo.Genero;
import Modelo.Libro;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class CtrlLibro {

    private Socket socket;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;
    private DefaultTableModel modeloTabla;
    private ArrayList<Libro> listaLibros = new ArrayList<>();
    private GestionLibros vista;
    private static final Logger logger = Logger.getLogger(CtrlLibro.class.getName());

    public void iniciar() {
        try {
            for (LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ex) {
            logger.log(Level.SEVERE, null, ex);
        }

        EventQueue.invokeLater(() -> {
            vista = new GestionLibros();

            configurarVista();
            registrarEventos();
            vista.setVisible(true);
            conectarServidor();
        });
    }

    private void registrarEventos() {
        vista.btnAgregar.addActionListener(e -> agregar());
        vista.btnEditar.addActionListener(e -> editar());
        vista.btnEliminar.addActionListener(e -> eliminar());
        vista.btnLimpiar.addActionListener(e -> limpiarFormulario());
        vista.tabProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarLibro();
            }
        });
    }

    private void conectarServidor() {
        try {
            socket = new Socket("localhost", 5000);
            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());

            Thread receptor = new Thread(this::escucharServidor);
            receptor.setDaemon(true);
            receptor.start();

            solicitarLista();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(vista, "No se pudo conectar con el servidor.");
            vista.btnAgregar.setEnabled(false);
        }
    }

    @SuppressWarnings("unchecked")
    private void escucharServidor() {
        try {
            while (true) {
                Object mensaje = entrada.readObject();

                if (mensaje instanceof String texto && texto.equals("ACTUALIZAR")) {
                    solicitarLista();
                } else if (mensaje instanceof String texto) {
                    SwingUtilities.invokeLater(() -> manejarRespuesta(texto));
                } else if (mensaje instanceof ArrayList<?> lista) {
                    SwingUtilities.invokeLater(() -> actualizarTabla((ArrayList<Libro>) lista));
                } else if (mensaje instanceof Integer numero) {
                    SwingUtilities.invokeLater(() -> vista.setTitle("Cliente #" + numero));
                }
            }
        } catch (IOException | ClassNotFoundException ex) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(vista, "Se perdio la conexion con el servidor.");
                vista.btnAgregar.setEnabled(false);
                vista.btnEditar.setEnabled(false);
                vista.btnEliminar.setEnabled(false);
            });
        }
    }

    private void enviar(Object... objetos) {
        if (socket == null || socket.isClosed()) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(vista, "No hay conexion con el servidor."));
            return;
        }
        try {
            synchronized (this) {
                for (Object objeto : objetos) {
                    salida.writeObject(objeto);
                }
                salida.flush();
                salida.reset();
            }
        } catch (IOException ex) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(vista, "No se pudo enviar la peticion al servidor."));
        }
    }

    private void solicitarLista() {
        enviar("LISTAR");
    }

    private void manejarRespuesta(String respuesta) {
        switch (respuesta) {
            case "OK_AGREGADO" -> {
                JOptionPane.showMessageDialog(vista, "Libro agregado con exito.");
                limpiarFormulario();
            }
            case "OK_EDITADO" -> {
                JOptionPane.showMessageDialog(vista, "Libro editado con exito.");
                limpiarFormulario();
            }
            case "OK_ELIMINADO" -> {
                JOptionPane.showMessageDialog(vista, "Libro eliminado con exito.");
                limpiarFormulario();
            }
            case "ERROR_SQL" -> JOptionPane.showMessageDialog(vista, "Error en la base de datos.");
            case "ERROR_DATOS" -> JOptionPane.showMessageDialog(vista, "Datos invalidos.");
            case "ERROR_ACCION" -> JOptionPane.showMessageDialog(vista, "Accion invalida.");
            case "ERROR_NO_EXISTE" -> JOptionPane.showMessageDialog(vista, "El libro no existe.");
            default -> System.out.println("Respuesta desconocida: " + respuesta);
        }
    }

    private void actualizarTabla(ArrayList<Libro> lista) {
        listaLibros = lista;
        modeloTabla.setRowCount(0);

        for (Libro l : lista) {
            modeloTabla.addRow(new Object[]{
                l.getCodigo(),
                l.getTitulo(),
                "$" + l.getPrecio(),
                l.getGenero()
            });
        }
    }

    private void configurarVista() {
        vista.setLocationRelativeTo(null);

        modeloTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vista.tabProductos.setRowHeight(25);
        vista.tabProductos.getTableHeader().setReorderingAllowed(false);
        vista.tabProductos.getTableHeader().setFont(new Font("Verdana", Font.PLAIN, 18));
        vista.tabProductos.getTableHeader().setForeground(new Color(255, 153, 102));
        DefaultTableCellRenderer renderer = (DefaultTableCellRenderer) vista.tabProductos.getTableHeader().getDefaultRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);

        modeloTabla.addColumn("Codigo");
        modeloTabla.addColumn("Titulo");
        modeloTabla.addColumn("Precio");
        modeloTabla.addColumn("Genero");
        vista.tabProductos.setModel(modeloTabla);

        vista.tabProductos.getColumnModel().getColumn(0).setPreferredWidth(100);
        vista.tabProductos.getColumnModel().getColumn(1).setPreferredWidth(300);
        vista.tabProductos.getColumnModel().getColumn(2).setPreferredWidth(100);
        vista.tabProductos.getColumnModel().getColumn(3).setPreferredWidth(100);

        vista.txtCodigo.setEnabled(false);
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        vista.txtCodigo.setText("");
        vista.txtTitulo.setText("");
        vista.txtAutor.setText("");
        vista.txtPrecio.setText("");
        vista.txtDescripcion.setText("");
        vista.cboxGenero.setSelectedIndex(0);
        vista.tabProductos.clearSelection();

        vista.btnAgregar.setEnabled(true);
        vista.btnEditar.setEnabled(false);
        vista.btnEliminar.setEnabled(false);
    }

    private Libro leerFormulario() {
        String titulo = vista.txtTitulo.getText().trim();
        String autor = vista.txtAutor.getText().trim();
        String textoPrecio = vista.txtPrecio.getText().trim();
        String descripcion = vista.txtDescripcion.getText().trim();

        if (titulo.isEmpty() || autor.isEmpty() || textoPrecio.isEmpty() || descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Todos los campos son obligatorios.");
            return null;
        }

        double precio;
        try {
            precio = Double.parseDouble(textoPrecio);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "El precio debe ser un valor numerico.");
            return null;
        }

        if (precio <= 0) {
            JOptionPane.showMessageDialog(vista, "El precio debe ser mayor que 0.");
            return null;
        }

        Genero genero = Genero.valueOf(vista.cboxGenero.getSelectedItem().toString());

        return new Libro(titulo, autor, precio, genero, descripcion);
    }

    private void agregar() {
        Libro nuevo = leerFormulario();

        if (nuevo != null) {
            enviar("AGREGAR", nuevo);
        }
    }

    private void editar() {
        Libro libro = leerFormulario();

        if (libro == null) {
            return;
        }

        int codigo = Integer.parseInt(vista.txtCodigo.getText());

        if (buscarPorCodigo(codigo) == null) {
            JOptionPane.showMessageDialog(vista, "El libro no existe.");
            return;
        }

        libro.setCodigo(codigo);
        enviar("EDITAR", libro);
    }

    private void eliminar() {
        int codigo = Integer.parseInt(vista.txtCodigo.getText());

        if (buscarPorCodigo(codigo) == null) {
            JOptionPane.showMessageDialog(vista, "El libro no existe.");
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(vista,
                "Esta seguro que desea eliminar el libro: " + vista.txtTitulo.getText() + "?",
                "Eliminar",
                JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            enviar("ELIMINAR", codigo);
        }
    }

    private Libro buscarPorCodigo(int codigo) {
        for (Libro l : listaLibros) {
            if (l.getCodigo() == codigo) {
                return l;
            }
        }
        return null;
    }

    private void seleccionarLibro() {
        int fila = vista.tabProductos.getSelectedRow();

        if (fila < 0) {
            return;
        }

        int codigo = (int) modeloTabla.getValueAt(fila, 0);
        Libro libro = buscarPorCodigo(codigo);

        if (libro == null) {
            return;
        }

        vista.txtCodigo.setText(String.valueOf(libro.getCodigo()));
        vista.txtTitulo.setText(libro.getTitulo());
        vista.txtAutor.setText(libro.getAutor());
        vista.txtPrecio.setText(String.valueOf(libro.getPrecio()));
        vista.cboxGenero.setSelectedItem(libro.getGenero().name());
        vista.txtDescripcion.setText(libro.getDescripcion());

        vista.btnAgregar.setEnabled(false);
        vista.btnEditar.setEnabled(true);
        vista.btnEliminar.setEnabled(true);
    }
}
