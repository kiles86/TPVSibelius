/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.mycompany.tpvbar;

import java.awt.GridLayout;
import java.awt.Dimension;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

/**
 *
 * @author Andres
 */
public class VentanaAcciones extends javax.swing.JDialog {
    
    private final Connection conn;

    /**
     * Creates new form VentanaAcciones
     */
    public VentanaAcciones(Connection conn) {
        initComponents();
        
        this.conn = conn;
        setTitle("Otras opciones");
        configurarBotonesOpciones();
    }

    private void configurarBotonesOpciones() {
        JButton ajustesEmpresa = new JButton("Ajustes de empresa");
        ajustesEmpresa.addActionListener(event -> new AjustesEmpresaDialog(this, conn).setVisible(true));
        JButton importesDiarios = new JButton("Importes diarios");
        importesDiarios.addActionListener(event -> new ImportesDiariosDialog(this, conn).setVisible(true));

        jPanel1.removeAll();
        jPanel1.setLayout(new GridLayout(0, 3, 10, 10));
        for (JButton boton : new JButton[]{cierraCaja, btnPagoCaja, jButton5, totalHoy, ajustesEmpresa, importesDiarios}) {
            boton.setPreferredSize(new Dimension(160, 72));
            boton.setFocusPainted(false);
            jPanel1.add(boton);
        }
        setSize(540, 210);
        setLocationRelativeTo(getOwner());
    }
    
    public void mostrarDialogoPago(){
        JDialog dialogo = new JDialog(this, "Pago en Caja", true);
        dialogo.setLayout(new GridLayout(5, 2, 5, 5));
        
        JLabel lblTipo = new JLabel("Tipo de pago: ");
        JComboBox<String> comboTipo = new JComboBox<>(new String[]{"Efectivo", "Tarjeta"});
        
        JLabel lblImporte = new JLabel("Importe: ");
        JTextField txtImporte = new JTextField();
        
        JLabel lblComentario = new JLabel("Comentario: ");
        JTextField txtComentario = new JTextField();
        
        JButton btnAceptar = new JButton("Aceptar");
        JButton btnCancelar = new JButton("Cancelar");
        
        btnAceptar.addActionListener(e -> {
            try{
                String tipoMovimiento = comboTipo.getSelectedItem().toString();
                double importe = Double.parseDouble(txtImporte.getText());
                String comentario = txtComentario.getText();
                
                insertarMovimiento(tipoMovimiento, importe, comentario);
                dialogo.dispose();
            } catch (NumberFormatException ex){
                JOptionPane.showMessageDialog(dialogo, "Importe inválido.");
            } catch (SQLException ex) {
                Logger.getLogger(VentanaAcciones.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
        btnCancelar.addActionListener(e -> dialogo.dispose());
        
        dialogo.add(lblTipo); dialogo.add(comboTipo);
        dialogo.add(lblImporte); dialogo.add(txtImporte);
        dialogo.add(lblComentario); dialogo.add(txtComentario);
        dialogo.add(btnAceptar); dialogo.add(btnCancelar);
        
        dialogo.setSize(300, 200);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }
    
    private void insertarMovimiento(String tipoMovimiento, double importe, String comentario) throws SQLException{
        String sql = "INSERT INTO movimientos (tipomovimiento, importe, comentario) VALUES (?, ?, ?)";
        
        try (PreparedStatement pst = conn.prepareStatement(sql)){
            pst.setString(1, tipoMovimiento);
            pst.setDouble(2, importe);
            pst.setString(3, comentario);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Movimiento registrado correctamente.");
        } catch (SQLException e){
            JOptionPane.showMessageDialog(this, "Error insertando movimiento " + e.getMessage());
        }
    }
    
    // Ver total hoy
    private void verTotalHoy(){
               
        try(Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT SUM(IMPORTE) AS IMPORTE FROM tickets WHERE FECHA >= CURRENT_DATE();")){
            
            while (rs.next()){
                double total = rs.getDouble("IMPORTE");
                String txtTotal = String.valueOf(total);
                
                JDialog dialogo = new JDialog(this, "Totales", true);
                dialogo.setLayout(new GridLayout(5, 2, 5, 5));

                JLabel lblTotal = new JLabel("Importe total hoy: " + txtTotal);
                     
                dialogo.add(lblTotal);
                dialogo.setSize(300, 200);
                dialogo.setLocationRelativeTo(this);
                dialogo.setVisible(true);
            }
        } catch (SQLException e){
            JOptionPane.showMessageDialog(this, "Error total " + e.getMessage());
        }
    }
    
    // Cierre de caja
    private void generarInformeCierreCaja() {
        String directorio = "C:\\Informes\\";
        String fileName = directorio + "informe_" + java.time.LocalDate.now() + ".pdf";

        try {
            // Crear directorio si no existe
            new File(directorio).mkdirs();

            String query = "SELECT " +
                           "CAST(fecha AS DATE) AS dia, " +
                           "SUM(CASE WHEN metodopago = 'Efectivo' THEN importe ELSE 0 END) AS total_efectivo, " +
                           "SUM(CASE WHEN metodopago = 'Tarjeta' THEN importe ELSE 0 END) AS total_tarjeta, " +
                           "SUM(importe) AS total " +
                           "FROM tickets " +
                           "WHERE CAST(fecha AS DATE) = CAST(CURDATE() AS DATE) " +
                           "GROUP BY CAST(fecha AS DATE)";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            document.add(new Paragraph("Cierre de Caja"));
            document.add(new Paragraph("Fecha: " + java.time.LocalDate.now()));
            document.add(new Paragraph(" ")); // espacio

            PdfPTable table = new PdfPTable(4);
            table.addCell("Día");
            table.addCell("Efectivo");
            table.addCell("Tarjeta");
            table.addCell("Total");

            while (rs.next()) {
                table.addCell(rs.getDate("dia").toString());
                table.addCell(String.format("%.2f", rs.getDouble("total_efectivo")));
                table.addCell(String.format("%.2f", rs.getDouble("total_tarjeta")));
                table.addCell(String.format("%.2f", rs.getDouble("total")));
            }

            document.add(table);
            document.close();
            rs.close();
            stmt.close();

            JOptionPane.showMessageDialog(this, "PDF generado en:\n" + fileName);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar PDF:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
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

        jPanel1 = new javax.swing.JPanel();
        cierraCaja = new javax.swing.JButton();
        btnPagoCaja = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        totalHoy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        cierraCaja.setText("Apertura / Cierre");
        cierraCaja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cierraCajaActionPerformed(evt);
            }
        });

        btnPagoCaja.setText("Pago de Caja");
        btnPagoCaja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPagoCajaActionPerformed(evt);
            }
        });

        jButton5.setText("Facturación");
        jButton5.addActionListener(evt -> new FacturacionDialog(this, conn).setVisible(true));

        totalHoy.setText("Total Hoy");
        totalHoy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                totalHoyActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cierraCaja, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPagoCaja, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(totalHoy, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(112, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(totalHoy, javax.swing.GroupLayout.DEFAULT_SIZE, 75, Short.MAX_VALUE)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, 75, Short.MAX_VALUE)
                    .addComponent(btnPagoCaja, javax.swing.GroupLayout.DEFAULT_SIZE, 75, Short.MAX_VALUE)
                    .addComponent(cierraCaja, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(411, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnPagoCajaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPagoCajaActionPerformed
        mostrarDialogoPago();
    }//GEN-LAST:event_btnPagoCajaActionPerformed

    private void totalHoyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_totalHoyActionPerformed
        verTotalHoy();
    }//GEN-LAST:event_totalHoyActionPerformed

    private void cierraCajaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cierraCajaActionPerformed
        generarInformeCierreCaja();
    }//GEN-LAST:event_cierraCajaActionPerformed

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
            java.util.logging.Logger.getLogger(VentanaAcciones.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaAcciones.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaAcciones.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaAcciones.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                /*
                VentanaAcciones dialog = new VentanaAcciones(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
                */
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnPagoCaja;
    private javax.swing.JButton cierraCaja;
    private javax.swing.JButton jButton5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton totalHoy;
    // End of variables declaration//GEN-END:variables
}
