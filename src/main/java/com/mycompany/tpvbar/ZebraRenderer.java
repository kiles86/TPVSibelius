/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tpvbar;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Andres
 */
public class ZebraRenderer extends DefaultTableCellRenderer{
    private final Color colorPar = new Color(240, 240, 240); // gris claro
    private final Color colorImpar = Color.WHITE;
    private final Color colorEliminar = new Color(220, 50, 50);
    private final Color colorModificar = new Color(50, 100, 220);
    private final Color colorTextoBoton = Color.WHITE;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
        boolean isSelected, boolean hasFocus, int row, int column) {

        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        
        String texto = value != null ? value.toString(): "";

        if (!isSelected) {
            if ("Eliminar".equals(texto)){
                setBackground(colorEliminar);
                setForeground(colorTextoBoton);
            } else if ("Modificar".equals(texto)){
                setBackground(colorModificar);
                setForeground(colorTextoBoton);
            } else{
                setBackground((row % 2 == 0) ? colorPar : colorImpar);
                setForeground(Color.BLACK);
            }
        } else {
            setBackground(table.getSelectionBackground());
            setForeground(table.getSelectionForeground());
        }
        
        String nombreColumna = table.getColumnName(column).toLowerCase();
        if (nombreColumna.contains("precio")){
            setHorizontalAlignment(RIGHT); // A la derecha
        } else if (nombreColumna.contains("producto")){
            setHorizontalAlignment(LEFT); // Izquierda
        } else{
            setHorizontalAlignment(CENTER); // Centrados
        }
        
        return this;
    }
    
}
