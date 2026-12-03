/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyecto.java;

import com.formdev.flatlaf.FlatDarculaLaf;
import com.mycompany.proyecto.java.vistas.VentanaInicio;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 *
 * @author isai
 */
public class ProyectoJava {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarculaLaf());
        } catch (UnsupportedLookAndFeelException ex) {
            Logger.getLogger(ProyectoJava.class.getName()).log(Level.SEVERE, null, ex);
        }

        SwingUtilities.invokeLater(() -> {
            VentanaInicio inicio = new VentanaInicio();
            inicio.setLocationRelativeTo(null);
            inicio.setVisible(true);
        });
    }
}
