/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tpvbar;

import javax.swing.*;
import java.awt.*;
import java.awt.Font.*;
import java.awt.event.*;

/**
 *
 * @author Andres
 */
public class VentanaImprimirTicket extends JDialog{
    private boolean cerrarPedido = false;
    
    public VentanaImprimirTicket(JFrame parent, int idPedido){
        super(parent, "Imprimir Ticket", true); // true es igual a modal
        
        setLayout(new BorderLayout());
        
        JLabel label = new JLabel("¿Desea imprimir el ticket?");
        JCheckBox checkCerrar = new JCheckBox("Cerrar pedido");
        
        JButton btnImprimir = new JButton("Imprimir");
        
        btnImprimir.addActionListener(e -> {
            // ====== AQUI LA LOGICA PARA IMPRIMIR EL TICKET ======
            
            System.out.println("Imprimiendo pedido: " + idPedido);
            // Imprimir el ticket
            
            if (checkCerrar.isSelected()){
                cerrarPedido = true;
                System.out.println("Cerrando pedido: " + idPedido);
                // ====== AQUI CERRAR EL PEDIDO =============
            }
            
            
        });
        
        JPanel panelCentro = new JPanel(new GridLayout(2, 1));
        panelCentro.add(label);
        panelCentro.add(checkCerrar);
        
        JPanel panelSur = new JPanel();
        panelSur.add(btnImprimir);
        
        add(panelCentro, BorderLayout.CENTER);
        add(panelSur, BorderLayout.SOUTH);
        
        setSize(300, 150);
        setLocationRelativeTo(parent);
    }
    
    public boolean isCerrarPedido(){
        return cerrarPedido;
    }
}
