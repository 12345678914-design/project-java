package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.ExtractorVariables;
import com.mycompany.proyecto.java.logica.LectorDocumento;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.regex.Matcher;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.text.html.HTMLEditorKit;

/** Muestra el contenido de un documento (párrafos y tablas) como HTML, en un panel o en un JDialog. */
final class VisorDocumento {

    private VisorDocumento() {
    }

    static JEditorPane crearVisor() {
        JEditorPane visor = new JEditorPane();
        visor.setEditable(false);
        visor.setEditorKit(new HTMLEditorKit());
        visor.setBackground(VentanaInicio.FONDO);
        visor.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        visor.setFont(visor.getFont().deriveFont(14f));
        return visor;
    }

    /** JDialog con el contenido completo del documento (botón "Ver documento"). */
    static JDialog crearDialogo(Window duenio, String nombreDocumento, List<LectorDocumento.Bloque> bloques) {
        JDialog dlg = new JDialog(duenio, "Documento: " + nombreDocumento, JDialog.ModalityType.MODELESS);
        JEditorPane visor = crearVisor();
        visor.setText(html(bloques == null || bloques.isEmpty()
                ? "<p class='nota'>El documento no tiene texto legible.</p>" : aHtml(bloques)));
        visor.setCaretPosition(0);
        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(e -> dlg.dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(cerrar);
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(UiUtil.scrollVertical(visor), BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);
        dlg.setContentPane(raiz);
        dlg.getRootPane().registerKeyboardAction(e -> dlg.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(760, 560);
        dlg.setLocationRelativeTo(duenio);
        return dlg;
    }

    static String aHtml(List<LectorDocumento.Bloque> bloques) {
        StringBuilder sb = new StringBuilder();
        int nTabla = 0;
        for (LectorDocumento.Bloque b : bloques) {
            if (b instanceof LectorDocumento.Parrafo p) {
                sb.append("<p>").append(resaltarNumeros(p.texto()).replace("\n", "<br>")).append("</p>");
            } else if (b instanceof LectorDocumento.Tabla t) {
                nTabla++;
                sb.append("<p class='etiqueta'>Tabla ").append(nTabla).append("</p><table cellspacing='0' cellpadding='4'>");
                for (List<String> fila : t.filas()) {
                    sb.append("<tr>");
                    for (String celda : fila) sb.append("<td>").append(esc(celda)).append("</td>");
                    sb.append("</tr>");
                }
                sb.append("</table>");
            }
        }
        return sb.toString();
    }

    static String resaltarNumeros(String texto) {
        StringBuilder sb = new StringBuilder();
        Matcher m = ExtractorVariables.NUMERO.matcher(texto);
        int ult = 0;
        while (m.find()) {
            sb.append(esc(texto.substring(ult, m.start())));
            sb.append("<span class='num'>").append(esc(m.group())).append("</span>");
            ult = m.end();
        }
        sb.append(esc(texto.substring(ult)));
        return sb.toString();
    }

    static String html(String cuerpo) {
        return "<html><head><style>"
                + "body{color:#F8F8F2;font-size:13pt;margin:14px 16px;}"
                + "p{margin-top:0;margin-bottom:10px;}"
                + ".num{color:#FFB86C;font-weight:bold;}"
                + ".marca{color:#282A36;background-color:#FFB86C;font-weight:bold;}"
                + ".nota{color:#A9B1D6;}"
                + ".error{color:#FF5555;font-weight:bold;}"
                + ".etiqueta{color:#8BE9FD;font-weight:bold;margin-bottom:4px;}"
                + "table{border:1px solid #6272A4;margin-bottom:12px;}"
                + "td{border:1px solid #6272A4;color:#F8F8F2;}"
                + "</style></head><body>" + cuerpo + "</body></html>";
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
