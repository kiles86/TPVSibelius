/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.tpvbar;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;

/**
 *
 * @author Andres
 */
public class SeleccionMesa extends javax.swing.JFrame {
    
    // private final TPVBar2 tpv; // ANTERIOR
    private TPVBar2 ventanaPadre;
    private Map<String, JButton> mapaBotones;

    /**
     * Creates new form SeleccionMesa
     * @param padre
     */
    public SeleccionMesa(TPVBar2 padre) {
        // this.tpv = tpv; // ANTERIOR
        this.ventanaPadre = padre;
        initComponents();
        
        mapaBotones = new HashMap<>();
        // Botones barra
        mapaBotones.put("barra1", barra1);
        mapaBotones.put("barra2", barra2);
        mapaBotones.put("barra3", barra3);
        mapaBotones.put("barra4", barra4);
        mapaBotones.put("barra5", barra5);
        mapaBotones.put("barra6", barra6);
        mapaBotones.put("barra7", barra7);
        mapaBotones.put("barra8", barra8);
        mapaBotones.put("barra9", barra9);
        mapaBotones.put("barra10", barra10);
        mapaBotones.put("barra11", barra11);
        mapaBotones.put("barra12", barra12);
        mapaBotones.put("barra13", barra13);
        
        // botones mesas
        mapaBotones.put("mesa1", mesa1);
        mapaBotones.put("mesa2", mesa2);
        mapaBotones.put("mesa3", mesa3);
        mapaBotones.put("mesa4", mesa4);
        mapaBotones.put("mesa5", mesa5);
        mapaBotones.put("mesa6", mesa6);
        
        // botones mesas altas
        mapaBotones.put("alta1", alta1);
        mapaBotones.put("alta2", alta2);
        mapaBotones.put("alta3", alta3);
        
        // botones mesas terraza
        mapaBotones.put("terraza1", terraza1);
        mapaBotones.put("terraza2", terraza2);
        mapaBotones.put("terraza3", terraza3);
        mapaBotones.put("terraza4", terraza4);
        
        try (Connection conn = DatabaseConfig.connect()) {
            PreparedStatement ps = conn.prepareStatement("SELECT idpedido, idmesa FROM pedidos WHERE estado = 0");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) { // Recorremos los pedidos de todas las mesas abiertos
                PreparedStatement psDetalle = conn.prepareStatement("SELECT COUNT(*) as total FROM detallepedido WHERE idpedido = ?");
                psDetalle.setInt(1, rs.getInt("idpedido"));
                ResultSet rsDetalle = psDetalle.executeQuery();

                if (rsDetalle.next()) { // De cada pedido, contamos las lineas que hay en el detalle
                    int totalDetalle = rsDetalle.getInt("total");
                    if (totalDetalle > 0){ // Si hay lineas del pedido, la mesa está ocupada
                        PreparedStatement psMesa = conn.prepareStatement("SELECT nombre FROM mesas WHERE idmesa = ?");
                        psMesa.setInt(1, rs.getInt("idmesa"));
                        ResultSet rsMesa = psMesa.executeQuery();
                        
                        if (rsMesa.next()){
                            String nombreMesaEspacios = rsMesa.getString("nombre").toLowerCase();
                            String nombreMesaBoton = nombreMesaEspacios.replace(" ", "");

                            JButton boton = mapaBotones.get(nombreMesaBoton.toLowerCase().replace(" ", ""));
                            
                            if (boton != null){
                                boton.setBackground(new java.awt.Color(204, 0, 0));
                                boton.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
                                boton.setForeground(new java.awt.Color(255, 255, 255));
                            }
                        }
                    }
                    else{ // Si no hay lineas, la mesa esta libre
                        PreparedStatement psMesa = conn.prepareStatement("SELECT nombre FROM mesas WHERE idmesa = ?");
                        psMesa.setInt(1, rs.getInt("idmesa"));
                        ResultSet rsMesa = psMesa.executeQuery();

                        if (rsMesa.next()){
                            String nombreMesaEspacios = rsMesa.getString("nombre").toLowerCase();
                            String nombreMesaBoton = nombreMesaEspacios.replace(" ", "");

                            JButton boton = mapaBotones.get(nombreMesaBoton.toLowerCase().replace(" ", ""));

                            if (boton != null){
                                boton.setBackground(new java.awt.Color(2, 160, 4));
                                boton.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
                                boton.setForeground(new java.awt.Color(255, 255, 255));
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error aqui");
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

        mesa4 = new javax.swing.JButton();
        mesa2 = new javax.swing.JButton();
        mesa5 = new javax.swing.JButton();
        mesa3 = new javax.swing.JButton();
        mesa1 = new javax.swing.JButton();
        alta1 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        terraza1 = new javax.swing.JButton();
        terraza2 = new javax.swing.JButton();
        terraza3 = new javax.swing.JButton();
        terraza4 = new javax.swing.JButton();
        alta2 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        barra1 = new javax.swing.JButton();
        barra2 = new javax.swing.JButton();
        barra4 = new javax.swing.JButton();
        barra3 = new javax.swing.JButton();
        barra5 = new javax.swing.JButton();
        barra6 = new javax.swing.JButton();
        barra7 = new javax.swing.JButton();
        barra8 = new javax.swing.JButton();
        barra9 = new javax.swing.JButton();
        barra10 = new javax.swing.JButton();
        barra11 = new javax.swing.JButton();
        barra12 = new javax.swing.JButton();
        barra13 = new javax.swing.JButton();
        alta3 = new javax.swing.JButton();
        mesa6 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(102, 102, 102));

        mesa4.setText("Mesa 4");
        mesa4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mesa4ActionPerformed(evt);
            }
        });

        mesa2.setText("Mesa 2");
        mesa2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mesa2ActionPerformed(evt);
            }
        });

        mesa5.setText("Mesa 5");
        mesa5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mesa5ActionPerformed(evt);
            }
        });

        mesa3.setText("Mesa 3");
        mesa3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mesa3ActionPerformed(evt);
            }
        });

        mesa1.setText("Mesa 1");
        mesa1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mesa1ActionPerformed(evt);
            }
        });

        alta1.setText("Alta 1");
        alta1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                alta1ActionPerformed(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(204, 255, 204));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Terraza");

        terraza1.setText("Terraza 1");
        terraza1.setToolTipText("");
        terraza1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                terraza1ActionPerformed(evt);
            }
        });

        terraza2.setText("Terraza 2");
        terraza2.setToolTipText("");
        terraza2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                terraza2ActionPerformed(evt);
            }
        });

        terraza3.setText("Terraza 3");
        terraza3.setToolTipText("");
        terraza3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                terraza3ActionPerformed(evt);
            }
        });

        terraza4.setText("Terraza 4");
        terraza4.setToolTipText("");
        terraza4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                terraza4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(terraza4)
                    .addComponent(terraza2)
                    .addComponent(terraza1)
                    .addComponent(terraza3))
                .addGap(132, 132, 132))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(terraza1, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(terraza2, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(terraza3, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(terraza4, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(55, Short.MAX_VALUE))
        );

        alta2.setText("Alta 2");
        alta2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                alta2ActionPerformed(evt);
            }
        });

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setText("BARRA");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(566, 566, 566))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addContainerGap())
        );

        barra1.setText("Barra 1");
        barra1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra1ActionPerformed(evt);
            }
        });

        barra2.setText("Barra 2");
        barra2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra2ActionPerformed(evt);
            }
        });

        barra4.setText("Barra 4");
        barra4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra4ActionPerformed(evt);
            }
        });

        barra3.setText("Barra 3");
        barra3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra3ActionPerformed(evt);
            }
        });

        barra5.setText("Barra 5");
        barra5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra5ActionPerformed(evt);
            }
        });

        barra6.setText("Barra 6");
        barra6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra6ActionPerformed(evt);
            }
        });

        barra7.setText("Barra 7");
        barra7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra7ActionPerformed(evt);
            }
        });

        barra8.setText("Barra 8");
        barra8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra8ActionPerformed(evt);
            }
        });

        barra9.setText("Barra 9");
        barra9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra9ActionPerformed(evt);
            }
        });

        barra10.setText("Barra 10");
        barra10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra10ActionPerformed(evt);
            }
        });

        barra11.setText("Barra 11");
        barra11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra11ActionPerformed(evt);
            }
        });

        barra12.setText("Barra 12");
        barra12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra12ActionPerformed(evt);
            }
        });

        barra13.setText("Barra 13");
        barra13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barra13ActionPerformed(evt);
            }
        });

        alta3.setText("Alta 3");
        alta3.setToolTipText("");
        alta3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                alta3ActionPerformed(evt);
            }
        });

        mesa6.setText("Mesa 6");
        mesa6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mesa6ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(110, 110, 110)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(mesa3, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(mesa1, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(179, 179, 179)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(mesa4, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(178, 178, 178)
                                .addComponent(mesa5, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 331, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(41, 41, 41)
                                .addComponent(mesa2, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(mesa6, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(239, 239, 239)
                                .addComponent(alta1)
                                .addGap(82, 82, 82)
                                .addComponent(alta2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(alta3))
                            .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(barra1)
                                .addGap(18, 18, 18)
                                .addComponent(barra2)
                                .addGap(18, 18, 18)
                                .addComponent(barra3)
                                .addGap(18, 18, 18)
                                .addComponent(barra4)
                                .addGap(18, 18, 18)
                                .addComponent(barra5)
                                .addGap(18, 18, 18)
                                .addComponent(barra6)
                                .addGap(18, 18, 18)
                                .addComponent(barra7)))
                        .addGap(18, 18, 18)
                        .addComponent(barra8)
                        .addGap(18, 18, 18)
                        .addComponent(barra9)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(barra10)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(barra11)
                        .addGap(18, 18, 18)
                        .addComponent(barra12)
                        .addGap(18, 18, 18)
                        .addComponent(barra13))
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(159, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(barra1, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra2, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra4, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra3, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra5, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra6, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra7, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra8, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra9, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra10, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra11, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra12, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(barra13, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(97, 97, 97)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(alta1, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(alta2, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(alta3, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 81, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(mesa1, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addGap(2, 2, 2)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(mesa6, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(mesa2, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(95, 95, 95)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(mesa4, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(mesa5, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(mesa3, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void alta1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_alta1ActionPerformed
        mesaSeleccionada(27);
    }//GEN-LAST:event_alta1ActionPerformed

    private void barra1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra1ActionPerformed
        mesaSeleccionada(1);
    }//GEN-LAST:event_barra1ActionPerformed

    private void barra2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra2ActionPerformed
        mesaSeleccionada(2);
    }//GEN-LAST:event_barra2ActionPerformed

    private void barra4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra4ActionPerformed
        mesaSeleccionada(4);
    }//GEN-LAST:event_barra4ActionPerformed

    private void barra3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra3ActionPerformed
        mesaSeleccionada(3);
    }//GEN-LAST:event_barra3ActionPerformed

    private void barra5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra5ActionPerformed
        mesaSeleccionada(5);
    }//GEN-LAST:event_barra5ActionPerformed

    private void barra6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra6ActionPerformed
        mesaSeleccionada(6);
    }//GEN-LAST:event_barra6ActionPerformed

    private void barra7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra7ActionPerformed
        mesaSeleccionada(7);
    }//GEN-LAST:event_barra7ActionPerformed

    private void barra8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra8ActionPerformed
        mesaSeleccionada(8);
    }//GEN-LAST:event_barra8ActionPerformed

    private void barra9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra9ActionPerformed
        mesaSeleccionada(9);
    }//GEN-LAST:event_barra9ActionPerformed

    private void barra10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra10ActionPerformed
        mesaSeleccionada(10);
    }//GEN-LAST:event_barra10ActionPerformed

    private void barra11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra11ActionPerformed
        mesaSeleccionada(11);
    }//GEN-LAST:event_barra11ActionPerformed

    private void barra12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra12ActionPerformed
        mesaSeleccionada(12);
    }//GEN-LAST:event_barra12ActionPerformed

    private void barra13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barra13ActionPerformed
        mesaSeleccionada(13);
    }//GEN-LAST:event_barra13ActionPerformed

    private void mesa1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mesa1ActionPerformed
        mesaSeleccionada(14);
    }//GEN-LAST:event_mesa1ActionPerformed

    private void alta2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_alta2ActionPerformed
        mesaSeleccionada(28);
    }//GEN-LAST:event_alta2ActionPerformed

    private void mesa2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mesa2ActionPerformed
        mesaSeleccionada(15);
    }//GEN-LAST:event_mesa2ActionPerformed

    private void mesa3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mesa3ActionPerformed
        mesaSeleccionada(16);
    }//GEN-LAST:event_mesa3ActionPerformed

    private void mesa4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mesa4ActionPerformed
        mesaSeleccionada(17);
    }//GEN-LAST:event_mesa4ActionPerformed

    private void mesa5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mesa5ActionPerformed
        mesaSeleccionada(18);
    }//GEN-LAST:event_mesa5ActionPerformed

    private void terraza1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_terraza1ActionPerformed
        mesaSeleccionada(23);
    }//GEN-LAST:event_terraza1ActionPerformed

    private void terraza2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_terraza2ActionPerformed
        mesaSeleccionada(24);
    }//GEN-LAST:event_terraza2ActionPerformed

    private void terraza3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_terraza3ActionPerformed
        mesaSeleccionada(25);
    }//GEN-LAST:event_terraza3ActionPerformed

    private void terraza4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_terraza4ActionPerformed
        mesaSeleccionada(26);
    }//GEN-LAST:event_terraza4ActionPerformed

    private void alta3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_alta3ActionPerformed
        mesaSeleccionada(29);
    }//GEN-LAST:event_alta3ActionPerformed

    private void mesa6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mesa6ActionPerformed
        mesaSeleccionada(19);
    }//GEN-LAST:event_mesa6ActionPerformed

    
    private void mesaSeleccionada(int idMesa){
        try (Connection conn = DatabaseConfig.connect()) {
            System.out.println("Conectado seleccion.");
            String query = "UPDATE valores set valorint = ? WHERE estado = 'mesaActual';";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, String.valueOf(idMesa));
            pstmt.executeUpdate();
        } catch (Exception e){
            System.err.println("Error de conexion." + e.getMessage());
        }
        ventanaPadre.refrescarDatos();
        this.dispose();
    }    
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
            java.util.logging.Logger.getLogger(SeleccionMesa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SeleccionMesa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SeleccionMesa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SeleccionMesa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                // new SeleccionMesa(TPVBar2 tpv).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton alta1;
    private javax.swing.JButton alta2;
    private javax.swing.JButton alta3;
    private javax.swing.JButton barra1;
    private javax.swing.JButton barra10;
    private javax.swing.JButton barra11;
    private javax.swing.JButton barra12;
    private javax.swing.JButton barra13;
    private javax.swing.JButton barra2;
    private javax.swing.JButton barra3;
    private javax.swing.JButton barra4;
    private javax.swing.JButton barra5;
    private javax.swing.JButton barra6;
    private javax.swing.JButton barra7;
    private javax.swing.JButton barra8;
    private javax.swing.JButton barra9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JButton mesa1;
    private javax.swing.JButton mesa2;
    private javax.swing.JButton mesa3;
    private javax.swing.JButton mesa4;
    private javax.swing.JButton mesa5;
    private javax.swing.JButton mesa6;
    private javax.swing.JButton terraza1;
    private javax.swing.JButton terraza2;
    private javax.swing.JButton terraza3;
    private javax.swing.JButton terraza4;
    // End of variables declaration//GEN-END:variables
}
