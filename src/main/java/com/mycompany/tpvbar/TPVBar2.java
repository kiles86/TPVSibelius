/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.tpvbar;


import java.awt.*;
import java.awt.print.*;
import java.awt.print.PrinterJob;
import java.awt.print.PrinterException;
import java.awt.CardLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
// import javafx.print.Printer;
import javax.imageio.ImageIO;


/**
 *
 * @author Andres
 */
public final class TPVBar2 extends javax.swing.JFrame {
    
    private int idPedido;
    Connection conn;
    private JButton grupoSeleccionado;
    private Map<Integer, JPanel> panelesPorGrupo = new HashMap<>();
    private CardLayout cardLayout;
    int mesaActual;
    String nombreMesaActual;
    // int idPedido = obtenerOPrepararPedidoActivo();
    
    /**
     * Constructor de pantalla TPVBar2
     * @param conn
     * @param idPedido
     */
    public TPVBar2(Connection conn, int idPedido) {
        initComponents();
        configurarPresentacionPrincipal();
        
        this.conn = conn;
        this.idPedido = obtenerOPrepararPedidoActivo(conn);
        if (idPedido == -1){
            JOptionPane.showMessageDialog(null, "Error al recuperar el pedido: " + idPedido);
        }
        System.out.println(this.idPedido);
        cargarDetallePedido(idPedido);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Tabla de productos
        
        // Columnas del modelo: 0 Producto, 1 Precio, 2 Cantidad, 3 Modificar, 4 Eliminar, 5 ID
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"Producto", "Precio", "Cantidad", "Modificar", "Eliminar", "ID"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        miTabla.setModel(modelo);
        configurarTablaPedido();

        // Total
        miTotal.setText("Total: 0.00 €");

        cargarGruposYProductos();
        cargarDatosIniciales();
        configurarListenersTabla();
        
        revalidate();
        repaint();
    }

    private void configurarPresentacionPrincipal() {
        Color fondo = new Color(242, 245, 247);
        Color texto = new Color(35, 45, 52);
        Color borde = new Color(211, 219, 224);

        setTitle("TPVBar | Punto de venta");
        setBackground(fondo);
        jPanel1.removeAll();
        jPanel1.setLayout(new BorderLayout(12, 12));
        jPanel1.setBackground(fondo);
        jPanel1.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelPedido = new JPanel(new BorderLayout(8, 8));
        panelPedido.setBackground(fondo);
        panelPedido.setPreferredSize(new Dimension(390, 600));

        lblMesaSeleccionada.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblMesaSeleccionada.setForeground(texto);
        lblMesaSeleccionada.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        panelPedido.add(lblMesaSeleccionada, BorderLayout.NORTH);

        miTabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        miTabla.setRowHeight(36);
        miTabla.setFillsViewportHeight(true);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(borde));
        panelPedido.add(jScrollPane1, BorderLayout.CENTER);

        JPanel piePedido = new JPanel(new BorderLayout(8, 8));
        piePedido.setBackground(fondo);
        miTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        miTotal.setForeground(new Color(190, 91, 25));
        piePedido.add(miTotal, BorderLayout.NORTH);
        tecladoPantalla.setLayout(new GridLayout(1, 0, 8, 8));
        tecladoPantalla.setBackground(fondo);
        for (JButton boton : new JButton[]{botonGrupos, btnEditProducts, btnOpciones}) {
            boton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            boton.setFocusPainted(false);
        }
        piePedido.add(tecladoPantalla, BorderLayout.CENTER);
        panelPedido.add(piePedido, BorderLayout.SOUTH);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        barraAcciones.setBackground(fondo);
        for (JButton boton : new JButton[]{botonBorrar, cerrarMesa, botonImprimir, btnSelMesas}) {
            boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
            boton.setFocusPainted(false);
            boton.setMargin(new Insets(12, 14, 12, 14));
            boton.setPreferredSize(new Dimension(132, 56));
        }
        botonBorrar.setBackground(new Color(174, 55, 48));
        botonBorrar.setForeground(Color.WHITE);
        botonBorrar.setOpaque(true);
        cerrarMesa.setBackground(new Color(38, 119, 91));
        cerrarMesa.setForeground(Color.WHITE);
        cerrarMesa.setOpaque(true);
        barraAcciones.add(botonBorrar);
        barraAcciones.add(cerrarMesa);
        barraAcciones.add(botonImprimir);
        barraAcciones.add(btnSelMesas);

        configurarScrollCatalogo(jScrollPane2, panelBotones, borde);
        configurarScrollCatalogo(jScrollPane3, panelPrincipal, borde);
        panelBotones.setLayout(new GridBagLayout());
        panelPrincipal.setLayout(new GridBagLayout());

        JSplitPane catalogos = new JSplitPane(JSplitPane.VERTICAL_SPLIT, jScrollPane2, jScrollPane3);
        catalogos.setResizeWeight(0.32);
        catalogos.setDividerLocation(0.32);
        catalogos.setDividerSize(8);
        catalogos.setBorder(null);

        JPanel panelCatalogo = new JPanel(new BorderLayout(8, 8));
        panelCatalogo.setBackground(fondo);
        panelCatalogo.add(barraAcciones, BorderLayout.NORTH);
        panelCatalogo.add(catalogos, BorderLayout.CENTER);

        JSplitPane contenido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelPedido, panelCatalogo);
        contenido.setResizeWeight(0.36);
        contenido.setDividerLocation(0.36);
        contenido.setDividerSize(8);
        contenido.setBorder(null);
        jPanel1.add(contenido, BorderLayout.CENTER);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(jPanel1, BorderLayout.CENTER);

        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        int ancho = Math.min(1440, pantalla.width - 40);
        int alto = Math.min(920, pantalla.height - 80);
        setMinimumSize(new Dimension(Math.min(820, ancho), Math.min(560, alto)));
        setSize(ancho, alto);
        setLocationRelativeTo(null);
    }

    private void configurarScrollCatalogo(JScrollPane scroll, JPanel contenido, Color borde) {
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setBorder(BorderFactory.createLineBorder(borde));
        scroll.getViewport().setBackground(Color.WHITE);
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    private void prepararBotonGrupo(JButton boton) {
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        boton.setForeground(new Color(35, 45, 52));
        boton.setBackground(Color.WHITE);
        boton.setOpaque(true);
        boton.setFocusPainted(false);
        boton.setHorizontalAlignment(SwingConstants.CENTER);
        boton.setHorizontalTextPosition(SwingConstants.CENTER);
        boton.setVerticalTextPosition(SwingConstants.BOTTOM);
        boton.setIconTextGap(2);
        boton.setMargin(new Insets(3, 4, 3, 4));
        boton.setPreferredSize(new Dimension(108, 72));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 230)),
                BorderFactory.createEmptyBorder(3, 4, 3, 4)));
    }

    private void prepararBotonProducto(JButton boton) {
        boton.setIcon(null);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        boton.setForeground(new Color(35, 45, 52));
        boton.setBackground(Color.WHITE);
        boton.setOpaque(true);
        boton.setFocusPainted(false);
        boton.setHorizontalAlignment(SwingConstants.CENTER);
        boton.setMargin(new Insets(2, 5, 2, 5));
        boton.setPreferredSize(new Dimension(108, 60));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 230)),
                BorderFactory.createEmptyBorder(2, 4, 2, 4)));
    }

    private void agregarBotonCatalogo(JPanel panel, JButton boton, int columnas) {
        int indice = panel.getComponentCount();
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = indice % columnas;
        constraints.gridy = indice / columnas;
        constraints.weightx = 1;
        constraints.anchor = GridBagConstraints.NORTH;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(3, 3, 3, 3);
        panel.add(boton, constraints);
    }

    private void agregarRellenoVertical(JPanel panel, int columnas) {
        int filas = (panel.getComponentCount() + columnas - 1) / columnas;
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = filas;
        constraints.gridwidth = columnas;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.VERTICAL;
        panel.add(Box.createVerticalGlue(), constraints);
    }

    private void marcarGrupoSeleccionado(JButton boton) {
        if (grupoSeleccionado != null) {
            grupoSeleccionado.setBackground(Color.WHITE);
            grupoSeleccionado.setForeground(new Color(35, 45, 52));
            grupoSeleccionado.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 226, 230)),
                    BorderFactory.createEmptyBorder(3, 4, 3, 4)));
        }

        grupoSeleccionado = boton;
        grupoSeleccionado.setBackground(new Color(255, 233, 204));
        grupoSeleccionado.setForeground(new Color(120, 55, 20));
        grupoSeleccionado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 91, 25), 2),
                BorderFactory.createEmptyBorder(2, 3, 2, 3)));
    }
    
    // Abrimos o creamos el pedido
    private static int obtenerOPrepararPedidoActivo(Connection conn){
        int idPedido = -1;
        
        try{
            PreparedStatement psMesa = conn.prepareStatement("SELECT valorint FROM valores WHERE estado = ?");
            psMesa.setString(1, "mesaActual");
            ResultSet rsMesa = psMesa.executeQuery();
            int idMesa = -1;
            
            if (rsMesa.next()){
                idMesa = rsMesa.getInt("valorint");
            }
            
            if (idMesa != -1){
                PreparedStatement ps = conn.prepareStatement("SELECT idpedido FROM pedidos WHERE idmesa = ? AND estado = 0 ORDER BY fecha DESC LIMIT 1");
                ps.setInt(1, idMesa);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()){
                    idPedido = rs.getInt("idpedido");
                }
                else{
                    PreparedStatement ps2 = conn.prepareStatement("INSERT INTO pedidos (idmesa, fecha, estado) VALUES (?, NOW(), 0)", Statement.RETURN_GENERATED_KEYS);
                    ps2.setInt(1, idMesa);
                    ps2.executeUpdate();
                    
                    ResultSet rs2 = ps2.getGeneratedKeys();
                    
                    if (rs2.next()){
                        idPedido = rs2.getInt(1);
                    }
                }
            }
        } catch (SQLException ex){
            ex.printStackTrace();
        }

        return idPedido;
    }
    
    // Cargamos los detalles del pedido en la tabla
    private void cargarDetallePedido(int idPedido){
        try{
            DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
            modelo.setRowCount(0); // Limpiar la tabla antes de cargarla
            
            String sql = "SELECT idproducto, precio, cantidad, nombreproducto FROM vdetalles WHERE idpedido = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idPedido);
            ResultSet rs = ps.executeQuery();
            
            while(rs.next()){
                String producto = rs.getString("nombreproducto");
                double precio = rs.getDouble("precio");
                int cantidad = rs.getInt("cantidad");
                int idProd = rs.getInt("idproducto");
                
                modelo.addRow(new Object[]{
                    producto, precio, cantidad, "Modificar", "Eliminar", idProd
                });
            }
            rs.close();
            ps.close();
        } catch (SQLException ex){
            ex.printStackTrace();
        }
    }
    
    public void refrescarDatos(){
        try{
            int mesaActual = obtenerMesaActualDeBD();
            if (mesaActual == -1){
                lblMesaSeleccionada.setText("Ninguna mesa seleccionada");
                limpiarTabla();
                return;
            }
            
            this.mesaActual = mesaActual;
            this.idPedido = obtenerOPrepararPedidoActivo(conn); // Devuelve ID Pedido Activo de la mesa actual
            
            String nombreMesa = obtenerNombreMesa(mesaActual);
            lblMesaSeleccionada.setText(nombreMesa);
            
            if (idPedido > -1){
                limpiarTabla();
                cargarDatosIniciales();
                // actualizarTotal();
                System.out.println("Hay pedido abierto ( " + idPedido + " ) en la mesa " + mesaActual);
            } else {
                limpiarTabla();
                // actualizarTotal();
                System.out.println("No hay pedido abierto");
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
    }
    
    private int obtenerMesaActualDeBD() throws SQLException{
        int idMesa = -1;
        String sql = "SELECT valorint FROM valores WHERE estado = 'mesaActual' LIMIT 1";
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                idMesa = rs.getInt("valorint");
                System.out.println("Mesa: " + idMesa);
            }
        }
        return idMesa;
    }
    
    private String obtenerNombreMesa(int idMesa) throws SQLException{
        String nombre = "Desconocida";
        String sql = "SELECT nombre FROM mesas WHERE idmesa = ?";
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, idMesa);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                nombre = rs.getString("nombre");
            }
        }
        return nombre;
    }
   
    private void limpiarTabla(){
        DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
        modelo.setRowCount(0);
        actualizarTotal();
    }
    
    // cargamos las imagenes de los productos o grupos
    private ImageIcon cargarImagen(String nombre){
        return cargarImagen(nombre, null);
    }

    private ImageIcon cargarImagen(String nombre, String grupo){
        String base = "/com/mycompany/tpvbar/imagenes/";
        String[] rutas = grupo == null
                ? new String[]{base + nombre + ".bmp"}
                : new String[]{base + grupo + "/" + nombre + ".bmp", base + nombre + ".bmp"};

        for (String ruta : rutas){
            try (InputStream imagen = TPVBar2.class.getResourceAsStream(ruta)){
                if (imagen != null){
                    BufferedImage original = ImageIO.read(imagen);
                    if (original != null){
                        Image escalada = original.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                        return new ImageIcon(escalada);
                    }
                }
            } catch (java.io.IOException e){
                e.printStackTrace();
            }
        }
        return null;
    }
    
    // Montamos los botones de grupos y productos
    private void cargarGruposYProductos() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM grupos ORDER BY orden ASC");

            List<Map<String, Object>> grupos = new ArrayList<>();
            Map<Integer, JButton> botonesPorGrupo = new HashMap<>();

            // Recorremos grupos
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", rs.getInt("idgrupo"));
                item.put("nombre", rs.getString("nombreGrupo"));
                item.put("orden", rs.getInt("orden"));
                grupos.add(item);
            }

            // Crea botones de grupo
            for (Map<String, Object> grupo : grupos) {
                int id = (int) grupo.get("id");
                String nombre = (String) grupo.get("nombre");

                ImageIcon iconoGrupo = cargarImagen(nombre);
                JButton botonGrupo = new JButton(nombre, iconoGrupo);
                prepararBotonGrupo(botonGrupo);

                botonGrupo.addActionListener(e -> {
                    cargarProductosDelGrupo(id); // Mostrar productos al hacer clic
                    guardarGrupoActual(id);
                    marcarGrupoSeleccionado(botonGrupo);
                });

                agregarBotonCatalogo(panelBotones, botonGrupo, 5);
                botonesPorGrupo.put(id, botonGrupo);
            }

            agregarRellenoVertical(panelBotones, 5);
            panelBotones.revalidate();
            panelBotones.repaint();

            if (!grupos.isEmpty()) {
                int grupoActual = obtenerGrupoActual();
                if (!botonesPorGrupo.containsKey(grupoActual)) {
                    grupoActual = (int) grupos.get(0).get("id");
                }
                cargarProductosDelGrupo(grupoActual);
                marcarGrupoSeleccionado(botonesPorGrupo.get(grupoActual));
                guardarGrupoActual(grupoActual);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando productos: " + e.getMessage());
        }
    }

    
    private void cargarProductosDelGrupo(int grupoId) {
        try {
            String sql = "SELECT p.*, g.nombreGrupo FROM productos p JOIN grupos g ON p.grupo = g.idgrupo WHERE p.grupo = ? ORDER BY p.orden ASC";
            PreparedStatement st = conn.prepareStatement(sql);
            st.setInt(1, grupoId);
            ResultSet rs = st.executeQuery();

            panelPrincipal.removeAll();
            panelPrincipal.setLayout(new GridBagLayout());

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String nombreFormateado = "<html><center>" + dividirTexto(nombre, 12) + "</center></html>";
                double precio = rs.getDouble("precio");

                JButton botonProducto = new JButton(nombreFormateado);
                prepararBotonProducto(botonProducto);

                botonProducto.addActionListener(e -> {
                    insertarProductoEnPedido(id, precio, nombre);
                });

                agregarBotonCatalogo(panelPrincipal, botonProducto, 6);
            }

            agregarRellenoVertical(panelPrincipal, 6);
            panelPrincipal.revalidate();
            panelPrincipal.repaint();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando productos del grupo: " + e.getMessage());
        }
    }
    
    private String dividirTexto(String texto, int maxLongitud){
        StringBuilder sb = new StringBuilder();
        String[] palabras = texto.split(" ");
        int longitudActual = 0;
        
        for (String palabra : palabras){
            if (longitudActual + palabra.length() > maxLongitud){
                sb.append("<br>");
                longitudActual = 0;
            }
            sb.append(palabra).append(" ");
            longitudActual += palabra.length() +1;
        }
        
        return sb.toString().trim();
    }


    private void mostrarUltimoGrupo() throws SQLException {
        try{
            PreparedStatement ps = conn.prepareStatement("SELECT valorint FROM valores WHERE estado = ?");
            ps.setString(1, "grupoActual");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int idGrupo = rs.getInt("valorint");
                cardLayout.show(panelPrincipal, String.valueOf(idGrupo));
                // System.out.println("Grupo activo: " + idGrupo);
            } else if (!panelesPorGrupo.isEmpty()){
                cardLayout.first(panelPrincipal);
            }
            
        } catch (SQLException ex){
            ex.printStackTrace();
        }
    }

    private int obtenerGrupoActual() {
        try (PreparedStatement ps = conn.prepareStatement("SELECT valorint FROM valores WHERE estado = ?")) {
            ps.setString(1, "grupoActual");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("valorint");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void guardarGrupoActual(int idGrupo) {
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE valores set valorint = ? WHERE estado = ?");
            ps.setInt(1, idGrupo);
            ps.setString(2, "grupoActual");
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void insertarProductoEnPedido(int idProducto, double precioProducto, String nombreproducto) {
        
        if (idPedido == -1){
            JOptionPane.showMessageDialog(this, "No se puede crear o recuperar el pedido");
            return;
        }
        
        DefaultTableModel mod = (DefaultTableModel) miTabla.getModel();
        boolean existe = false;

        for (int i = 0; i < mod.getRowCount(); i++) {
            if (mod.getValueAt(i, 5).equals(idProducto)) {
                int cant = (int) mod.getValueAt(i, 2);
                mod.setValueAt(cant + 1, i, 2);
               
                try {
                    PreparedStatement ps = conn.prepareStatement("UPDATE detallepedido SET cantidad = ? WHERE idpedido = ? AND idproducto = ?");
                    ps.setInt(1, cant + 1);
                    ps.setInt(2, idPedido);
                    ps.setInt(3, idProducto);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    System.out.println("Error en el update del producto. Linea 369");
                    e.printStackTrace();
                }
                existe = true;
                break;
            }
        }

        if (!existe) {
            mod.addRow(new Object[]{nombreproducto, precioProducto, 1, "Modificar", "Eliminar", idProducto});
            try {
                PreparedStatement ps = conn.prepareStatement("INSERT INTO detallepedido (idpedido, idproducto, precio, cantidad) VALUES (?, ?, ?, ?)");
                ps.setInt(1, idPedido);
                ps.setInt(2, idProducto);
                ps.setDouble(3, precioProducto);
                ps.setInt(4, 1);
                ps.executeUpdate();
            } catch (SQLException e) {
                System.out.println("Error en el insert del producto. Linea 386");
                e.printStackTrace();
            }
        }
        actualizarTotal();
    }

    private void actualizarTotal() {
        double total = 0.0;
        DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            double precio = (double) modelo.getValueAt(i, 1);
            int cantidad = (int) modelo.getValueAt(i, 2);
            total += precio * cantidad;
        }
        miTotal.setText(String.format("Total: %.2f €", total));
    }

    private void cargarDatosIniciales() {
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT idproducto, precio, cantidad, nombreproducto FROM vdetalles WHERE idpedido = ?");
            ps.setInt(1, idPedido);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
            while (rs.next()) {
                modelo.addRow(new Object[]{rs.getString(4), rs.getDouble(2), rs.getInt(3), "Modificar", "Eliminar", rs.getInt(1)});
                
                PreparedStatement psMesa = conn.prepareStatement("SELECT idpedido, idmesa FROM pedidos WHERE idpedido = ?");
                psMesa.setInt(1, idPedido);
                ResultSet rsMesa = psMesa.executeQuery();
                
                if (rsMesa.next()) {
                    int idMiMesa = rsMesa.getInt("idmesa");
                    nombreMesaActual = obtenerNombreMesa(idMiMesa);
                    lblMesaSeleccionada.setText(nombreMesaActual);
                }
            }
            actualizarTotal();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Cargando grupos y productos...");
    }
    
    // Proceso de cobro
    private void mostrarVentanaCobro() {
        JDialog dialogoCobro = new JDialog(this, "Seleccionar Método de Pago", true);
        dialogoCobro.setSize(380, 400);
        dialogoCobro.setLocationRelativeTo(this);
        dialogoCobro.setLayout(new BorderLayout());

        // Panel con botones de método de pago
        JPanel panelPagos = new JPanel(new GridLayout(0, 1));
        ButtonGroup grupoPago = new ButtonGroup();

        JRadioButton rbEfectivo = new JRadioButton("Efectivo", true);
        rbEfectivo.setFont(new Font("Dialog", Font.PLAIN, 20));
        JRadioButton rbTarjeta = new JRadioButton("Tarjeta");
        rbTarjeta.setFont(new Font("Dialog", Font.PLAIN, 20));
        JRadioButton rbBizum = new JRadioButton("Bizum");
        rbBizum.setFont(new Font("Dialog", Font.PLAIN, 20));

        grupoPago.add(rbEfectivo);
        grupoPago.add(rbTarjeta);
        grupoPago.add(rbBizum);

        panelPagos.add(rbEfectivo);
        panelPagos.add(rbTarjeta);
        panelPagos.add(rbBizum);

        // Checkbox para imprimir ticket
        JCheckBox checkImprimir = new JCheckBox("Imprimir ticket", false); // Marcado por defecto
        checkImprimir.setFont(new Font("Dialog", Font.PLAIN, 18));
        panelPagos.add(Box.createVerticalStrut(10)); // Separación visual
        panelPagos.add(checkImprimir);

        dialogoCobro.add(panelPagos, BorderLayout.CENTER);

        // Botón de cobrar
        JButton btnConfirmar = new JButton("Cobrar");
        btnConfirmar.setFont(new Font("Segoe UI", Font.BOLD, 28));
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setBackground(new Color(46, 139, 87));
        btnConfirmar.setOpaque(true);
        btnConfirmar.setFocusPainted(false);
        btnConfirmar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConfirmar.setPreferredSize(new Dimension(0, 90));
        btnConfirmar.setBorder(BorderFactory.createLineBorder(new Color(30, 105, 64), 2));
        btnConfirmar.addActionListener(e -> {
            String metodo = "";
            if (rbEfectivo.isSelected()) metodo = "Efectivo";
            else if (rbTarjeta.isSelected()) metodo = "Tarjeta";
            else if (rbBizum.isSelected()) metodo = "Bizum";

            if (!metodo.isEmpty()) {
                List<String> lineas = obtenerLineasDesdeTabla(miTabla);  // tu JTable
                double total = calcularTotalDesdeTabla(miTabla);
                double totalBase = total / 1.10;
                double totalCuota = total - totalBase;

                // Solo imprimir si está seleccionado
                if (checkImprimir.isSelected()) {
                    imprimirTicketSwing(lineas, total, totalBase, totalCuota);
                }

                cerrarPedidoEnBD(idPedido, total, metodo);
                DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
                miTotal.setText("Total: 0,00 €");
                modelo.setRowCount(0);
                refrescarDatos();
                actualizarTotal();
                dialogoCobro.dispose();
            } else {
                JOptionPane.showMessageDialog(dialogoCobro, "Selecciona un método de pago.");
            }
        });

        JPanel panelConfirmar = new JPanel(new BorderLayout());
        panelConfirmar.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        panelConfirmar.add(btnConfirmar, BorderLayout.CENTER);
        dialogoCobro.add(panelConfirmar, BorderLayout.SOUTH);
        dialogoCobro.setVisible(true);
    }

    
    private void cerrarPedidoEnBD(int idPedido, double totalPedido, String metodoPago) {
        try {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO tickets (idpedido, fecha, importe, metodopago) VALUES (?, NOW(), ?, ?)");
            ps.setInt(1, idPedido);
            ps.setDouble(2, totalPedido);
            ps.setString(3, metodoPago);
            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE pedidos SET estado = 1 WHERE idpedido = ?");
            ps.setInt(1, idPedido);
            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        
    }



    private void configurarListenersTabla() {
        miTabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = miTabla.rowAtPoint(e.getPoint());
                if (fila >= 0) {
                    miTabla.setRowSelectionInterval(fila, fila);
                    mostrarPanelLinea(miTabla.convertRowIndexToModel(fila));
                    miTabla.clearSelection();
                }
            }
        });
    }

    // Estilo de la tabla del pedido: Cant. | Producto | Precio | Importe (Modificar, Eliminar e ID quedan ocultas)
    private void configurarTablaPedido() {
        javax.swing.table.TableColumnModel columnas = miTabla.getColumnModel();
        for (int i = columnas.getColumnCount() - 1; i >= 0; i--) {
            int indiceModelo = columnas.getColumn(i).getModelIndex();
            if (indiceModelo >= 3) {
                columnas.removeColumn(columnas.getColumn(i));
            }
        }
        javax.swing.table.TableColumn colImporte = new javax.swing.table.TableColumn(1);
        columnas.addColumn(colImporte);
        // Orden actual: Producto, Precio, Cantidad, Importe -> Cant., Producto, Precio, Importe
        columnas.moveColumn(2, 0);

        String[] cabeceras = {"Cant.", "Producto", "Precio", "Importe"};
        int[] anchos = {64, 220, 90, 100};
        for (int i = 0; i < 4; i++) {
            javax.swing.table.TableColumn columna = columnas.getColumn(i);
            columna.setHeaderValue(cabeceras[i]);
            columna.setPreferredWidth(anchos[i]);
            columna.setCellRenderer(new LineaPedidoRenderer(i));
        }
        columnas.getColumn(0).setMinWidth(56);
        columnas.getColumn(0).setMaxWidth(72);
        columnas.getColumn(2).setMinWidth(80);
        columnas.getColumn(3).setMinWidth(90);

        miTabla.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        miTabla.setRowHeight(48);
        miTabla.setShowVerticalLines(false);
        miTabla.setShowHorizontalLines(true);
        miTabla.setGridColor(new Color(232, 236, 239));
        miTabla.setIntercellSpacing(new Dimension(0, 1));
        miTabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        miTabla.setSelectionBackground(new Color(255, 233, 204));
        miTabla.setSelectionForeground(new Color(35, 45, 52));
        miTabla.setFillsViewportHeight(true);
        miTabla.setBackground(Color.WHITE);
        miTabla.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        miTabla.getTableHeader().setReorderingAllowed(false);
        miTabla.getTableHeader().setResizingAllowed(false);
        miTabla.getTableHeader().setPreferredSize(new Dimension(0, 40));
        miTabla.getTableHeader().setDefaultRenderer(new CabeceraPedidoRenderer());
        jScrollPane1.getViewport().setBackground(Color.WHITE);
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(24);
    }

    private static String euros(double importe) {
        return String.format(java.util.Locale.forLanguageTag("es-ES"), "%.2f €", importe);
    }

    private static final class LineaPedidoRenderer extends javax.swing.table.DefaultTableCellRenderer {
        private static final Color TEXTO = new Color(35, 45, 52);
        private static final Color TEXTO_SUAVE = new Color(110, 120, 128);
        private final int columnaVista;

        LineaPedidoRenderer(int columnaVista) {
            this.columnaVista = columnaVista;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            javax.swing.table.TableModel modelo = table.getModel();
            int filaModelo = table.convertRowIndexToModel(row);
            double precio = ((Number) modelo.getValueAt(filaModelo, 1)).doubleValue();
            int cantidad = ((Number) modelo.getValueAt(filaModelo, 2)).intValue();

            String texto;
            switch (columnaVista) {
                case 0: texto = cantidad + "×"; break;
                case 1: texto = String.valueOf(modelo.getValueAt(filaModelo, 0)); break;
                case 2: texto = euros(precio); break;
                default: texto = euros(precio * cantidad); break;
            }
            super.getTableCellRendererComponent(table, texto, isSelected, false, row, column);

            setToolTipText(columnaVista == 1 ? texto : null);
            setBorder(BorderFactory.createEmptyBorder(0, columnaVista == 0 ? 6 : 10, 0, 12));
            setHorizontalAlignment(columnaVista == 0 ? CENTER : (columnaVista == 1 ? LEFT : RIGHT));
            setFont(new Font("Segoe UI", columnaVista == 2 ? Font.PLAIN : Font.BOLD, columnaVista == 2 ? 15 : 16));
            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 251));
                setForeground(columnaVista == 0 ? new Color(190, 91, 25) : (columnaVista == 2 ? TEXTO_SUAVE : TEXTO));
            }
            return this;
        }
    }

    private static final class CabeceraPedidoRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(new Color(110, 120, 128));
            setBackground(new Color(236, 240, 243));
            setHorizontalAlignment(column == 0 ? CENTER : (column == 1 ? LEFT : RIGHT));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(211, 219, 224)),
                    BorderFactory.createEmptyBorder(0, column == 0 ? 6 : 10, 0, 12)));
            return this;
        }
    }

    // Panel táctil con las acciones sobre una línea del pedido
    private void mostrarPanelLinea(int filaModelo) {
        DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
        String nombre = String.valueOf(modelo.getValueAt(filaModelo, 0));
        int idProducto = (int) modelo.getValueAt(filaModelo, 5);

        Color texto = new Color(35, 45, 52);
        Color suave = new Color(110, 120, 128);
        JDialog dialogo = new JDialog(this, nombre, true);

        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblNombre.setForeground(Color.WHITE);
        JLabel lblDetalle = new JLabel();
        lblDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblDetalle.setForeground(new Color(190, 200, 207));
        JPanel cabecera = new JPanel(new GridLayout(0, 1, 0, 2));
        cabecera.setBackground(texto);
        cabecera.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        cabecera.add(lblNombre);
        cabecera.add(lblDetalle);

        JLabel lblCantidad = new JLabel("", SwingConstants.CENTER);
        lblCantidad.setFont(new Font("Segoe UI", Font.BOLD, 40));
        lblCantidad.setForeground(texto);
        JButton btnMenos = crearBotonLinea("−1", Color.WHITE, texto, 32);
        JButton btnMas = crearBotonLinea("+1", Color.WHITE, texto, 32);
        JPanel panelCantidad = new JPanel(new GridLayout(1, 3, 12, 0));
        panelCantidad.setOpaque(false);
        panelCantidad.add(btnMenos);
        panelCantidad.add(lblCantidad);
        panelCantidad.add(btnMas);

        JButton btnPrecio = crearBotonLinea("Cambiar precio", new Color(0, 73, 172), Color.WHITE, 18);
        JButton btnEliminar = crearBotonLinea("Eliminar línea", new Color(174, 55, 48), Color.WHITE, 18);
        JPanel panelAcciones = new JPanel(new GridLayout(1, 2, 12, 0));
        panelAcciones.setOpaque(false);
        panelAcciones.add(btnPrecio);
        panelAcciones.add(btnEliminar);

        JLabel lblCant = new JLabel("Cantidad", SwingConstants.CENTER);
        lblCant.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCant.setForeground(suave);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(Color.WHITE);
        centro.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 6, 0);
        centro.add(lblCant, c);
        c.ipady = 50;
        c.insets = new Insets(0, 0, 18, 0);
        centro.add(panelCantidad, c);
        c.ipady = 40;
        c.insets = new Insets(0, 0, 0, 0);
        centro.add(panelAcciones, c);

        JButton btnCerrar = crearBotonLinea("Cerrar", new Color(236, 240, 243), texto, 18);
        btnCerrar.addActionListener(e -> dialogo.dispose());
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(Color.WHITE);
        pie.setBorder(BorderFactory.createEmptyBorder(10, 20, 18, 20));
        btnCerrar.setPreferredSize(new Dimension(0, 64));
        pie.add(btnCerrar, BorderLayout.CENTER);

        Runnable refrescar = () -> {
            double precio = ((Number) modelo.getValueAt(filaModelo, 1)).doubleValue();
            int cantidad = ((Number) modelo.getValueAt(filaModelo, 2)).intValue();
            lblCantidad.setText(String.valueOf(cantidad));
            lblDetalle.setText("Precio " + euros(precio) + "  ·  Importe " + euros(precio * cantidad));
            btnMenos.setEnabled(cantidad > 1);
        };

        btnMas.addActionListener(e -> {
            cambiarCantidadLinea(filaModelo, idProducto, 1);
            refrescar.run();
        });
        btnMenos.addActionListener(e -> {
            cambiarCantidadLinea(filaModelo, idProducto, -1);
            refrescar.run();
        });
        btnPrecio.addActionListener(e -> {
            cambiarPrecioLinea(dialogo, filaModelo, idProducto, nombre);
            refrescar.run();
        });
        btnEliminar.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(dialogo, "¿Eliminar " + nombre + " del pedido?",
                    "Eliminar línea", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION && eliminarLineaPedido(filaModelo, idProducto)) {
                dialogo.dispose();
            }
        });

        refrescar.run();
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Color.WHITE);
        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);
        dialogo.setContentPane(raiz);
        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.pack();
        dialogo.setSize(Math.max(440, dialogo.getWidth()), dialogo.getHeight());
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private JButton crearBotonLinea(String texto, Color fondo, Color frente, int tamanoFuente) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, tamanoFuente));
        boton.setBackground(fondo);
        boton.setForeground(frente);
        boton.setOpaque(true);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createLineBorder(
                Color.WHITE.equals(fondo) ? new Color(211, 219, 224) : fondo.darker(), 2));
        return boton;
    }

    private void cambiarCantidadLinea(int filaModelo, int idProducto, int delta) {
        DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
        int nuevaCantidad = ((Number) modelo.getValueAt(filaModelo, 2)).intValue() + delta;
        if (nuevaCantidad < 1) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE detallepedido SET cantidad = ? WHERE idpedido = ? AND idproducto = ?")) {
            ps.setInt(1, nuevaCantidad);
            ps.setInt(2, idPedido);
            ps.setInt(3, idProducto);
            ps.executeUpdate();
            modelo.setValueAt(nuevaCantidad, filaModelo, 2);
            actualizarTotal();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error actualizando la cantidad: " + ex.getMessage());
        }
    }

    private void cambiarPrecioLinea(Component padre, int filaModelo, int idProducto, String nombre) {
        DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
        double precioActual = ((Number) modelo.getValueAt(filaModelo, 1)).doubleValue();
        String input = JOptionPane.showInputDialog(padre, "Nuevo precio para " + nombre + " (€):",
                String.format(java.util.Locale.forLanguageTag("es-ES"), "%.2f", precioActual));
        if (input == null) {
            return;
        }
        double nuevoPrecio;
        try {
            nuevoPrecio = Double.parseDouble(input.trim().replace("€", "").trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(padre, "Precio no válido.");
            return;
        }
        if (nuevoPrecio < 0) {
            JOptionPane.showMessageDialog(padre, "El precio no puede ser negativo.");
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE detallepedido SET precio = ? WHERE idpedido = ? AND idproducto = ?")) {
            ps.setDouble(1, nuevoPrecio);
            ps.setInt(2, idPedido);
            ps.setInt(3, idProducto);
            ps.executeUpdate();
            modelo.setValueAt(nuevoPrecio, filaModelo, 1);
            actualizarTotal();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(padre, "Error actualizando el precio: " + ex.getMessage());
        }
    }

    private boolean eliminarLineaPedido(int filaModelo, int idProducto) {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM detallepedido WHERE idpedido = ? AND idproducto = ?")) {
            ps.setInt(1, idPedido);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
            ((DefaultTableModel) miTabla.getModel()).removeRow(filaModelo);
            actualizarTotal();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error eliminando la línea: " + ex.getMessage());
            return false;
        }
    }
    /**
     * Inicializacion de componentes
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        miTabla = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        panelBotones = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        panelPrincipal = new javax.swing.JPanel();
        tecladoPantalla = new javax.swing.JPanel();
        botonGrupos = new javax.swing.JButton();
        btnEditProducts = new javax.swing.JButton();
        btnOpciones = new javax.swing.JButton();
        miTotal = new javax.swing.JLabel();
        botonBorrar = new javax.swing.JButton();
        btnSelMesas = new javax.swing.JButton();
        lblMesaSeleccionada = new javax.swing.JLabel();
        botonImprimir = new javax.swing.JButton();
        cerrarMesa = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(204, 204, 204));

        jPanel1.setBackground(new java.awt.Color(51, 51, 51));

        miTabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(miTabla);

        jScrollPane2.setMaximumSize(new java.awt.Dimension(600, 32767));

        panelBotones.setBackground(new java.awt.Color(255, 255, 255));
        panelBotones.setLayout(new java.awt.GridLayout(3, 5));
        jScrollPane2.setViewportView(panelBotones);

        jScrollPane3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane3.setMaximumSize(new java.awt.Dimension(600, 32767));

        panelPrincipal.setMaximumSize(new java.awt.Dimension(400, 2147483647));
        panelPrincipal.setLayout(new java.awt.GridLayout(3, 5));
        jScrollPane3.setViewportView(panelPrincipal);

        botonGrupos.setText("Grupos");
        botonGrupos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonGruposActionPerformed(evt);
            }
        });

        btnEditProducts.setText("Productos");
        btnEditProducts.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditProductsActionPerformed(evt);
            }
        });

        btnOpciones.setText("Otras Opciones");
        btnOpciones.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpcionesActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout tecladoPantallaLayout = new javax.swing.GroupLayout(tecladoPantalla);
        tecladoPantalla.setLayout(tecladoPantallaLayout);
        tecladoPantallaLayout.setHorizontalGroup(
            tecladoPantallaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tecladoPantallaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(tecladoPantallaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(btnOpciones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(botonGrupos, javax.swing.GroupLayout.DEFAULT_SIZE, 124, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(btnEditProducts, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(252, Short.MAX_VALUE))
        );
        tecladoPantallaLayout.setVerticalGroup(
            tecladoPantallaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tecladoPantallaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(tecladoPantallaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnEditProducts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(botonGrupos, javax.swing.GroupLayout.DEFAULT_SIZE, 55, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnOpciones, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(34, Short.MAX_VALUE))
        );

        miTotal.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        miTotal.setForeground(new java.awt.Color(255, 153, 51));
        miTotal.setText("Total: ");

        botonBorrar.setBackground(new java.awt.Color(204, 0, 0));
        botonBorrar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        botonBorrar.setForeground(new java.awt.Color(255, 255, 255));
        botonBorrar.setText("Borrar Mesa");
        botonBorrar.setToolTipText("");
        botonBorrar.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        botonBorrar.setName("botonBorrar"); // NOI18N
        botonBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonBorrarActionPerformed(evt);
            }
        });

        btnSelMesas.setText("Mesas");
        btnSelMesas.setToolTipText("");
        btnSelMesas.setBorder(null);
        btnSelMesas.setBorderPainted(false);
        btnSelMesas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelMesasActionPerformed(evt);
            }
        });

        lblMesaSeleccionada.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblMesaSeleccionada.setForeground(new java.awt.Color(255, 102, 0));
        lblMesaSeleccionada.setText("Mesa");

        botonImprimir.setText("Imprimir");
        botonImprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonImprimirActionPerformed(evt);
            }
        });

        cerrarMesa.setText("Cobrar");
        cerrarMesa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cerrarMesaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tecladoPantalla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMesaSeleccionada, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(miTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 633, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(botonBorrar, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(26, 26, 26)
                        .addComponent(cerrarMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(botonImprimir, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 170, Short.MAX_VALUE)
                        .addComponent(btnSelMesas, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblMesaSeleccionada, javax.swing.GroupLayout.DEFAULT_SIZE, 31, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 532, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(miTotal)
                        .addGap(18, 18, 18)
                        .addComponent(tecladoPantalla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 83, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnSelMesas, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(botonBorrar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cerrarMesa, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 64, Short.MAX_VALUE)
                                .addComponent(botonImprimir, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 311, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(126, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void botonBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonBorrarActionPerformed
         // Nueva eliminacion de datos de la mesa
        int confirm = JOptionPane.showConfirmDialog(TPVBar2.this, "¿Eliminar mesa " + nombreMesaActual + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM detallepedido WHERE idpedido = ?");
                ps.setInt(1, idPedido);
                ps.executeUpdate();
                
                DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
                miTotal.setText("Total: 0,00 €");
                modelo.setRowCount(0);
            } catch (SQLException ex) {
                System.out.println("Error en linea 663. Eliminar mesa");
                ex.printStackTrace();
            }
            
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM pedidos WHERE idpedido = ?");
                ps.setInt(1, idPedido);
                ps.executeUpdate();
                
                DefaultTableModel modelo = (DefaultTableModel) miTabla.getModel();
                miTotal.setText("Total: 0,00 €");
                modelo.setRowCount(0);
                refrescarDatos();
                actualizarTotal();
            } catch (SQLException ex) {
                System.out.println("Error en linea 663. Eliminar mesa");
                ex.printStackTrace();
            }
        }
    }//GEN-LAST:event_botonBorrarActionPerformed

    private void btnSelMesasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelMesasActionPerformed
        abrirSeleccionMesa();
    }//GEN-LAST:event_btnSelMesasActionPerformed

    private void botonImprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonImprimirActionPerformed
             
        String nombreMesa = nombreMesaActual; // o recuperado dinámicamente
        List<String> lineas = obtenerLineasDesdeTabla(miTabla);  // tu JTable
        double total = calcularTotalDesdeTabla(miTabla);
        double totalBase = total / 1.10;
        double totalCuota = total - totalBase;

        imprimirTicketSwing(lineas, total, totalBase, totalCuota);
    }//GEN-LAST:event_botonImprimirActionPerformed

    private void botonGruposActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonGruposActionPerformed
        new VentanaGrupos(conn).setVisible(true);
    }//GEN-LAST:event_botonGruposActionPerformed

    private void cerrarMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cerrarMesaActionPerformed
        mostrarVentanaCobro();
    }//GEN-LAST:event_cerrarMesaActionPerformed

    private void btnEditProductsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditProductsActionPerformed
        GestionProductosFrame gestion = new GestionProductosFrame(conn);
        gestion.setAlCambiarProductos(() -> {
            int grupoActual = obtenerGrupoActual();
            if (grupoActual > 0) {
                cargarProductosDelGrupo(grupoActual);
            }
        });
        gestion.setVisible(true);
    }//GEN-LAST:event_btnEditProductsActionPerformed

    private void btnOpcionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpcionesActionPerformed
        new VentanaAcciones(conn).setVisible(true);
    }//GEN-LAST:event_btnOpcionesActionPerformed
    
    private void abrirSeleccionMesa(){
        SeleccionMesa selMesa = new SeleccionMesa(this);
        selMesa.setVisible(true);
        // this.setVisible(false);
    }
    /**
     * Metodo principal
     * @param args
     */
    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DatabaseConfig.connect();
                int idPedido = obtenerOPrepararPedidoActivo(conn);
                new TPVBar2(conn, idPedido).setVisible(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton botonBorrar;
    private javax.swing.JButton botonGrupos;
    private javax.swing.JButton botonImprimir;
    private javax.swing.JButton btnEditProducts;
    private javax.swing.JButton btnOpciones;
    private javax.swing.JButton btnSelMesas;
    private javax.swing.JButton cerrarMesa;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblMesaSeleccionada;
    private static javax.swing.JTable miTabla;
    private javax.swing.JLabel miTotal;
    private javax.swing.JPanel panelBotones;
    private static javax.swing.JPanel panelPrincipal;
    private javax.swing.JPanel tecladoPantalla;
    // End of variables declaration//GEN-END:variables

    

    public void imprimirTicketSwing(List<String> lineas, double total, double totalBase, double totalCuota) {
        PrinterJob job = PrinterJob.getPrinterJob();
        
        PageFormat pf = job.defaultPage();
        Paper paper = new Paper();
        
        double width = 80 * 2.83465;
        double alturaLinea = 15;
        int lineasCabeceraYPie = 20;
        double height = Math.max(200 * 2.83465,
            (lineas.size() + lineasCabeceraYPie) * alturaLinea + 40);
        
        paper.setSize(width, height);
        paper.setImageableArea(0, 0, width, height);
        pf.setPaper(paper);
        
        job.setPrintable(new Printable() {
            public int print(Graphics g, PageFormat pf, int pageIndex) {
                if (pageIndex > 0) {
                    return NO_SUCH_PAGE;
                }

                Graphics2D g2d = (Graphics2D) g;
                // g2d.translate(pf.getImageableX(), pf.getImageableY());
                g2d.translate(0, 0);

                Font font1 = new Font("Consolas", Font.BOLD, 14);
                Font font2 = new Font("Consolas", Font.BOLD, 10);
                g.setFont(font1);
    
                int y = 10;
                g.drawString(" BAR CAFETERIA SIBELIUS        ", 10, y); y += 15;
                
                Font font = new Font("Consolas", Font.PLAIN, 8);
                g.setFont(font);

                g.drawString("         Plza. de la Libertad, 1               ", 10, y); y += 15;
                g.drawString("        03160 Almoradí (Alicante)              ", 10, y); y += 15;
                g.drawString("              CIF: E22439384                    ", 10, y); y += 15;
                
                g.drawString("================================================", 10, y); y += 15;
                g.drawString("FACTURA PROFORMA - " + nombreMesaActual.toUpperCase(), 10, y); y += 15;
                g.drawString("------------------------------------------------", 10, y); y += 15;
                g.setFont(font2);
                g.drawString("  Nº OF - " + idPedido, 10, y); y += 15;
                g.setFont(font);
                g.drawString("--------------------------------------------", 10, y); y += 15;

                // Fecha y hora
                LocalDateTime ahora = LocalDateTime.now();
                String fechaHora = String.format("%02d/%02d/%d %02d:%02d",
                        ahora.getDayOfMonth(), ahora.getMonthValue(), ahora.getYear(),
                        ahora.getHour(), ahora.getMinute());
                g.drawString("Fecha: " + fechaHora, 10, y); y += 15;
                g.drawString("--------------------------------------------", 10, y); y += 15;
                g.drawString("Uds. Producto           Importe     Total ", 10, y); y += 15;

                for (String linea : lineas) {
                    g.drawString(linea, 10, y);
                    y += 15;
                }

                g.drawString("--------------------------------------------", 10, y); y += 15;
                g.drawString("   IVA 10% Base: " + String.format("%.2f €", totalBase) + "  Cuota: " + String.format("%.2f €", totalCuota), 10, y); y += 15;
                g.drawString("--------------------------------------------", 10, y); y += 15;
                g.setFont(font2);
                g.drawString("TOTAL (Imp. Incl.):       " + String.format("%.2f €", total), 10, y); y += 15;
                g.drawString("============================================", 10, y); y += 15;
                g.drawString("       Gracias por su visita          ", 10, y); y += 15;
                g.drawString("    IVA INCLUIDO / VAT INCLUDED       ", 10, y);

                return PAGE_EXISTS;
            }
        }, pf);

        try {
            job.print();  // Imprime directamente
        } catch (PrinterException e) {
            e.printStackTrace();
        }
    }
    
    public List<String> obtenerLineasDesdeTabla(JTable tabla) {
        List<String> lineas = new java.util.ArrayList<>();

        javax.swing.table.TableModel modelo = tabla.getModel();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            String nombre = modelo.getValueAt(i, 0).toString(); // nombre producto
            int cantidad = Integer.parseInt(modelo.getValueAt(i, 2).toString());
            double precio = Double.parseDouble(modelo.getValueAt(i, 1).toString());
            double total = cantidad * precio;

            String linea = String.format("%2dx %-20.20s %8.2f %8.2f", cantidad, nombre, precio, total);
            lineas.add(linea);
        }

        return lineas;
    }
    
    public double calcularTotalDesdeTabla(JTable tabla) {
        double total = 0.0;

        javax.swing.table.TableModel modelo = tabla.getModel();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            int cantidad = Integer.parseInt(modelo.getValueAt(i, 2).toString());
            double precio = Double.parseDouble(modelo.getValueAt(i, 1).toString());
            total += cantidad * precio;
        }

        return total;
    }
}