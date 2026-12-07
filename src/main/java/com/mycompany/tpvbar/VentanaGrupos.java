/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.tpvbar;

import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;



/**
 *
 * @author Andres
 */
public class VentanaGrupos extends javax.swing.JFrame {

    /**
     * Creates new form VentanaGrupos
     */
    public VentanaGrupos() {
        initComponents();
    }
    
    private JTable tablaGrupos;
    private DefaultTableModel modeloTabla;
    private Connection conn;

    public VentanaGrupos(Connection conn) {
        this.conn = conn;

        setTitle("Gestión de Grupos");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Orden"}, 0);
        tablaGrupos = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaGrupos);

        JPanel panelBotones = new JPanel();
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");

        panelBotones.add(btnAgregar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);

        add(scrollPane, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarGrupos();

        // Eventos
        btnAgregar.addActionListener(e -> agregarGrupo());
        btnEditar.addActionListener(e -> editarGrupo());
        btnEliminar.addActionListener(e -> eliminarGrupo());
    }

    private void cargarGrupos() {
        modeloTabla.setRowCount(0); // Limpiar tabla
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT idgrupo, nombreGrupo, orden FROM grupos ORDER BY orden")) {
            while (rs.next()) {
                modeloTabla.addRow(new Object[]{
                        rs.getInt("idgrupo"),
                        rs.getString("nombreGrupo"),
                        rs.getInt("orden")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando grupos: " + e.getMessage());
        }
    }

    private void agregarGrupo() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del grupo:");
        if (nombre != null && !nombre.trim().isEmpty()) {
            String ordenStr = JOptionPane.showInputDialog(this, "Orden:");
            try {
                int orden = Integer.parseInt(ordenStr);
                PreparedStatement ps = conn.prepareStatement("INSERT INTO grupos (nombreGrupo, orden) VALUES (?, ?)");
                ps.setString(1, nombre);
                ps.setInt(2, orden);
                ps.executeUpdate();
                cargarGrupos();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al agregar grupo: " + e.getMessage());
            }
        }
    }

    private void editarGrupo() {
        int fila = tablaGrupos.getSelectedRow();
        if (fila >= 0) {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            String nombreActual = (String) modeloTabla.getValueAt(fila, 1);
            int ordenActual = (int) modeloTabla.getValueAt(fila, 2);

            String nuevoNombre = JOptionPane.showInputDialog(this, "Nuevo nombre:", nombreActual);
            String nuevoOrdenStr = JOptionPane.showInputDialog(this, "Nuevo orden:", ordenActual);

            if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
                try {
                    int nuevoOrden = Integer.parseInt(nuevoOrdenStr);
                    PreparedStatement ps = conn.prepareStatement("UPDATE grupos SET nombreGrupo = ?, orden = ? WHERE idgrupo = ?");
                    ps.setString(1, nuevoNombre);
                    ps.setInt(2, nuevoOrden);
                    ps.setInt(3, id);
                    ps.executeUpdate();
                    cargarGrupos();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Error al editar grupo: " + e.getMessage());
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un grupo para editar.");
        }
    }

    private void eliminarGrupo() {
        int fila = tablaGrupos.getSelectedRow();
        if (fila >= 0) {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar este grupo?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    PreparedStatement ps = conn.prepareStatement("DELETE FROM grupos WHERE idgrupo = ?");
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    cargarGrupos();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Error al eliminar grupo: " + e.getMessage());
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un grupo para eliminar.");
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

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

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(VentanaGrupos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaGrupos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaGrupos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaGrupos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new VentanaGrupos().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
