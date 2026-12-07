package com.mycompany.tpvbar;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public final class ImportesDiariosDialog extends JDialog {
    private static final Locale ES = Locale.of("es", "ES");
    private static final String DIRECTORIO_INFORMES = "C:\\Informes\\";

    private final Connection connection;

    private final JSpinner spinnerFecha = new JSpinner(new SpinnerDateModel());
    private final JTextField txtEfectivo = new JTextField(12);
    private final JTextField txtTarjeta = new JTextField(12);
    private final JLabel lblEstado = new JLabel(" ");

    private final JSpinner spinnerAnio = new JSpinner();
    private final JComboBox<String> comboTrimestre = new JComboBox<>(new String[]{
        "1T (enero - marzo)", "2T (abril - junio)", "3T (julio - septiembre)", "4T (octubre - diciembre)"});

    public ImportesDiariosDialog(Window owner, Connection connection) {
        super(owner, "Importes diarios", Dialog.ModalityType.APPLICATION_MODAL);
        this.connection = connection;
        crearTablaSiNoExiste();
        construirInterfaz();
        cargarFecha(fechaSeleccionada());
    }

    private void crearTablaSiNoExiste() {
        String ddl = "CREATE TABLE IF NOT EXISTS importes_diarios ("
                + "fecha DATE PRIMARY KEY, "
                + "efectivo DECIMAL(12,2) NOT NULL DEFAULT 0, "
                + "tarjeta DECIMAL(12,2) NOT NULL DEFAULT 0, "
                + "actualizado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Statement statement = connection.createStatement()) {
            statement.execute(ddl);
        } catch (SQLException e) {
            mostrarError("No se pudo preparar la tabla de importes diarios", e.getMessage());
        }
    }

    private void construirInterfaz() {
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Registrar día", construirPanelRegistro());
        pestanas.addTab("Informe trimestral", construirPanelInforme());

        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(event -> dispose());
        JPanel acciones = new JPanel();
        acciones.add(cerrar);

        setLayout(new BorderLayout());
        add(pestanas, BorderLayout.CENTER);
        add(acciones, BorderLayout.SOUTH);
        setSize(520, 330);
        setLocationRelativeTo(getOwner());
    }

    private JPanel construirPanelRegistro() {
        spinnerFecha.setEditor(new JSpinner.DateEditor(spinnerFecha, "dd/MM/yyyy"));
        spinnerFecha.addChangeListener(event -> cargarFecha(fechaSeleccionada()));

        Font fuente = new Font("Dialog", Font.PLAIN, 18);
        spinnerFecha.setFont(fuente);
        txtEfectivo.setFont(fuente);
        txtTarjeta.setFont(fuente);

        JButton recalcular = new JButton("Proponer desde tickets");
        recalcular.addActionListener(event -> proponerDesdeTickets(fechaSeleccionada()));
        JButton guardar = new JButton("Guardar");
        guardar.addActionListener(event -> guardar());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        anadirFila(panel, c, 0, "Fecha:", spinnerFecha);
        anadirFila(panel, c, 1, "Efectivo (€):", txtEfectivo);
        anadirFila(panel, c, 2, "Tarjeta (€):", txtTarjeta);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        panel.add(lblEstado, c);

        JPanel botones = new JPanel();
        botones.add(recalcular);
        botones.add(guardar);
        c.gridy = 4;
        panel.add(botones, c);
        return panel;
    }

    private JPanel construirPanelInforme() {
        LocalDate trimestreAnterior = LocalDate.now().minusMonths(3);
        spinnerAnio.setModel(new SpinnerNumberModel(trimestreAnterior.getYear(), 2000, 2100, 1));
        spinnerAnio.setEditor(new JSpinner.NumberEditor(spinnerAnio, "0"));
        comboTrimestre.setSelectedIndex((trimestreAnterior.getMonthValue() - 1) / 3);

        JButton exportar = new JButton("Exportar a Excel");
        exportar.addActionListener(event -> exportarTrimestre());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        anadirFila(panel, c, 0, "Año:", spinnerAnio);
        anadirFila(panel, c, 1, "Trimestre:", comboTrimestre);

        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        panel.add(new JLabel("<html>Genera un Excel con todos los días del trimestre. Incluye columnas"
                + " para anotar el importe de tarjeta del banco y ver la diferencia.</html>"), c);
        c.gridy = 3;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        panel.add(exportar, c);
        return panel;
    }

    private static void anadirFila(JPanel panel, GridBagConstraints c, int fila, String etiqueta, java.awt.Component campo) {
        c.gridy = fila;
        c.gridwidth = 1;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(campo, c);
    }

    private LocalDate fechaSeleccionada() {
        Date fecha = (Date) spinnerFecha.getValue();
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void cargarFecha(LocalDate fecha) {
        String sql = "SELECT efectivo, tarjeta FROM importes_diarios WHERE fecha = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, fecha);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    txtEfectivo.setText(formatear(rs.getBigDecimal("efectivo")));
                    txtTarjeta.setText(formatear(rs.getBigDecimal("tarjeta")));
                    lblEstado.setText("Día ya registrado. Puede modificar los importes y guardar.");
                    return;
                }
            }
        } catch (SQLException e) {
            mostrarError("No se pudo consultar el día", e.getMessage());
            return;
        }
        proponerDesdeTickets(fecha);
    }

    private void proponerDesdeTickets(LocalDate fecha) {
        String sql = "SELECT "
                + "COALESCE(SUM(CASE WHEN metodopago = 'Efectivo' THEN importe ELSE 0 END), 0) AS efectivo, "
                + "COALESCE(SUM(CASE WHEN metodopago = 'Tarjeta' THEN importe ELSE 0 END), 0) AS tarjeta "
                + "FROM tickets WHERE fecha >= ? AND fecha < ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, fecha.atStartOfDay());
            statement.setObject(2, fecha.plusDays(1).atStartOfDay());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    txtEfectivo.setText(formatear(rs.getBigDecimal("efectivo")));
                    txtTarjeta.setText(formatear(rs.getBigDecimal("tarjeta")));
                }
            }
            lblEstado.setText("Importes propuestos a partir de los tickets del día (sin guardar).");
        } catch (SQLException e) {
            mostrarError("No se pudieron calcular los importes", e.getMessage());
        }
    }

    private void guardar() {
        BigDecimal efectivo;
        BigDecimal tarjeta;
        try {
            efectivo = leerImporte(txtEfectivo.getText());
            tarjeta = leerImporte(txtTarjeta.getText());
        } catch (NumberFormatException e) {
            mostrarError("Importe inválido", "Introduzca importes numéricos, por ejemplo 125,50.");
            return;
        }

        LocalDate fecha = fechaSeleccionada();
        String sql = "INSERT INTO importes_diarios (fecha, efectivo, tarjeta) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE efectivo = VALUES(efectivo), tarjeta = VALUES(tarjeta)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, fecha);
            statement.setBigDecimal(2, efectivo);
            statement.setBigDecimal(3, tarjeta);
            statement.executeUpdate();
            lblEstado.setText("Día ya registrado. Puede modificar los importes y guardar.");
            JOptionPane.showMessageDialog(this, "Importes del " + fecha.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    + " guardados correctamente.", "Guardado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            mostrarError("No se pudieron guardar los importes", e.getMessage());
        }
    }

    private void exportarTrimestre() {
        int anio = (Integer) spinnerAnio.getValue();
        int trimestre = comboTrimestre.getSelectedIndex() + 1;
        LocalDate inicio = LocalDate.of(anio, (trimestre - 1) * 3 + 1, 1);
        LocalDate fin = inicio.plusMonths(3);

        Map<LocalDate, BigDecimal[]> importes = new LinkedHashMap<>();
        String sql = "SELECT fecha, efectivo, tarjeta FROM importes_diarios WHERE fecha >= ? AND fecha < ? ORDER BY fecha";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, inicio);
            statement.setObject(2, fin);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    importes.put(rs.getObject("fecha", LocalDate.class),
                            new BigDecimal[]{rs.getBigDecimal("efectivo"), rs.getBigDecimal("tarjeta")});
                }
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron leer los importes", e.getMessage());
            return;
        }

        new File(DIRECTORIO_INFORMES).mkdirs();
        JFileChooser selector = new JFileChooser(DIRECTORIO_INFORMES);
        selector.setFileFilter(new FileNameExtensionFilter("Libro de Excel (*.xlsx)", "xlsx"));
        selector.setSelectedFile(new File(DIRECTORIO_INFORMES, "Resumen_" + trimestre + "T_" + anio + ".xlsx"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".xlsx");
        }
        if (destino.exists() && JOptionPane.showConfirmDialog(this, "El archivo ya existe. ¿Desea sobrescribirlo?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            escribirExcel(destino, anio, trimestre, inicio, fin, importes);
        } catch (IOException e) {
            mostrarError("No se pudo generar el Excel", e.getMessage());
            return;
        }

        int abrir = JOptionPane.showConfirmDialog(this, "Informe generado en:\n" + destino.getAbsolutePath()
                + "\n\n¿Desea abrirlo ahora?", "Informe trimestral", JOptionPane.YES_NO_OPTION);
        if (abrir == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().open(destino);
            } catch (IOException e) {
                mostrarError("No se pudo abrir el archivo", e.getMessage());
            }
        }
    }

    private static void escribirExcel(File destino, int anio, int trimestre, LocalDate inicio, LocalDate fin,
            Map<LocalDate, BigDecimal[]> importes) throws IOException {
        try (XSSFWorkbook libro = new XSSFWorkbook(); FileOutputStream salida = new FileOutputStream(destino)) {
            Sheet hoja = libro.createSheet(trimestre + "T " + anio);

            org.apache.poi.ss.usermodel.Font negrita = libro.createFont();
            negrita.setBold(true);
            org.apache.poi.ss.usermodel.Font titulo = libro.createFont();
            titulo.setBold(true);
            titulo.setFontHeightInPoints((short) 14);

            CellStyle estiloTitulo = libro.createCellStyle();
            estiloTitulo.setFont(titulo);

            CellStyle estiloCabecera = libro.createCellStyle();
            estiloCabecera.setFont(negrita);
            estiloCabecera.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            estiloCabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            estiloCabecera.setBorderBottom(BorderStyle.THIN);

            short formatoMoneda = libro.createDataFormat().getFormat("#,##0.00 \"€\"");
            CellStyle estiloFecha = libro.createCellStyle();
            estiloFecha.setDataFormat(libro.createDataFormat().getFormat("dd/mm/yyyy"));
            CellStyle estiloMoneda = libro.createCellStyle();
            estiloMoneda.setDataFormat(formatoMoneda);
            CellStyle estiloEditable = libro.createCellStyle();
            estiloEditable.setDataFormat(formatoMoneda);
            estiloEditable.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            estiloEditable.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle estiloTotal = libro.createCellStyle();
            estiloTotal.setDataFormat(formatoMoneda);
            estiloTotal.setFont(negrita);
            estiloTotal.setBorderTop(BorderStyle.THIN);
            CellStyle estiloTotalTexto = libro.createCellStyle();
            estiloTotalTexto.setFont(negrita);
            estiloTotalTexto.setBorderTop(BorderStyle.THIN);

            Row filaTitulo = hoja.createRow(0);
            Cell celdaTitulo = filaTitulo.createCell(0);
            celdaTitulo.setCellValue("Resumen " + trimestre + "º trimestre " + anio + " - Efectivo y tarjeta por días");
            celdaTitulo.setCellStyle(estiloTitulo);

            String[] cabeceras = {"Fecha", "Día", "Efectivo", "Tarjeta (TPV)", "Total",
                "Tarjeta (banco)", "Diferencia tarjeta", "Verificado", "Observaciones"};
            int filaCabecera = 2;
            Row cabecera = hoja.createRow(filaCabecera);
            for (int i = 0; i < cabeceras.length; i++) {
                Cell celda = cabecera.createCell(i);
                celda.setCellValue(cabeceras[i]);
                celda.setCellStyle(estiloCabecera);
            }

            int fila = filaCabecera + 1;
            for (LocalDate dia = inicio; dia.isBefore(fin); dia = dia.plusDays(1)) {
                Row row = hoja.createRow(fila);
                int excelFila = fila + 1;

                Cell fecha = row.createCell(0);
                fecha.setCellValue(dia);
                fecha.setCellStyle(estiloFecha);
                row.createCell(1).setCellValue(dia.getDayOfWeek().getDisplayName(TextStyle.FULL, ES));

                BigDecimal[] valores = importes.get(dia);
                Cell efectivo = row.createCell(2);
                Cell tarjeta = row.createCell(3);
                if (valores != null) {
                    efectivo.setCellValue(valores[0].doubleValue());
                    tarjeta.setCellValue(valores[1].doubleValue());
                }
                efectivo.setCellStyle(estiloMoneda);
                tarjeta.setCellStyle(estiloMoneda);

                Cell total = row.createCell(4);
                total.setCellFormula("C" + excelFila + "+D" + excelFila);
                total.setCellStyle(estiloMoneda);

                row.createCell(5).setCellStyle(estiloEditable);

                Cell diferencia = row.createCell(6);
                diferencia.setCellFormula("IF(F" + excelFila + "=\"\",\"\",F" + excelFila + "-D" + excelFila + ")");
                diferencia.setCellStyle(estiloMoneda);
                fila++;
            }

            int primera = filaCabecera + 2;
            int ultima = fila;
            Row filaTotal = hoja.createRow(fila);
            Cell etiqueta = filaTotal.createCell(0);
            etiqueta.setCellValue("TOTAL TRIMESTRE");
            etiqueta.setCellStyle(estiloTotalTexto);
            filaTotal.createCell(1).setCellStyle(estiloTotalTexto);
            for (int col = 2; col <= 6; col++) {
                String letra = String.valueOf((char) ('A' + col));
                Cell celda = filaTotal.createCell(col);
                celda.setCellFormula("SUM(" + letra + primera + ":" + letra + ultima + ")");
                celda.setCellStyle(estiloTotal);
            }

            hoja.createFreezePane(0, filaCabecera + 1);
            hoja.setAutoFilter(new CellRangeAddress(filaCabecera, ultima - 1, 0, cabeceras.length - 1));
            int[] anchos = {12, 12, 14, 15, 14, 16, 18, 12, 40};
            for (int i = 0; i < anchos.length; i++) {
                hoja.setColumnWidth(i, anchos[i] * 256);
            }
            libro.setForceFormulaRecalculation(true);
            libro.write(salida);
        }
    }

    private static BigDecimal leerImporte(String texto) {
        String limpio = texto.trim().replace("€", "").replace(" ", "");
        if (limpio.isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }
        if (limpio.contains(",")) {
            limpio = limpio.replace(".", "").replace(",", ".");
        }
        BigDecimal valor = new BigDecimal(limpio).setScale(2, RoundingMode.HALF_UP);
        if (valor.signum() < 0) {
            throw new NumberFormatException("Importe negativo");
        }
        return valor;
    }

    private static String formatear(BigDecimal valor) {
        BigDecimal v = valor == null ? BigDecimal.ZERO : valor;
        return v.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }

    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}
