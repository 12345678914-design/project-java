/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.proyecto.java.vistas;

import com.formdev.flatlaf.FlatDarculaLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 *
 * @author isai
 */
public class MenuPrincipal extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MenuPrincipal.class.getName());

    /**
     * Creates new form MenuPrincipal
     */
    public MenuPrincipal() {
        initComponents();
        construirMenuTemas();
    }

    private void construirMenuTemas() {
        panelMenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 14, 10));
        scrollMenu.getVerticalScrollBar().setUnitIncrement(16);
        lblMenuTitulo.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));
        lblMenuTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[][] unidadesYTemas = {
            {"U", "Unidad I: Análisis de datos descriptivos"},
            {"1.1", "1.1. Introducción al análisis descriptivo"},
            {"1.2", "1.2. Organización y presentación de datos"},
            {"1.3", "1.3. Representación gráfica de datos"},
            {"1.4", "1.4. Medidas de tendencia central y posición"},
            {"1.5", "1.5. Medidas de dispersión"},
            {"1.6", "1.6. Análisis descriptivo con herramientas"},
            {"1.7", "1.7. Integración e interpretación"},

            {"U", "Unidad II: Proyecciones y regresión"},
            {"2.1", "2.1. Introducción a la regresión"},
            {"2.2", "2.2. Correlación estadística"},
            {"2.3", "2.3. Regresión lineal simple"},
            {"2.4", "2.4. Estimación y predicción"},
            {"2.5", "2.5. Evaluación del modelo de regresión"},
            {"2.6", "2.6. Regresión múltiple y proyecciones"},
            {"2.7", "2.7. Proyecto integrador de proyección"},

            {"U", "Unidad III: Combinatoria y probabilidades"},
            {"3.1", "3.1. Introducción al análisis combinatorio"},
            {"3.2", "3.2. Permutaciones"},
            {"3.3", "3.3. Combinaciones"},
            {"3.4", "3.4. Fundamentos de probabilidad"},
            {"3.5", "3.5. Reglas de probabilidad"},
            {"3.6", "3.6. Teorema de Bayes y aplicaciones"},
            {"3.7", "3.7. Integración combinatoria y prob."},

            {"U", "Unidad IV: Distribuciones discretas y continuas"},
            {"4.1", "4.1. Variables aleatorias"},
            {"4.2", "4.2. Distribuciones de prob. discretas"},
            {"4.3", "4.3. Distribución binomial"},
            {"4.4", "4.4. Distribución de Poisson"},
            {"4.5", "4.5. Distribuciones continuas"},
            {"4.6", "4.6. Distribución normal"},
            {"4.7", "4.7. Aplicación e integración de dist."}
        };

        for (String[] item : unidadesYTemas) {
            if ("U".equals(item[0])) {
                panelMenu.add(Box.createVerticalStrut(10));
                JLabel lblUnidad = new JLabel(item[1]);
                lblUnidad.setFont(lblUnidad.getFont().deriveFont(Font.BOLD, 12.5f));
                lblUnidad.setForeground(new Color(0x8B, 0xE9, 0xFD));
                lblUnidad.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
                lblUnidad.setAlignmentX(Component.LEFT_ALIGNMENT);
                panelMenu.add(lblUnidad);
            } else {
                String codigo = item[0];
                String nombre = item[1];
                JButton btn = new JButton(nombre);
                btn.setHorizontalAlignment(SwingConstants.LEFT);
                btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
                btn.setAlignmentX(Component.LEFT_ALIGNMENT);
                btn.addActionListener(e -> mostrarPanel(PanelesTemas.crearPanelPorCodigo(codigo)));
                panelMenu.add(btn);
                panelMenu.add(Box.createVerticalStrut(4));
            }
        }
        panelMenu.revalidate();
        panelMenu.repaint();
    }

    /** Documento elegido en la pantalla de inicio (Word o PDF). */
    private java.io.File documento;

    public void setDocumento(java.io.File documento) {
        this.documento = documento;
        if (documento != null) {
            setTitle("XProcess - " + documento.getName());
            lblBienvenida.setText("<html><div style='text-align:center'>Documento cargado: <b>"
                    + documento.getName().replace("&", "&amp;").replace("<", "&lt;")
                    + "</b><br>Selecciona un tema del menú izquierdo para continuar.</div></html>");
        }
    }

    public java.io.File getDocumento() {
        return documento;
    }

    private void mostrarPanel(JPanel panel) {
        panelContenido.removeAll();
        panelContenido.add(panel, BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollMenu = new javax.swing.JScrollPane();
        panelMenu = new javax.swing.JPanel();
        lblMenuTitulo = new javax.swing.JLabel();
        panelContenido = new javax.swing.JPanel();
        lblBienvenida = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Proyecto Estadística - Todas las Unidades");

        panelMenu.setLayout(new javax.swing.BoxLayout(panelMenu, javax.swing.BoxLayout.Y_AXIS));

        lblMenuTitulo.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMenuTitulo.setText("TEMARIO DE ESTADÍSTICA");
        panelMenu.add(lblMenuTitulo);

        scrollMenu.setViewportView(panelMenu);

        panelContenido.setLayout(new java.awt.BorderLayout());

        lblBienvenida.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblBienvenida.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBienvenida.setText("Selecciona un tema del menú izquierdo para cargar y probar sus funciones.");
        panelContenido.add(lblBienvenida, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(scrollMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 305, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelContenido, javax.swing.GroupLayout.DEFAULT_SIZE, 780, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollMenu)
            .addComponent(panelContenido, javax.swing.GroupLayout.DEFAULT_SIZE, 660, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(new FlatDarculaLaf());
        } catch (UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            MenuPrincipal menu = new MenuPrincipal();
            menu.setLocationRelativeTo(null);
            menu.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblBienvenida;
    private javax.swing.JLabel lblMenuTitulo;
    private javax.swing.JPanel panelContenido;
    private javax.swing.JPanel panelMenu;
    private javax.swing.JScrollPane scrollMenu;
    // End of variables declaration//GEN-END:variables
}
