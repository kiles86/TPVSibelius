package com.mycompany.tpvbar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

/**
 * Pantalla de gestión de productos: alta, edición y baja de productos por categoría.
 *
 * @author Andres
 */
public class GestionProductosFrame extends javax.swing.JFrame {

    /** Tipo de IVA aplicado a los productos de hostelería (10 %). */
    static final BigDecimal TIPO_IVA = new BigDecimal("0.10");
    private static final BigDecimal DIVISOR_IVA = BigDecimal.ONE.add(TIPO_IVA);

    private static final Color COLOR_OSCURO = new Color(35, 45, 52);
    private static final Color COLOR_FONDO = new Color(243, 245, 247);
    private static final Color COLOR_BORDE = new Color(220, 226, 230);
    private static final Color COLOR_ACENTO = new Color(190, 91, 25);
    private static final Color COLOR_ACENTO_SUAVE = new Color(255, 233, 204);
    private static final Color COLOR_TEXTO_SUAVE = new Color(110, 120, 128);
    private static final Color COLOR_PELIGRO = new Color(192, 57, 43);
    private static final Color COLOR_FILA_PAR = new Color(250, 251, 252);
    private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 14);
    private static final Pattern PATRON_PRECIO = Pattern.compile("\\d{1,8}([.,]\\d{1,2})?");

    private final Connection conn;
    private final DefaultListModel<Grupo> modeloGrupos = new DefaultListModel<>();
    private final JList<Grupo> listaGrupos = new JList<>(modeloGrupos);
    private final ProductosTableModel modeloProductos = new ProductosTableModel();
    private final JTable tablaProductos = new JTable(modeloProductos);
    private final TableRowSorter<ProductosTableModel> sorter = new TableRowSorter<>(modeloProductos);
    private final JTextField campoBuscar = new JTextField();
    private final JLabel lblTituloGrupo = new JLabel(" ");
    private final JLabel lblResumenGrupo = new JLabel(" ");
    private final JButton btnNuevo = crearBoton("+  Nuevo producto", COLOR_ACENTO, Color.WHITE);
    private final JButton btnEditar = crearBoton("Editar", Color.WHITE, COLOR_OSCURO);
    private final JButton btnEliminar = crearBoton("Eliminar", Color.WHITE, COLOR_PELIGRO);
    private Runnable alCambiarProductos;
    private boolean hayCambios;

    /**
     * Creates new form GestionProductosFrame
     * @param conn conexión a la base de datos del TPV
     */
    public GestionProductosFrame(Connection conn) {
        initComponents();
        this.conn = conn;

        setTitle("Gestión de productos");
        setContentPane(construirInterfaz());
        setMinimumSize(new Dimension(900, 600));
        setSize(1100, 720);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (hayCambios && alCambiarProductos != null) {
                    alCambiarProductos.run();
                }
            }
        });

        cargarGrupos();
    }

    /**
     * Acción a ejecutar al cerrar la ventana si se ha modificado algún producto.
     * @param accion acción de refresco
     */
    public void setAlCambiarProductos(Runnable accion) {
        this.alCambiarProductos = accion;
    }

    /**
     * Calcula la base imponible a partir del precio con IVA incluido (PVP / 1,10).
     * @param pvp precio de venta al público con IVA incluido
     * @return base imponible redondeada a 2 decimales
     */
    static BigDecimal calcularBase(BigDecimal pvp) {
        return pvp.divide(DIVISOR_IVA, 2, RoundingMode.HALF_UP);
    }

    // ---------------------------------------------------------------- Interfaz

    private JPanel construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(construirCabecera(), BorderLayout.NORTH);
        raiz.add(construirPanelGrupos(), BorderLayout.WEST);
        raiz.add(construirPanelProductos(), BorderLayout.CENTER);
        return raiz;
    }

    private JComponent construirCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_OSCURO);
        cabecera.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Gestión de productos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Crea, edita o elimina productos. La base imponible se calcula automáticamente (PVP / 1,10).");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(190, 200, 207));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(subtitulo);
        cabecera.add(textos, BorderLayout.CENTER);
        return cabecera;
    }

    private JComponent construirPanelGrupos() {
        JLabel titulo = new JLabel("CATEGORÍAS");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titulo.setForeground(COLOR_TEXTO_SUAVE);
        titulo.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));

        listaGrupos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaGrupos.setFixedCellHeight(44);
        listaGrupos.setCellRenderer(new GrupoRenderer());
        listaGrupos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarProductos();
            }
        });

        JScrollPane scroll = new JScrollPane(listaGrupos);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COLOR_BORDE));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JComponent construirPanelProductos() {
        lblTituloGrupo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTituloGrupo.setForeground(COLOR_OSCURO);
        lblResumenGrupo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblResumenGrupo.setForeground(COLOR_TEXTO_SUAVE);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(lblTituloGrupo);
        textos.add(lblResumenGrupo);

        campoBuscar.setFont(FUENTE);
        campoBuscar.setPreferredSize(new Dimension(240, 36));
        campoBuscar.setToolTipText("Buscar producto en la categoría");
        campoBuscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        campoBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltro(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltro(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltro(); }
        });

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(FUENTE);
        lblBuscar.setForeground(COLOR_TEXTO_SUAVE);

        btnNuevo.addActionListener(e -> nuevoProducto());

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        acciones.add(lblBuscar);
        acciones.add(campoBuscar);
        acciones.add(btnNuevo);

        JPanel cabecera = new JPanel(new BorderLayout(10, 0));
        cabecera.setOpaque(false);
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        cabecera.add(textos, BorderLayout.CENTER);
        cabecera.add(acciones, BorderLayout.EAST);

        configurarTabla();
        JScrollPane scrollTabla = new JScrollPane(tablaProductos);
        scrollTabla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        scrollTabla.getViewport().setBackground(Color.WHITE);
        scrollTabla.getVerticalScrollBar().setUnitIncrement(16);

        btnEditar.addActionListener(e -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnEliminar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 180, 175)),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));

        JLabel ayuda = new JLabel("Doble clic o Intro para editar · Supr para eliminar");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(COLOR_TEXTO_SUAVE);

        JPanel botonesPie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botonesPie.setOpaque(false);
        botonesPie.add(btnEditar);
        botonesPie.add(btnEliminar);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        pie.add(ayuda, BorderLayout.WEST);
        pie.add(botonesPie, BorderLayout.EAST);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(scrollTabla, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);

        actualizarBotones();
        return panel;
    }

    private void configurarTabla() {
        tablaProductos.setRowSorter(sorter);
        tablaProductos.setFont(FUENTE);
        tablaProductos.setRowHeight(38);
        tablaProductos.setShowVerticalLines(false);
        tablaProductos.setShowHorizontalLines(true);
        tablaProductos.setGridColor(new Color(236, 239, 241));
        tablaProductos.setIntercellSpacing(new Dimension(0, 1));
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.setSelectionBackground(COLOR_ACENTO_SUAVE);
        tablaProductos.setSelectionForeground(COLOR_OSCURO);
        tablaProductos.setFillsViewportHeight(true);
        tablaProductos.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = tablaProductos.getTableHeader();
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new CabeceraRenderer());

        DefaultTableCellRenderer texto = new CeldaRenderer(SwingConstants.LEFT);
        DefaultTableCellRenderer numero = new CeldaRenderer(SwingConstants.RIGHT);
        tablaProductos.getColumnModel().getColumn(0).setCellRenderer(texto);
        for (int i = 1; i < modeloProductos.getColumnCount(); i++) {
            tablaProductos.getColumnModel().getColumn(i).setCellRenderer(numero);
        }
        tablaProductos.getColumnModel().getColumn(0).setPreferredWidth(360);
        tablaProductos.getColumnModel().getColumn(1).setPreferredWidth(130);
        tablaProductos.getColumnModel().getColumn(2).setPreferredWidth(130);
        tablaProductos.getColumnModel().getColumn(3).setPreferredWidth(110);
        tablaProductos.getColumnModel().getColumn(4).setPreferredWidth(70);

        tablaProductos.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        tablaProductos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tablaProductos.rowAtPoint(e.getPoint()) >= 0) {
                    editarSeleccionado();
                }
            }
        });
        tablaProductos.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "editar");
        tablaProductos.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "editar");
        tablaProductos.getActionMap().put("editar", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { editarSeleccionado(); }
        });
        tablaProductos.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "eliminar");
        tablaProductos.getActionMap().put("eliminar", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { eliminarSeleccionado(); }
        });
    }

    private static JButton crearBoton(String texto, Color fondo, Color frente) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_NEGRITA);
        boton.setBackground(fondo);
        boton.setForeground(frente);
        boton.setOpaque(true);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fondo.equals(Color.WHITE) ? COLOR_BORDE : fondo.darker()),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        return boton;
    }

    private void actualizarBotones() {
        boolean seleccion = tablaProductos.getSelectedRow() >= 0;
        btnEditar.setEnabled(seleccion);
        btnEliminar.setEnabled(seleccion);
        btnNuevo.setEnabled(listaGrupos.getSelectedValue() != null);
    }

    private void aplicarFiltro() {
        String texto = campoBuscar.getText().trim();
        sorter.setRowFilter(texto.isEmpty() ? null : RowFilter.regexFilter("(?iu)" + Pattern.quote(texto), 0));
    }

    // ------------------------------------------------------------------- Datos

    private void cargarGrupos() {
        Grupo seleccionado = listaGrupos.getSelectedValue();
        int idSeleccionado = seleccionado != null ? seleccionado.id : -1;

        List<Grupo> grupos = new ArrayList<>();
        String sql = "SELECT g.idgrupo, g.nombreGrupo, "
                + "(SELECT COUNT(*) FROM productos p WHERE p.grupo = g.idgrupo AND p.esgrupo = 0) AS total "
                + "FROM grupos g ORDER BY g.orden ASC";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                grupos.add(new Grupo(rs.getInt("idgrupo"), rs.getString("nombreGrupo"), rs.getInt("total")));
            }
        } catch (SQLException e) {
            mostrarError("Error cargando categorías", e);
            return;
        }

        modeloGrupos.clear();
        int indice = grupos.isEmpty() ? -1 : 0;
        for (int i = 0; i < grupos.size(); i++) {
            modeloGrupos.addElement(grupos.get(i));
            if (grupos.get(i).id == idSeleccionado) {
                indice = i;
            }
        }
        if (indice >= 0) {
            listaGrupos.setSelectedIndex(indice);
            listaGrupos.ensureIndexIsVisible(indice);
        }
    }

    private void cargarProductos() {
        Grupo grupo = listaGrupos.getSelectedValue();
        List<Producto> productos = new ArrayList<>();
        if (grupo != null) {
            String sql = "SELECT id, nombre, precio, preciobase, tipobase, grupo FROM productos "
                    + "WHERE esgrupo = 0 AND grupo = ? ORDER BY orden ASC, nombre ASC";
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, grupo.id);
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        BigDecimal precio = rs.getBigDecimal("precio");
                        BigDecimal base = rs.getBigDecimal("preciobase");
                        BigDecimal tipo = rs.getBigDecimal("tipobase");
                        productos.add(new Producto(rs.getInt("id"), rs.getString("nombre"), precio,
                                base != null ? base : calcularBase(precio),
                                tipo != null ? tipo : TIPO_IVA, rs.getInt("grupo")));
                    }
                }
            } catch (SQLException e) {
                mostrarError("Error cargando productos", e);
            }
        }
        modeloProductos.setProductos(productos);
        lblTituloGrupo.setText(grupo != null ? grupo.nombre : "Sin categoría");
        lblResumenGrupo.setText(productos.size() == 1 ? "1 producto" : productos.size() + " productos");
        actualizarBotones();
    }

    private Producto productoSeleccionado() {
        int fila = tablaProductos.getSelectedRow();
        return fila < 0 ? null : modeloProductos.getProducto(tablaProductos.convertRowIndexToModel(fila));
    }

    private void nuevoProducto() {
        Grupo grupo = listaGrupos.getSelectedValue();
        if (grupo == null) {
            return;
        }
        ProductoDialog dialogo = new ProductoDialog(null, grupo);
        dialogo.setVisible(true);
        if (!dialogo.aceptado) {
            return;
        }

        String sql = "INSERT INTO productos (nombre, precio, esgrupo, grupo, orden, preciobase, tipobase) "
                + "VALUES (?, ?, 0, ?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, dialogo.nombre);
            pst.setBigDecimal(2, dialogo.precio);
            pst.setInt(3, dialogo.grupo.id);
            pst.setInt(4, siguienteOrden(dialogo.grupo.id));
            pst.setBigDecimal(5, calcularBase(dialogo.precio));
            pst.setBigDecimal(6, TIPO_IVA);
            pst.executeUpdate();
            int idNuevo = -1;
            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    idNuevo = keys.getInt(1);
                }
            }
            hayCambios = true;
            refrescarYSeleccionar(dialogo.grupo.id, idNuevo);
        } catch (SQLException e) {
            mostrarError("Error creando el producto", e);
        }
    }

    private void editarSeleccionado() {
        Producto producto = productoSeleccionado();
        if (producto == null) {
            return;
        }
        ProductoDialog dialogo = new ProductoDialog(producto, listaGrupos.getSelectedValue());
        dialogo.setVisible(true);
        if (!dialogo.aceptado) {
            return;
        }

        boolean cambiaGrupo = dialogo.grupo.id != producto.grupo;
        String sql = cambiaGrupo
                ? "UPDATE productos SET nombre = ?, precio = ?, preciobase = ?, tipobase = ?, grupo = ?, orden = ? WHERE id = ?"
                : "UPDATE productos SET nombre = ?, precio = ?, preciobase = ?, tipobase = ? WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            int i = 1;
            pst.setString(i++, dialogo.nombre);
            pst.setBigDecimal(i++, dialogo.precio);
            pst.setBigDecimal(i++, calcularBase(dialogo.precio));
            pst.setBigDecimal(i++, TIPO_IVA);
            if (cambiaGrupo) {
                pst.setInt(i++, dialogo.grupo.id);
                pst.setInt(i++, siguienteOrden(dialogo.grupo.id));
            }
            pst.setInt(i, producto.id);
            pst.executeUpdate();
            hayCambios = true;
            refrescarYSeleccionar(dialogo.grupo.id, producto.id);
        } catch (SQLException e) {
            mostrarError("Error actualizando el producto", e);
        }
    }

    private void eliminarSeleccionado() {
        Producto producto = productoSeleccionado();
        if (producto == null) {
            return;
        }

        try {
            int mesasAbiertas = contarMesasAbiertasConProducto(producto.id);
            if (mesasAbiertas > 0) {
                JOptionPane.showMessageDialog(this,
                        "No se puede eliminar \"" + producto.nombre + "\" porque está en "
                        + (mesasAbiertas == 1 ? "1 mesa abierta" : mesasAbiertas + " mesas abiertas")
                        + ".\nCobra o retira el producto de esas mesas e inténtalo de nuevo.",
                        "Producto en uso", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            mostrarError("Error comprobando si el producto está en uso", e);
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres eliminar \"" + producto.nombre + "\" ("
                + formatearEuros(producto.precio) + ")?\nEsta acción no se puede deshacer.",
                "Eliminar producto", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try (PreparedStatement pst = conn.prepareStatement("DELETE FROM productos WHERE id = ? AND esgrupo = 0")) {
            pst.setInt(1, producto.id);
            pst.executeUpdate();
            hayCambios = true;
            refrescarYSeleccionar(producto.grupo, -1);
        } catch (SQLException e) {
            mostrarError("Error eliminando el producto", e);
        }
    }

    private int contarMesasAbiertasConProducto(int idProducto) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT p.idpedido) FROM detallepedido d "
                + "JOIN pedidos p ON p.idpedido = d.idpedido WHERE d.idproducto = ? AND p.estado = 0";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, idProducto);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int siguienteOrden(int idGrupo) throws SQLException {
        try (PreparedStatement pst = conn.prepareStatement(
                "SELECT COALESCE(MAX(orden), 0) + 1 FROM productos WHERE grupo = ? AND esgrupo = 0")) {
            pst.setInt(1, idGrupo);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        }
    }

    private boolean existeNombreEnGrupo(String nombre, int idGrupo, int idExcluir) {
        try (PreparedStatement pst = conn.prepareStatement(
                "SELECT COUNT(*) FROM productos WHERE grupo = ? AND esgrupo = 0 AND UPPER(TRIM(nombre)) = UPPER(?) AND id <> ?")) {
            pst.setInt(1, idGrupo);
            pst.setString(2, nombre.trim());
            pst.setInt(3, idExcluir);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private void refrescarYSeleccionar(int idGrupo, int idProducto) {
        for (int i = 0; i < modeloGrupos.size(); i++) {
            if (modeloGrupos.get(i).id == idGrupo) {
                listaGrupos.setSelectedIndex(i);
                break;
            }
        }
        cargarGrupos();
        cargarProductos();
        if (idProducto < 0) {
            return;
        }
        for (int i = 0; i < modeloProductos.getRowCount(); i++) {
            if (modeloProductos.getProducto(i).id == idProducto) {
                int vista = tablaProductos.convertRowIndexToView(i);
                if (vista >= 0) {
                    tablaProductos.setRowSelectionInterval(vista, vista);
                    tablaProductos.scrollRectToVisible(tablaProductos.getCellRect(vista, 0, true));
                }
                break;
            }
        }
    }

    private void mostrarError(String mensaje, Exception e) {
        JOptionPane.showMessageDialog(this, mensaje + ":\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    static String formatearEuros(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-ES"));
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        return formato.format(valor) + " €";
    }

    static BigDecimal parsearPrecio(String texto) {
        String limpio = texto == null ? "" : texto.trim().replace("€", "").trim();
        if (!PATRON_PRECIO.matcher(limpio).matches()) {
            return null;
        }
        return new BigDecimal(limpio.replace(',', '.')).setScale(2, RoundingMode.UNNECESSARY);
    }

    // ------------------------------------------------------------ Tipos internos

    private static final class Grupo {
        final int id;
        final String nombre;
        final int total;

        Grupo(int id, String nombre, int total) {
            this.id = id;
            this.nombre = nombre == null ? "" : nombre;
            this.total = total;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    private static final class Producto {
        final int id;
        final String nombre;
        final BigDecimal precio;
        final BigDecimal base;
        final BigDecimal tipo;
        final int grupo;

        Producto(int id, String nombre, BigDecimal precio, BigDecimal base, BigDecimal tipo, int grupo) {
            this.id = id;
            this.nombre = nombre;
            this.precio = precio;
            this.base = base;
            this.tipo = tipo;
            this.grupo = grupo;
        }
    }

    private static final class ProductosTableModel extends AbstractTableModel {
        private static final String[] COLUMNAS = {"Producto", "PVP (IVA incl.)", "Base imponible", "Cuota IVA", "IVA"};
        private List<Producto> productos = new ArrayList<>();

        void setProductos(List<Producto> productos) {
            this.productos = productos;
            fireTableDataChanged();
        }

        Producto getProducto(int fila) {
            return productos.get(fila);
        }

        @Override public int getRowCount() { return productos.size(); }
        @Override public int getColumnCount() { return COLUMNAS.length; }
        @Override public String getColumnName(int columna) { return COLUMNAS[columna]; }

        @Override
        public Object getValueAt(int fila, int columna) {
            Producto p = productos.get(fila);
            switch (columna) {
                case 0: return p.nombre;
                case 1: return formatearEuros(p.precio);
                case 2: return formatearEuros(p.base);
                case 3: return formatearEuros(p.precio.subtract(p.base));
                default: return p.tipo.movePointRight(2).stripTrailingZeros().toPlainString() + " %";
            }
        }
    }

    private static final class CeldaRenderer extends DefaultTableCellRenderer {
        CeldaRenderer(int alineacion) {
            setHorizontalAlignment(alineacion);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : COLOR_FILA_PAR);
                setForeground(column <= 1 ? COLOR_OSCURO : COLOR_TEXTO_SUAVE);
            }
            setFont(column <= 1 ? FUENTE_NEGRITA : FUENTE);
            return this;
        }
    }

    private static final class CabeceraRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(COLOR_TEXTO_SUAVE);
            setBackground(new Color(236, 240, 243));
            setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.RIGHT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDE),
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)));
            return this;
        }
    }

    private static final class GrupoRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            Grupo grupo = (Grupo) value;
            JPanel celda = new JPanel(new BorderLayout());
            celda.setOpaque(true);
            celda.setBackground(isSelected ? COLOR_ACENTO_SUAVE : Color.WHITE);
            celda.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, isSelected ? COLOR_ACENTO : Color.WHITE),
                    BorderFactory.createEmptyBorder(0, 12, 0, 14)));

            JLabel nombre = new JLabel(grupo.nombre);
            nombre.setFont(isSelected ? FUENTE_NEGRITA : FUENTE);
            nombre.setForeground(isSelected ? new Color(120, 55, 20) : COLOR_OSCURO);

            JLabel total = new JLabel(String.valueOf(grupo.total));
            total.setFont(new Font("Segoe UI", Font.BOLD, 12));
            total.setForeground(isSelected ? COLOR_ACENTO : COLOR_TEXTO_SUAVE);

            celda.add(nombre, BorderLayout.CENTER);
            celda.add(total, BorderLayout.EAST);
            return celda;
        }
    }

    /** Diálogo de alta y edición de un producto con cálculo automático de la base imponible. */
    private final class ProductoDialog extends JDialog {
        private final JTextField campoNombre = new JTextField();
        private final JTextField campoPrecio = new JTextField();
        private final JComboBox<Grupo> comboGrupo = new JComboBox<>();
        private final JLabel lblBase = new JLabel();
        private final JLabel lblCuota = new JLabel();
        private final JLabel lblError = new JLabel(" ");
        private final int idProducto;
        boolean aceptado;
        String nombre;
        BigDecimal precio;
        Grupo grupo;

        ProductoDialog(Producto producto, Grupo grupoInicial) {
            super(GestionProductosFrame.this, producto == null ? "Nuevo producto" : "Editar producto", true);
            this.idProducto = producto == null ? -1 : producto.id;

            for (int i = 0; i < modeloGrupos.size(); i++) {
                Grupo g = modeloGrupos.get(i);
                comboGrupo.addItem(g);
                if (grupoInicial != null && g.id == grupoInicial.id) {
                    comboGrupo.setSelectedItem(g);
                }
            }
            if (producto != null) {
                campoNombre.setText(producto.nombre);
                campoPrecio.setText(producto.precio.toPlainString().replace('.', ','));
            }

            setContentPane(construir(producto == null ? "Nuevo producto" : "Editar producto"));
            getRootPane().setDefaultButton((JButton) getRootPane().getClientProperty("btnGuardar"));
            getRootPane().registerKeyboardAction(e -> dispose(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
            actualizarCalculo();
            pack();
            setMinimumSize(new Dimension(460, getHeight()));
            setResizable(false);
            setLocationRelativeTo(GestionProductosFrame.this);
        }

        private JPanel construir(String titulo) {
            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lblTitulo.setForeground(Color.WHITE);
            JPanel cabecera = new JPanel(new BorderLayout());
            cabecera.setBackground(COLOR_OSCURO);
            cabecera.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
            cabecera.add(lblTitulo);

            estilizarCampo(campoNombre);
            estilizarCampo(campoPrecio);
            campoPrecio.setHorizontalAlignment(SwingConstants.RIGHT);
            comboGrupo.setFont(FUENTE);
            comboGrupo.setBackground(Color.WHITE);
            comboGrupo.setPreferredSize(new Dimension(0, 36));
            campoPrecio.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { actualizarCalculo(); }
                @Override public void removeUpdate(DocumentEvent e) { actualizarCalculo(); }
                @Override public void changedUpdate(DocumentEvent e) { actualizarCalculo(); }
            });

            JPanel formulario = new JPanel(new GridBagLayout());
            formulario.setBackground(Color.WHITE);
            formulario.setBorder(BorderFactory.createEmptyBorder(18, 20, 6, 20));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            c.insets = new Insets(0, 0, 4, 0);

            agregarCampo(formulario, c, "Descripción", campoNombre);
            agregarCampo(formulario, c, "Categoría", comboGrupo);
            agregarCampo(formulario, c, "Precio de venta (IVA incluido) €", campoPrecio);

            JPanel calculo = new JPanel(new GridBagLayout());
            calculo.setBackground(new Color(247, 249, 250));
            calculo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)));
            GridBagConstraints cc = new GridBagConstraints();
            cc.insets = new Insets(2, 0, 2, 0);
            agregarFilaCalculo(calculo, cc, 0, "Base imponible (PVP / 1,10)", lblBase);
            agregarFilaCalculo(calculo, cc, 1, "Cuota IVA (10 %)", lblCuota);
            c.insets = new Insets(6, 0, 4, 0);
            formulario.add(calculo, c);

            lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblError.setForeground(COLOR_PELIGRO);
            formulario.add(lblError, c);

            JButton btnCancelar = crearBoton("Cancelar", Color.WHITE, COLOR_OSCURO);
            JButton btnGuardar = crearBoton("Guardar", COLOR_ACENTO, Color.WHITE);
            btnCancelar.addActionListener(e -> dispose());
            btnGuardar.addActionListener(e -> guardar());
            getRootPane().putClientProperty("btnGuardar", btnGuardar);

            JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            botones.setBackground(Color.WHITE);
            botones.setBorder(BorderFactory.createEmptyBorder(6, 20, 18, 20));
            botones.add(btnCancelar);
            botones.add(btnGuardar);

            JPanel raiz = new JPanel(new BorderLayout());
            raiz.setBackground(Color.WHITE);
            raiz.add(cabecera, BorderLayout.NORTH);
            raiz.add(formulario, BorderLayout.CENTER);
            raiz.add(botones, BorderLayout.SOUTH);
            return raiz;
        }

        private void estilizarCampo(JTextField campo) {
            campo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            campo.setPreferredSize(new Dimension(0, 38));
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        }

        private void agregarCampo(JPanel panel, GridBagConstraints c, String etiqueta, JComponent campo) {
            JLabel lbl = new JLabel(etiqueta);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(COLOR_TEXTO_SUAVE);
            c.insets = new Insets(0, 0, 4, 0);
            panel.add(lbl, c);
            c.insets = new Insets(0, 0, 12, 0);
            panel.add(campo, c);
        }

        private void agregarFilaCalculo(JPanel panel, GridBagConstraints c, int fila, String etiqueta, JLabel valor) {
            JLabel lbl = new JLabel(etiqueta);
            lbl.setFont(FUENTE);
            lbl.setForeground(COLOR_TEXTO_SUAVE);
            valor.setFont(FUENTE_NEGRITA);
            valor.setForeground(COLOR_OSCURO);
            valor.setHorizontalAlignment(SwingConstants.RIGHT);
            c.gridy = fila;
            c.gridx = 0;
            c.weightx = 1;
            c.anchor = GridBagConstraints.WEST;
            panel.add(lbl, c);
            c.gridx = 1;
            c.weightx = 0;
            c.anchor = GridBagConstraints.EAST;
            panel.add(valor, c);
        }

        private void actualizarCalculo() {
            BigDecimal pvp = parsearPrecio(campoPrecio.getText());
            if (pvp == null) {
                lblBase.setText("—");
                lblCuota.setText("—");
                return;
            }
            BigDecimal base = calcularBase(pvp);
            lblBase.setText(formatearEuros(base));
            lblCuota.setText(formatearEuros(pvp.subtract(base)));
        }

        private void guardar() {
            String texto = campoNombre.getText().trim().replaceAll("\\s+", " ");
            BigDecimal pvp = parsearPrecio(campoPrecio.getText());
            Grupo g = (Grupo) comboGrupo.getSelectedItem();

            if (texto.isEmpty()) {
                mostrarErrorCampo("Escribe la descripción del producto.", campoNombre);
                return;
            }
            if (texto.length() > 100) {
                mostrarErrorCampo("La descripción no puede superar los 100 caracteres.", campoNombre);
                return;
            }
            if (pvp == null || pvp.signum() <= 0) {
                mostrarErrorCampo("Introduce un precio válido mayor que 0 (por ejemplo 1,50).", campoPrecio);
                return;
            }
            if (g == null) {
                lblError.setText("Selecciona una categoría.");
                return;
            }
            if (existeNombreEnGrupo(texto, g.id, idProducto)) {
                int r = JOptionPane.showConfirmDialog(this,
                        "Ya existe un producto llamado \"" + texto + "\" en " + g.nombre + ".\n¿Guardar de todos modos?",
                        "Producto duplicado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (r != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            nombre = texto;
            precio = pvp;
            grupo = g;
            aceptado = true;
            dispose();
        }

        private void mostrarErrorCampo(String mensaje, JTextField campo) {
            lblError.setText(mensaje);
            campo.requestFocusInWindow();
            campo.selectAll();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
