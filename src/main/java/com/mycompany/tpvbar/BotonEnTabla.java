/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tpvbar;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/**
 *
 * @author Andres
 */
public class BotonEnTabla {
    
    public static class ButtonRenderer extends JButton implements TableCellRenderer{
        public ButtonRenderer(String text){
            setOpaque(true);
            setBackground(Color.WHITE);
            setOpaque(true);
            setContentAreaFilled(true);
            setText(text);
        }
        
        private final Color colorEliminar = new Color(172, 0, 0);
        private final Color colorModificar = new Color(0, 73, 172);
        private final Color colorTextoBoton = Color.WHITE;
        private final Color colorPar = new Color(240, 240, 240); // gris claro
        private final Color colorImpar = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            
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
            }
            
            setFont(new Font("Arial", Font.BOLD, 16));
            
            return this;
        }
    }
}
