package com.mycompany.proyecto.java.vistas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * JDialog «Ver fórmulas»: muestra en dos tablas cómo se trata cada entrada que pide la
 * herramienta (símbolo y tratamiento) y las fórmulas con las que se calcula.
 */
final class DialogoFormulas {

    private DialogoFormulas() {
    }

    static JDialog crear(Window duenio, Herramienta h) {
        JDialog dlg = new JDialog(duenio, "Fórmulas · " + h.nombre, JDialog.ModalityType.MODELESS);
        JEditorPane visor = VisorDocumento.crearVisor();
        visor.setText(html(h));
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
        dlg.setSize(820, 600);
        dlg.setLocationRelativeTo(duenio);
        return dlg;
    }

    static String html(Herramienta h) {
        FormulasHerramientas.Ficha f = FormulasHerramientas.de(h.nombre);
        StringBuilder sb = new StringBuilder();
        sb.append("<p class='titulo'>").append(VisorDocumento.esc(h.nombre)).append("</p>");
        sb.append("<p class='nota'>").append(VisorDocumento.esc(h.unidad)).append("</p>");
        if (f == null) {
            sb.append("<p class='nota'>Esta herramienta todavía no tiene fórmulas descritas.</p>");
            return estilo(sb.toString());
        }
        sb.append("<p class='etiqueta'>Entradas que pide el programa</p>");
        sb.append("<table width='100%' cellspacing='0' cellpadding='6'><tr>")
                .append("<th width='26%'>Entrada</th><th width='16%'>Símbolo</th><th>Cómo se trata</th></tr>");
        for (FormulasHerramientas.Entrada e : f.entradas()) {
            sb.append("<tr><td>").append(VisorDocumento.esc(etiqueta(h, e.clave()))).append("</td>")
                    .append("<td class='sim'>").append(VisorDocumento.esc(e.simbolo())).append("</td>")
                    .append("<td>").append(VisorDocumento.esc(e.tratamiento())).append("</td></tr>");
        }
        sb.append("</table>");
        sb.append("<p class='etiqueta'>Fórmulas</p>");
        sb.append("<table width='100%' cellspacing='0' cellpadding='6'><tr>")
                .append("<th width='30%'>Qué calcula</th><th>Fórmula</th></tr>");
        for (FormulasHerramientas.Formula x : f.formulas()) {
            sb.append("<tr><td>").append(VisorDocumento.esc(x.nombre())).append("</td>")
                    .append("<td class='formula'>").append(VisorDocumento.esc(x.expresion())).append("</td></tr>");
        }
        sb.append("</table>");
        if (f.nota() != null) sb.append("<p class='nota'>Nota: ").append(VisorDocumento.esc(f.nota())).append("</p>");
        return estilo(sb.toString());
    }

    /** Etiqueta con la que el programa pide el dato (la misma que se ve a la izquierda). */
    private static String etiqueta(Herramienta h, String clave) {
        for (Herramienta.Param p : h.params) if (p.clave().equals(clave)) return p.etiqueta();
        return clave;
    }

    private static String estilo(String cuerpo) {
        return "<html><head><style>"
                + "body{color:#F8F8F2;font-size:12pt;margin:14px 18px;}"
                + ".titulo{color:#F8F8F2;font-size:16pt;font-weight:bold;margin-bottom:2px;}"
                + ".nota{color:#A9B1D6;margin-top:4px;}"
                + ".etiqueta{color:#8BE9FD;font-weight:bold;font-size:13pt;margin-top:14px;margin-bottom:6px;}"
                + "table{border:1px solid #6272A4;}"
                + "th{background-color:#343746;color:#8BE9FD;text-align:left;border:1px solid #6272A4;}"
                + "td{border:1px solid #6272A4;color:#F8F8F2;vertical-align:top;}"
                + ".sim{color:#FFB86C;font-weight:bold;}"
                + ".formula{color:#50FA7B;font-family:monospace;font-size:12pt;}"
                + "</style></head><body>" + cuerpo + "</body></html>";
    }
}
