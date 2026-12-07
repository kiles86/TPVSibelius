package com.mycompany.tpvbar;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class AjustesEmpresaDialog extends JDialog {
    private static final Map<String, String> ETIQUETAS = new LinkedHashMap<>();

    static {
        ETIQUETAS.put("EMPRESA_NOMBRE", "Nombre comercial");
        ETIQUETAS.put("EMPRESA_NIF", "NIF/CIF");
        ETIQUETAS.put("EMPRESA_DIRECCION", "Dirección");
        ETIQUETAS.put("EMPRESA_CP_CIUDAD", "Código postal y ciudad");
        ETIQUETAS.put("EMPRESA_TELEFONO", "Teléfono");
        ETIQUETAS.put("EMPRESA_EMAIL", "Email");
        ETIQUETAS.put("DIRECTORIO_FACTURAS", "Carpeta de facturas");
        ETIQUETAS.put("LOGO_PATH", "Logo (PNG/JPG)");
    }

    private final Connection connection;
    private final Map<String, JTextField> campos = new LinkedHashMap<>();

    public AjustesEmpresaDialog(Window owner, Connection connection) {
        super(owner, "Ajustes de empresa y facturación", Dialog.ModalityType.APPLICATION_MODAL);
        this.connection = connection;
        construirInterfaz();
        cargarAjustes();
    }

    private void construirInterfaz() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 6, 6, 6);
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;

        for (Map.Entry<String, String> ajuste : ETIQUETAS.entrySet()) {
            JTextField campo = new JTextField(32);
            campos.put(ajuste.getKey(), campo);
            constraints.gridx = 0;
            constraints.weightx = 0;
            constraints.fill = GridBagConstraints.NONE;
            formulario.add(new JLabel(ajuste.getValue() + ":"), constraints);

            constraints.gridx = 1;
            constraints.weightx = 1;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            formulario.add(campo, constraints);

            if ("DIRECTORIO_FACTURAS".equals(ajuste.getKey()) || "LOGO_PATH".equals(ajuste.getKey())) {
                JButton examinar = new JButton("Examinar...");
                examinar.addActionListener(event -> elegirRuta(ajuste.getKey(), campo));
                constraints.gridx = 2;
                constraints.weightx = 0;
                constraints.fill = GridBagConstraints.NONE;
                formulario.add(examinar, constraints);
            }
            constraints.gridy++;
        }

        JLabel nota = new JLabel("Los cambios se guardan en la tabla valores y se aplican a las próximas facturas.");
        constraints.gridx = 0;
        constraints.gridwidth = 3;
        constraints.weightx = 1;
        formulario.add(nota, constraints);

        JButton guardar = new JButton("Guardar ajustes");
        guardar.addActionListener(event -> guardarAjustes());
        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(event -> dispose());
        JPanel acciones = new JPanel();
        acciones.add(guardar);
        acciones.add(cerrar);

        setLayout(new BorderLayout());
        add(new JScrollPane(formulario), BorderLayout.CENTER);
        add(acciones, BorderLayout.SOUTH);
        setSize(760, 470);
        setLocationRelativeTo(getOwner());
    }

    private void elegirRuta(String clave, JTextField campo) {
        JFileChooser selector = new JFileChooser(campo.getText().isBlank() ? null : campo.getText());
        boolean carpeta = "DIRECTORIO_FACTURAS".equals(clave);
        selector.setFileSelectionMode(carpeta ? JFileChooser.DIRECTORIES_ONLY : JFileChooser.FILES_ONLY);
        if (!carpeta) {
            selector.setFileFilter(new FileNameExtensionFilter("Imágenes PNG y JPG", "png", "jpg", "jpeg"));
        }
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            campo.setText(selector.getSelectedFile().getAbsolutePath());
        }
    }

    private void cargarAjustes() {
        String placeholders = String.join(",", java.util.Collections.nCopies(ETIQUETAS.size(), "?"));
        String sql = "SELECT estado, valorchar FROM valores WHERE estado IN (" + placeholders + ")";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int indice = 1;
            for (String clave : ETIQUETAS.keySet()) {
                statement.setString(indice++, clave);
            }
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                        String clave = results.getString("estado");
                        JTextField campo = campos.get(clave);
                    if (campo != null) {
                        String valor = results.getString("valorchar");
                            if ("DIRECTORIO_FACTURAS".equals(clave) && (valor == null || valor.isBlank())) {
                                valor = new File(System.getProperty("user.home"), "Facturas").getAbsolutePath();
                            }
                        campo.setText(valor == null ? "" : valor);
                    }
                }
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los ajustes", e.getMessage());
        }
    }

    private void guardarAjustes() {
        if (campos.get("EMPRESA_NOMBRE").getText().isBlank()
                || campos.get("EMPRESA_NIF").getText().isBlank()) {
            mostrarError("Datos incompletos", "El nombre comercial y el NIF/CIF son obligatorios.");
            return;
        }

        boolean autoCommitOriginal;
        try {
            autoCommitOriginal = connection.getAutoCommit();
            connection.setAutoCommit(false);
            String sql = "INSERT INTO valores (estado, valorchar) VALUES (?, ?) "
                    + "ON DUPLICATE KEY UPDATE valorchar = VALUES(valorchar)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (Map.Entry<String, JTextField> campo : campos.entrySet()) {
                    statement.setString(1, campo.getKey());
                    statement.setString(2, campo.getValue().getText().trim());
                    statement.addBatch();
                }
                statement.executeBatch();
            }
            connection.commit();
            connection.setAutoCommit(autoCommitOriginal);
            JOptionPane.showMessageDialog(this, "Los ajustes se guardaron correctamente.",
                    "Ajustes guardados", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            try {
                connection.rollback();
                connection.setAutoCommit(true);
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            mostrarError("No se pudieron guardar los ajustes", e.getMessage());
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}
