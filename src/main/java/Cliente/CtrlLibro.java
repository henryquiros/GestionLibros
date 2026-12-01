
package Cliente;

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
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;


public class CtrlLibro {
    private Socket socket;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;
    private DefaultTableModel modeloTabla;
    private ArrayList<Libro> listaProductos = new ArrayList<>();
    private GestionLibros vista;
    private static final Logger logger = Logger.getLogger(CtrlLibro.class.getName());

    public void iniciar() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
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
            conectarServidor();

            vista.setVisible(true);
        });
    }

    public void registrarEventos() {
        vista.btnAgregar.addActionListener(e -> agregar());
        vista.btnEditar.addActionListener(e -> editar());
        vista.btnEliminar.addActionListener(e -> eliminar());
        vista.btnLimpiar.addActionListener(e -> limpiarFormulario());
        vista.tabProductos.getSelectionModel().addListSelectionListener(e -> seleccionarProducto());
    }

    private void conectarServidor() {
        try {
            socket = new Socket("localhost", 5000);
            salida = new ObjectOutputStream(socket.getOutputStream());
            entrada = new ObjectInputStream(socket.getInputStream());

            new Thread(() -> {
                try {
                    while (true) {
                        Object mensaje = entrada.readObject();

                        if (mensaje instanceof String) {
                            manejarRespuesta((String) mensaje);
                        } else if (mensaje instanceof ArrayList) {
                            actualizarTabla((ArrayList<Producto>) mensaje);
                        } else if (mensaje instanceof Integer) {
                            vista.setTitle("Cliente #" + mensaje);
                        }
                    }
                } catch (Exception ex) {
                    System.out.println("Conexion cerrada.");
                }
            }).start();

            solicitarLista();
        } catch (IOException ex) {
            System.out.println("Exception: " + ex.getMessage());
        }
    }

    private void manejarRespuesta(String respuesta) {
        if (respuesta.equals("OK_AGREGADO")) {
            JOptionPane.showMessageDialog(vista, "Producto agregado con exito.");
            limpiarFormulario();
        } else if (respuesta.equals("OK_EDITADO")) {
            JOptionPane.showMessageDialog(vista, "Producto editado con exito.");
            limpiarFormulario();
        } else if (respuesta.equals("OK_ELIMINADO")) {
            JOptionPane.showMessageDialog(vista, "Producto eliminado con exito.");
            limpiarFormulario();
        } else if (respuesta.equals("ERROR_SQL")) {
            JOptionPane.showMessageDialog(vista, "Error en base de datos.");
        } else if (respuesta.equals("ERROR_DATOS")) {
            JOptionPane.showMessageDialog(vista, "Datos invalidos.");
        } else if (respuesta.equals("ERROR_ACCION")) {
            JOptionPane.showMessageDialog(vista, "Accion invalida.");
        } else if (respuesta.equals("ACTUALIZAR")) {
            solicitarLista();
        }

    }

    private void actualizarTabla(ArrayList<Producto> lista) {
        listaProductos = lista;
        modeloTabla.setRowCount(0);

        for (Producto p : lista) {
            modeloTabla.addRow(new Object[]{
                p.getCodigo(),
                p.getNombre(),
                "$" + p.getPrecio(),
                p.getCategoria()
            });
        }
    }

    private void solicitarLista() {
        try {
            salida.writeObject("LISTAR");
            salida.flush();
        } catch (IOException ex) {
            System.out.println("Error solicitando lista");
        }
    }

    private void limpiarFormulario() {
        vista.txtCodigo.setText("");
        vista.txtNombre.setText("");
        vista.txtPrecio.setText("");
        vista.txtDescripcion.setText("");
        vista.cboxCategoria.setSelectedIndex(0);
        vista.tabProductos.clearSelection();

        vista.btnAgregar.setEnabled(true);
        vista.btnEliminar.setEnabled(false);
        vista.btnEditar.setEnabled(false);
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
        modeloTabla.addColumn("Nombre");
        modeloTabla.addColumn("Precio");
        modeloTabla.addColumn("Categoria");
        vista.tabProductos.setModel(modeloTabla);

        vista.tabProductos.getColumnModel().getColumn(0).setPreferredWidth(100);
        vista.tabProductos.getColumnModel().getColumn(1).setPreferredWidth(300);
        vista.tabProductos.getColumnModel().getColumn(2).setPreferredWidth(100);
        vista.tabProductos.getColumnModel().getColumn(3).setPreferredWidth(100);

        vista.txtCodigo.setEnabled(false);
        limpiarFormulario();
    }

    private void agregar() {
        try {
            String nombre = vista.txtNombre.getText();
            double precio = Double.parseDouble(vista.txtPrecio.getText());
            Categoria categoria = Categoria.valueOf(vista.cboxCategoria.getSelectedItem().toString());
            String descripcion = vista.txtDescripcion.getText();

            Producto nuevo = new Producto(nombre, precio, categoria, descripcion);

            salida.writeObject("AGREGAR");
            salida.writeObject(nuevo);
            salida.flush();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "El precio debe ser un valor numerico");
        } catch (IOException ex) {
            System.out.println("Exception: " + ex.getMessage());
        }
    }

    private void editar() {
        try {
            int codigo = Integer.parseInt(vista.txtCodigo.getText());
            String nombre = vista.txtNombre.getText();
            double precio = Double.parseDouble(vista.txtPrecio.getText());
            Categoria categoria = Categoria.valueOf(vista.cboxCategoria.getSelectedItem().toString());
            String descripcion = vista.txtDescripcion.getText();

            Producto editar = new Producto(codigo, nombre, precio, categoria, descripcion);

            salida.writeObject("EDITAR");
            salida.writeObject(editar);
            salida.flush();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "El precio debe ser un valor numerico");
        } catch (IOException ex) {
            System.out.println("Exception: " + ex.getMessage());
        }
    }

    private void eliminar() {
        try {
            int confirmar = JOptionPane.showConfirmDialog(vista,
                    "Esta seguro que desea eliminar el producto: " + vista.txtNombre.getText() + "?",
                    "Eliminar",
                    JOptionPane.YES_NO_OPTION);

            if (confirmar == JOptionPane.YES_OPTION) {
                int codigo = Integer.parseInt(vista.txtCodigo.getText());

                salida.writeObject("ELIMINAR");
                salida.writeObject(codigo);
                salida.flush();
            }

        } catch (IOException ex) {
            System.out.println("Exception: " + ex.getMessage());
        }
    }

    private void seleccionarProducto() {
        int indiceFila = vista.tabProductos.getSelectedRow();

        if (indiceFila >= 0) {
            Producto producto = listaProductos.get(indiceFila);

            vista.txtCodigo.setText(producto.getCodigo() + "");
            vista.txtDescripcion.setText(producto.getDescripcion());
            vista.txtNombre.setText(producto.getNombre());
            vista.txtPrecio.setText(String.valueOf(producto.getPrecio()));
            vista.cboxCategoria.setSelectedItem(producto.getCategoria().toString());

            vista.btnAgregar.setEnabled(false);
            vista.btnEliminar.setEnabled(true);
            vista.btnEditar.setEnabled(true);
        }
    }

}
}
