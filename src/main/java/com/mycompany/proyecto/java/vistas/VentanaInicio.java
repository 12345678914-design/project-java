package com.mycompany.proyecto.java.vistas;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Pantalla de inicio de XProcess: zona para arrastrar y soltar un documento Word, PDF o Excel.
 */
public class VentanaInicio extends JFrame {

    static final Color FONDO = new Color(0x28, 0x2A, 0x36);
    static final Color TEXTO = new Color(0xF8, 0xF8, 0xF2);
    static final Color TEXTO_SUAVE = new Color(0xA9, 0xB1, 0xD6);
    static final Color BORDE_REPOSO = new Color(0x62, 0x72, 0xA4);
    static final Color ACENTO = new Color(0x8B, 0xE9, 0xFD);
    static final Color EXITO = new Color(0x50, 0xFA, 0x7B);
    static final Color COLOR_ERROR = new Color(0xFF, 0x55, 0x55);
    static final Color WORD = new Color(0x41, 0x87, 0xF0);
    static final Color PDF = new Color(0xF4, 0x43, 0x36);
    static final Color EXCEL = new Color(0x21, 0xA3, 0x66);

    private static final String[] EXTENSIONES = {"docx", "doc", "pdf", "xlsx", "xls"};

    private final ZonaArrastre zona = new ZonaArrastre();

    public VentanaInicio() {
        super("XProcess");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));
        raiz.add(zona, BorderLayout.CENTER);
        setContentPane(raiz);
        setMinimumSize(new Dimension(640, 460));
        setSize(880, 600);
    }

    /** Estado actual (para pruebas). */
    ZonaArrastre getZona() {
        return zona;
    }

    static boolean esDocumentoValido(File f) {
        if (f == null || !f.isFile()) return false;
        String ext = extension(f);
        for (String e : EXTENSIONES) {
            if (e.equals(ext)) return true;
        }
        return false;
    }

    static String extension(File f) {
        String n = f.getName();
        int i = n.lastIndexOf('.');
        return i < 0 ? "" : n.substring(i + 1).toLowerCase(Locale.ROOT);
    }

    static String tamanoLegible(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private void continuar(File documento) {
        EntornoTrabajo entorno = new EntornoTrabajo(documento);
        entorno.setLocationRelativeTo(this);
        entorno.setVisible(true);
        dispose();
    }

    /** Lee la lista de archivos de un Transferable (Windows/macOS usan javaFileList; Linux suele usar text/uri-list). */
    @SuppressWarnings("unchecked")
    static List<File> archivosDe(Transferable t) throws Exception {
        if (t.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
            return new ArrayList<>((List<File>) t.getTransferData(DataFlavor.javaFileListFlavor));
        }
        DataFlavor uriList = new DataFlavor("text/uri-list;class=java.lang.String");
        if (t.isDataFlavorSupported(uriList)) {
            List<File> res = new ArrayList<>();
            for (String linea : ((String) t.getTransferData(uriList)).split("\r?\n")) {
                String l = linea.trim();
                if (l.isEmpty() || l.startsWith("#")) continue;
                try {
                    res.add(new File(new URI(l)));
                } catch (Exception ignored) {
                    // línea que no es un archivo local
                }
            }
            return res;
        }
        return List.of();
    }

    static boolean ofreceArchivos(Transferable t) {
        if (t == null) return false;
        for (DataFlavor f : t.getTransferDataFlavors()) {
            if (f.isFlavorJavaFileListType() || "uri-list".equals(f.getSubType())) return true;
        }
        return false;
    }

    enum Estado { ESPERANDO, ARRASTRANDO, NO_VALIDO, CARGADO }

    /** Zona de arrastre con sus cuatro estados visuales. */
    final class ZonaArrastre extends JPanel {

        private Estado estado = Estado.ESPERANDO;
        private File documento;
        private final IconoDocumento icono = new IconoDocumento();
        private final JLabel lblIcono = new JLabel(icono);
        private final JLabel lblTitulo = new JLabel();
        private final JLabel lblSubtitulo = new JLabel();
        private final JLabel lblAyuda = new JLabel();
        private final JButton btnContinuar = new JButton("Continuar");
        private final JButton btnCambiar = new JButton("Cambiar documento");
        private final JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        private final Timer timerError = new Timer(2600, e -> volverAReposo());

        ZonaArrastre() {
            setOpaque(false);
            setLayout(new GridBagLayout());
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            timerError.setRepeats(false);

            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            for (JLabel l : new JLabel[]{lblIcono, lblTitulo, lblSubtitulo, lblAyuda}) {
                l.setAlignmentX(Component.CENTER_ALIGNMENT);
                l.setHorizontalAlignment(SwingConstants.CENTER);
            }
            Font base = lblTitulo.getFont();
            lblTitulo.setFont(base.deriveFont(Font.BOLD, 28f));
            lblSubtitulo.setFont(base.deriveFont(Font.PLAIN, 17f));
            lblAyuda.setFont(base.deriveFont(Font.PLAIN, 13f));
            lblAyuda.setForeground(TEXTO_SUAVE);

            btnContinuar.setFont(base.deriveFont(Font.BOLD, 14f));
            btnContinuar.putClientProperty("JButton.buttonType", "roundRect");
            btnContinuar.setBackground(new Color(0x3B, 0x8E, 0x5A));
            btnContinuar.setForeground(Color.WHITE);
            btnCambiar.putClientProperty("JButton.buttonType", "roundRect");
            btnContinuar.addActionListener(e -> continuar(documento));
            btnCambiar.addActionListener(e -> abrirSelector());
            botones.setOpaque(false);
            botones.add(btnCambiar);
            botones.add(btnContinuar);
            botones.setAlignmentX(Component.CENTER_ALIGNMENT);

            centro.add(lblIcono);
            centro.add(Box.createVerticalStrut(22));
            centro.add(lblTitulo);
            centro.add(Box.createVerticalStrut(10));
            centro.add(lblSubtitulo);
            centro.add(Box.createVerticalStrut(18));
            centro.add(lblAyuda);
            centro.add(Box.createVerticalStrut(22));
            centro.add(botones);
            add(centro);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (estado != Estado.CARGADO) abrirSelector();
                }
            });

            new DropTarget(this, DnDConstants.ACTION_COPY, new DropTargetAdapter() {
                @Override
                public void dragEnter(DropTargetDragEvent e) {
                    evaluarArrastre(e);
                }

                @Override
                public void dragOver(DropTargetDragEvent e) {
                    if (estado == Estado.NO_VALIDO) e.rejectDrag(); else e.acceptDrag(DnDConstants.ACTION_COPY);
                }

                @Override
                public void dragExit(DropTargetEvent e) {
                    if (estado == Estado.ARRASTRANDO || estado == Estado.NO_VALIDO) volverAReposo();
                }

                @Override
                public void drop(DropTargetDropEvent e) {
                    e.acceptDrop(DnDConstants.ACTION_COPY);
                    try {
                        recibirArchivos(archivosDe(e.getTransferable()));
                        e.dropComplete(true);
                    } catch (Exception ex) {
                        e.dropComplete(false);
                        mostrarNoValido("No se pudo leer el archivo arrastrado.");
                    }
                }
            });

            aplicarEstado(Estado.ESPERANDO);
        }

        private void evaluarArrastre(DropTargetDragEvent e) {
            timerError.stop();
            Transferable t = e.getTransferable();
            if (!ofreceArchivos(t)) {
                e.rejectDrag();
                aplicarEstado(Estado.NO_VALIDO, "Eso no es un archivo", "Arrastra un documento Word, PDF o Excel");
                return;
            }
            try {
                List<File> archivos = archivosDe(t);
                if (!archivos.isEmpty() && archivos.stream().noneMatch(VentanaInicio::esDocumentoValido)) {
                    e.rejectDrag();
                    aplicarEstado(Estado.NO_VALIDO, "Formato no compatible", "Solo se aceptan archivos .docx, .doc, .pdf, .xlsx o .xls");
                    return;
                }
            } catch (Exception ignored) {
                // Algunas plataformas no dejan leer el contenido hasta soltarlo: se valida en drop().
            }
            e.acceptDrag(DnDConstants.ACTION_COPY);
            aplicarEstado(Estado.ARRASTRANDO);
        }

        void recibirArchivos(List<File> archivos) {
            for (File f : archivos) {
                if (esDocumentoValido(f)) {
                    documento = f;
                    aplicarEstado(Estado.CARGADO);
                    return;
                }
            }
            mostrarNoValido("Solo se aceptan archivos .docx, .doc, .pdf, .xlsx o .xls");
        }

        private void mostrarNoValido(String detalle) {
            aplicarEstado(Estado.NO_VALIDO, "Formato no compatible", detalle);
            timerError.restart();
        }

        private void volverAReposo() {
            aplicarEstado(documento != null ? Estado.CARGADO : Estado.ESPERANDO);
        }

        private void abrirSelector() {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Selecciona tu documento Word, PDF o Excel");
            fc.setFileFilter(new FileNameExtensionFilter("Documentos Word, PDF o Excel (*.docx, *.doc, *.pdf, *.xlsx, *.xls)", EXTENSIONES));
            if (fc.showOpenDialog(VentanaInicio.this) == JFileChooser.APPROVE_OPTION) {
                recibirArchivos(List.of(fc.getSelectedFile()));
            }
        }

        Estado getEstado() {
            return estado;
        }

        private void aplicarEstado(Estado nuevo) {
            aplicarEstado(nuevo, null, null);
        }

        private void aplicarEstado(Estado nuevo, String titulo, String detalle) {
            estado = nuevo;
            botones.setVisible(nuevo == Estado.CARGADO);
            setCursor(Cursor.getPredefinedCursor(nuevo == Estado.CARGADO ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
            switch (nuevo) {
                case ESPERANDO -> {
                    icono.configurar(IconoDocumento.Modo.SUBIR, BORDE_REPOSO, ACENTO, null);
                    lblTitulo.setText("Bienvenido a XProcess");
                    lblTitulo.setForeground(TEXTO);
                    lblSubtitulo.setText("Jala tu documento Word, PDF o Excel para empezar");
                    lblSubtitulo.setForeground(TEXTO);
                    lblAyuda.setText("o haz clic aquí para buscarlo  ·  .docx  ·  .doc  ·  .pdf  ·  .xlsx  ·  .xls");
                }
                case ARRASTRANDO -> {
                    icono.configurar(IconoDocumento.Modo.SUBIR, ACENTO, ACENTO, null);
                    lblTitulo.setText("Suelta tu documento aquí");
                    lblTitulo.setForeground(ACENTO);
                    lblSubtitulo.setText("Lo prepararemos para empezar");
                    lblSubtitulo.setForeground(TEXTO);
                    lblAyuda.setText(" ");
                }
                case NO_VALIDO -> {
                    icono.configurar(IconoDocumento.Modo.FALLO, COLOR_ERROR, COLOR_ERROR, null);
                    lblTitulo.setText(titulo);
                    lblTitulo.setForeground(COLOR_ERROR);
                    lblSubtitulo.setText(detalle);
                    lblSubtitulo.setForeground(TEXTO);
                    lblAyuda.setText("Prueba con un documento Word, PDF o Excel");
                }
                case CARGADO -> {
                    String ext = extension(documento);
                    boolean esPdf = "pdf".equals(ext);
                    boolean esExcel = ext.startsWith("xls");
                    Color marca = esPdf ? PDF : esExcel ? EXCEL : WORD;
                    icono.configurar(IconoDocumento.Modo.LISTO, marca, EXITO, esPdf ? "PDF" : esExcel ? "X" : "W");
                    lblTitulo.setText("Documento listo");
                    lblTitulo.setForeground(EXITO);
                    lblSubtitulo.setText(documento.getName());
                    lblSubtitulo.setForeground(TEXTO);
                    lblAyuda.setText((esPdf ? "PDF" : esExcel ? "Excel" : "Word") + "  ·  " + tamanoLegible(documento.length())
                            + "  ·  puedes soltar otro para reemplazarlo");
                }
            }
            lblIcono.repaint();
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float m = 2f;
            RoundRectangle2D caja = new RoundRectangle2D.Float(m, m, getWidth() - 2 * m - 1, getHeight() - 2 * m - 1, 28, 28);
            Color borde;
            Color relleno;
            boolean discontinuo;
            switch (estado) {
                case ARRASTRANDO -> { borde = ACENTO; relleno = new Color(0x8B, 0xE9, 0xFD, 22); discontinuo = false; }
                case NO_VALIDO -> { borde = COLOR_ERROR; relleno = new Color(0xFF, 0x55, 0x55, 18); discontinuo = false; }
                case CARGADO -> { borde = EXITO; relleno = new Color(0x50, 0xFA, 0x7B, 12); discontinuo = false; }
                default -> { borde = BORDE_REPOSO; relleno = new Color(0x44, 0x47, 0x5A, 70); discontinuo = true; }
            }
            g2.setColor(relleno);
            g2.fill(caja);
            g2.setColor(borde);
            g2.setStroke(discontinuo
                    ? new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{12f, 9f}, 0f)
                    : new BasicStroke(2.6f));
            g2.draw(caja);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Icono dibujado: documento con flecha (subir), con insignia W/PDF (listo) o con aspa (error). */
    static final class IconoDocumento implements Icon {

        enum Modo { SUBIR, LISTO, FALLO }

        private Modo modo = Modo.SUBIR;
        private Color hoja = BORDE_REPOSO;
        private Color detalle = ACENTO;
        private String insignia;

        void configurar(Modo modo, Color hoja, Color detalle, String insignia) {
            this.modo = modo;
            this.hoja = hoja;
            this.detalle = detalle;
            this.insignia = insignia;
        }

        @Override
        public int getIconWidth() {
            return 96;
        }

        @Override
        public int getIconHeight() {
            return 112;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x + 14, y + 4);
            int w = 68, h = 88, pliegue = 20;

            Path2D hojaPath = new Path2D.Float();
            hojaPath.moveTo(0, 6);
            hojaPath.quadTo(0, 0, 6, 0);
            hojaPath.lineTo(w - pliegue, 0);
            hojaPath.lineTo(w, pliegue);
            hojaPath.lineTo(w, h - 6);
            hojaPath.quadTo(w, h, w - 6, h);
            hojaPath.lineTo(6, h);
            hojaPath.quadTo(0, h, 0, h - 6);
            hojaPath.closePath();
            g2.setColor(new Color(hoja.getRed(), hoja.getGreen(), hoja.getBlue(), 40));
            g2.fill(hojaPath);
            g2.setColor(hoja);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(hojaPath);
            Path2D esquina = new Path2D.Float();
            esquina.moveTo(w - pliegue, 0);
            esquina.lineTo(w - pliegue, pliegue);
            esquina.lineTo(w, pliegue);
            g2.draw(esquina);

            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = w / 2, cy = h / 2 + 8;
            switch (modo) {
                case SUBIR -> {
                    g2.setColor(detalle);
                    g2.drawLine(cx, cy + 16, cx, cy - 14);
                    g2.drawLine(cx - 12, cy - 2, cx, cy - 14);
                    g2.drawLine(cx + 12, cy - 2, cx, cy - 14);
                }
                case FALLO -> {
                    g2.setColor(detalle);
                    g2.drawLine(cx - 12, cy - 12, cx + 12, cy + 12);
                    g2.drawLine(cx + 12, cy - 12, cx - 12, cy + 12);
                }
                case LISTO -> {
                    g2.setColor(hoja);
                    g2.fillRoundRect(8, cy - 16, w - 16, 30, 8, 8);
                    g2.setColor(Color.WHITE);
                    g2.setFont(c.getFont().deriveFont(Font.BOLD, insignia != null && insignia.length() > 1 ? 16f : 19f));
                    String txt = insignia == null ? "" : insignia;
                    int tw = g2.getFontMetrics().stringWidth(txt);
                    g2.drawString(txt, (w - tw) / 2f, cy + 5);
                    g2.setColor(FONDO);
                    g2.fillOval(w - 14, h - 22, 30, 30);
                    g2.setColor(detalle);
                    g2.fillOval(w - 12, h - 20, 26, 26);
                    g2.setColor(FONDO);
                    g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(w - 5, h - 7, w, h - 2);
                    g2.drawLine(w, h - 2, w + 8, h - 12);
                }
            }
            g2.dispose();
        }
    }
}
