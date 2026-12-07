package com.mycompany.tpvbar;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

public final class FacturacionDialog extends JDialog {
    private final FacturacionService service;
    private final DefaultTableModel ticketsModel = new DefaultTableModel(
            new Object[]{"Facturar", "ID ticket", "Nº OF impreso", "Fecha", "Importe", "Pago", "Facturado", "Ticket"}, 0) {
        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 0, 6 -> Boolean.class;
                case 1, 2 -> Integer.class;
                default -> Object.class;
            };
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            if (column != 0) {
                return false;
            }
            FacturacionService.TicketInfo ticket = (FacturacionService.TicketInfo) getValueAt(row, 7);
            return !ticket.facturado();
        }
    };
    private final DefaultTableModel clientesModel = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "NIF", "Ciudad", "Teléfono", "Email"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel facturasModel = new DefaultTableModel(
            new Object[]{"ID", "Número", "Fecha", "Cliente", "Total", "Factura"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tablaTickets = new JTable(ticketsModel);
    private final JTable tablaClientes = new JTable(clientesModel);
    private final JTable tablaFacturas = new JTable(facturasModel);
    private final JTextField filtroTicket = new JTextField(12);
    private final JComboBox<FacturacionService.ClienteInfo> clienteFactura = new JComboBox<>();
    private final Set<Integer> ticketsMarcados = new LinkedHashSet<>();
    private final JLabel lblMarcados = new JLabel();

    public FacturacionDialog(Window owner, java.sql.Connection connection) {
        super(owner, "Facturación y clientes", Dialog.ModalityType.APPLICATION_MODAL);
        service = new FacturacionService(connection);
        construirInterfaz();
        recargarTodo();
    }

    private void construirInterfaz() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        JTabbedPane pestañas = new JTabbedPane();
        pestañas.addTab("Tickets cobrados", crearPanelTickets());
        pestañas.addTab("Clientes", crearPanelClientes());
        pestañas.addTab("Facturas emitidas", crearPanelFacturas());
        add(pestañas, BorderLayout.CENTER);

        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(event -> dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(cerrar);
        add(pie, BorderLayout.SOUTH);

        setSize(980, 650);
        setLocationRelativeTo(getOwner());
    }

    private JPanel crearPanelTickets() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));

        JButton buscar = new JButton("Buscar ID");
        buscar.addActionListener(event -> cargarTickets());
        filtroTicket.addActionListener(event -> cargarTickets());
        JButton verTodos = new JButton("Ver todos");
        verTodos.addActionListener(event -> {
            filtroTicket.setText("");
            cargarTickets();
        });
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busqueda.add(new JLabel("ID ticket o Nº OF impreso:"));
        busqueda.add(filtroTicket);
        busqueda.add(buscar);
        busqueda.add(verTodos);
        JButton desmarcar = new JButton("Desmarcar todos");
        desmarcar.addActionListener(event -> {
            ticketsMarcados.clear();
            for (int row = 0; row < ticketsModel.getRowCount(); row++) {
                ticketsModel.setValueAt(false, row, 0);
            }
            actualizarMarcados();
        });
        busqueda.add(desmarcar);
        busqueda.add(lblMarcados);
        panel.add(busqueda, BorderLayout.NORTH);

        ticketsModel.addTableModelListener(event -> {
            if (event.getType() != TableModelEvent.UPDATE || event.getColumn() != 0) {
                return;
            }
            for (int row = event.getFirstRow(); row <= event.getLastRow() && row < ticketsModel.getRowCount(); row++) {
                FacturacionService.TicketInfo ticket = (FacturacionService.TicketInfo) ticketsModel.getValueAt(row, 7);
                if (Boolean.TRUE.equals(ticketsModel.getValueAt(row, 0))) {
                    ticketsMarcados.add(ticket.id());
                } else {
                    ticketsMarcados.remove(ticket.id());
                }
            }
            actualizarMarcados();
        });
        actualizarMarcados();

        tablaTickets.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaTickets.setRowHeight(28);
        tablaTickets.getColumnModel().getColumn(7).setMinWidth(0);
        tablaTickets.getColumnModel().getColumn(7).setMaxWidth(0);
        tablaTickets.getColumnModel().getColumn(7).setPreferredWidth(0);
        tablaTickets.getColumnModel().getColumn(0).setPreferredWidth(65);
        tablaTickets.getColumnModel().getColumn(1).setPreferredWidth(80);
        tablaTickets.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaTickets.getColumnModel().getColumn(6).setPreferredWidth(85);
        panel.add(new JScrollPane(tablaTickets), BorderLayout.CENTER);

        JButton seleccionarPendientes = new JButton("Seleccionar no facturados");
        seleccionarPendientes.addActionListener(event -> seleccionarTicketsPendientes());
        JButton gestionarClientes = new JButton("Nuevo / gestionar cliente");
        gestionarClientes.addActionListener(event -> {
            seleccionarTabClientes();
            mostrarFormularioCliente(null);
        });
        JButton generar = new JButton("Generar factura PDF");
        generar.addActionListener(event -> generarFactura());

        JPanel filaCliente = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaCliente.add(new JLabel("Facturar a:"));
        clienteFactura.setPreferredSize(new java.awt.Dimension(300, 28));
        filaCliente.add(clienteFactura);
        filaCliente.add(gestionarClientes);

        JPanel acciones = new JPanel(new BorderLayout());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(seleccionarPendientes);
        botones.add(generar);
        acciones.add(filaCliente, BorderLayout.CENTER);
        acciones.add(botones, BorderLayout.SOUTH);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelClientes() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaClientes.setRowHeight(28);
        panel.add(new JScrollPane(tablaClientes), BorderLayout.CENTER);

        JButton nuevo = new JButton("Nuevo cliente");
        nuevo.addActionListener(event -> mostrarFormularioCliente(null));
        JButton editar = new JButton("Editar seleccionado");
        editar.addActionListener(event -> editarClienteSeleccionado());
        JButton eliminar = new JButton("Eliminar seleccionado");
        eliminar.addActionListener(event -> eliminarClienteSeleccionado());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(nuevo);
        acciones.add(editar);
        acciones.add(eliminar);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelFacturas() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        tablaFacturas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaFacturas.setRowHeight(28);
        tablaFacturas.getColumnModel().getColumn(5).setMinWidth(0);
        tablaFacturas.getColumnModel().getColumn(5).setMaxWidth(0);
        tablaFacturas.getColumnModel().getColumn(5).setPreferredWidth(0);
        panel.add(new JScrollPane(tablaFacturas), BorderLayout.CENTER);

        JButton regenerar = new JButton("Regenerar PDF seleccionado");
        regenerar.addActionListener(event -> regenerarFactura());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(regenerar);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private void recargarTodo() {
        cargarTickets();
        cargarClientes();
        cargarFacturas();
    }

    private void cargarTickets() {
        String filtro = filtroTicket.getText().trim();
        if (!filtro.isEmpty() && !filtro.matches("\\d+")) {
            mostrarError("ID no válido", "Introduce el ID numérico que aparece en el ticket.");
            return;
        }
        try {
            ticketsModel.setRowCount(0);
            for (FacturacionService.TicketInfo ticket : service.buscarTickets(filtro)) {
                String fecha = ticket.fecha() == null ? "" : ticket.fecha().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                boolean marcado = !ticket.facturado() && ticketsMarcados.contains(ticket.id());
                ticketsModel.addRow(new Object[]{marcado, ticket.id(), ticket.idPedido(), fecha,
                    euros(ticket.importe()), ticket.metodoPago(), ticket.facturado(), ticket});
            }
        } catch (Exception e) {
            mostrarError("Error al buscar tickets", mensajeError(e));
        }
    }

    private void actualizarMarcados() {
        lblMarcados.setText("Tickets marcados: " + ticketsMarcados.size());
    }

    private void seleccionarTicketsPendientes() {
        for (int row = 0; row < ticketsModel.getRowCount(); row++) {
            FacturacionService.TicketInfo ticket = (FacturacionService.TicketInfo) ticketsModel.getValueAt(row, 7);
            if (!ticket.facturado()) {
                ticketsModel.setValueAt(true, row, 0);
            }
        }
    }

    private void cargarClientes() {
        try {
            clientesModel.setRowCount(0);
            FacturacionService.ClienteInfo seleccionado = (FacturacionService.ClienteInfo) clienteFactura.getSelectedItem();
            clienteFactura.removeAllItems();
            for (FacturacionService.ClienteInfo cliente : service.listarClientes()) {
                clientesModel.addRow(new Object[]{cliente.id(), cliente.nombre(), cliente.nif(),
                    cliente.ciudad(), cliente.telefono(), cliente.email()});
                clienteFactura.addItem(cliente);
                if (seleccionado != null && seleccionado.id() == cliente.id()) {
                    clienteFactura.setSelectedItem(cliente);
                }
            }
        } catch (Exception e) {
            mostrarError("Error al cargar clientes", mensajeError(e));
        }
    }

    private void cargarFacturas() {
        try {
            facturasModel.setRowCount(0);
            for (FacturacionService.FacturaInfo factura : service.listarFacturas()) {
                String fecha = factura.fecha() == null ? "" : factura.fecha().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                facturasModel.addRow(new Object[]{factura.id(), factura.numero(), fecha,
                    factura.cliente(), euros(factura.total()), factura});
            }
        } catch (Exception e) {
            mostrarError("Error al cargar facturas", mensajeError(e));
        }
    }

    private void generarFactura() {
        List<Integer> ticketIds = new ArrayList<>(ticketsMarcados);
        FacturacionService.ClienteInfo cliente = (FacturacionService.ClienteInfo) clienteFactura.getSelectedItem();
        if (cliente == null) {
            mostrarError("Falta el cliente", "Guarda o selecciona un cliente antes de facturar.");
            seleccionarTabClientes();
            return;
        }
        try {
            String ruta = service.crearFactura(cliente.id(), ticketIds);
            JOptionPane.showMessageDialog(this, "Factura creada:\n" + ruta,
                    "Factura generada", JOptionPane.INFORMATION_MESSAGE);
            ticketsMarcados.clear();
            actualizarMarcados();
            cargarTickets();
            cargarFacturas();
        } catch (Exception e) {
            mostrarError("No se pudo generar la factura", mensajeError(e));
        }
    }

    private void regenerarFactura() {
        int row = tablaFacturas.getSelectedRow();
        if (row < 0) {
            mostrarError("Sin selección", "Selecciona una factura del historial.");
            return;
        }
        FacturacionService.FacturaInfo factura = (FacturacionService.FacturaInfo) facturasModel.getValueAt(row, 5);
        try {
            String ruta = service.regenerarPdf(factura.id());
            JOptionPane.showMessageDialog(this, "PDF regenerado:\n" + ruta,
                    "Factura regenerada", JOptionPane.INFORMATION_MESSAGE);
            cargarFacturas();
        } catch (Exception e) {
            mostrarError("No se pudo regenerar la factura", mensajeError(e));
        }
    }

    private void editarClienteSeleccionado() {
        int row = tablaClientes.getSelectedRow();
        if (row < 0) {
            mostrarError("Sin selección", "Selecciona un cliente para editar.");
            return;
        }
        int clienteId = (int) clientesModel.getValueAt(row, 0);
        try {
            FacturacionService.ClienteInfo cliente = service.listarClientes().stream()
                    .filter(item -> item.id() == clienteId).findFirst().orElseThrow();
            mostrarFormularioCliente(cliente);
        } catch (Exception e) {
            mostrarError("Error al cargar cliente", mensajeError(e));
        }
    }

    private void mostrarFormularioCliente(FacturacionService.ClienteInfo actual) {
        String[] etiquetas = {"Nombre", "NIF/CIF", "Dirección", "Código postal", "Ciudad", "Provincia", "Teléfono", "Email"};
        String[] valores = actual == null
                ? new String[etiquetas.length]
                : new String[]{actual.nombre(), actual.nif(), actual.direccion(), actual.codigoPostal(),
                    actual.ciudad(), actual.provincia(), actual.telefono(), actual.email()};
        JTextField[] campos = new JTextField[etiquetas.length];
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 6));
        for (int index = 0; index < etiquetas.length; index++) {
            campos[index] = new JTextField(valores[index] == null ? "" : valores[index], 24);
            formulario.add(new JLabel(etiquetas[index] + (index < 2 ? " *:" : ":")));
            formulario.add(campos[index]);
        }
        int resultado = JOptionPane.showConfirmDialog(this, formulario,
                actual == null ? "Nuevo cliente" : "Editar cliente",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resultado != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            FacturacionService.ClienteInfo cliente = new FacturacionService.ClienteInfo(
                    actual == null ? 0 : actual.id(), campos[0].getText().trim(), campos[1].getText().trim(),
                    campos[2].getText().trim(), campos[3].getText().trim(), campos[4].getText().trim(),
                    campos[5].getText().trim(), campos[6].getText().trim(), campos[7].getText().trim());
            service.guardarCliente(cliente);
            cargarClientes();
            if (actual == null) {
                seleccionarUltimoCliente();
            }
        } catch (Exception e) {
            mostrarError("No se pudo guardar el cliente", mensajeError(e));
        }
    }

    private void eliminarClienteSeleccionado() {
        int row = tablaClientes.getSelectedRow();
        if (row < 0) {
            mostrarError("Sin selección", "Selecciona un cliente para eliminar.");
            return;
        }
        int clienteId = (int) clientesModel.getValueAt(row, 0);
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Eliminar el cliente seleccionado?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.eliminarCliente(clienteId);
            cargarClientes();
        } catch (Exception e) {
            mostrarError("No se pudo eliminar", "El cliente puede tener facturas asociadas. " + mensajeError(e));
        }
    }

    private void seleccionarUltimoCliente() {
        if (clienteFactura.getItemCount() > 0) {
            clienteFactura.setSelectedIndex(clienteFactura.getItemCount() - 1);
        }
    }

    private void seleccionarTabClientes() {
        JTabbedPane tabs = (JTabbedPane) getContentPane().getComponent(0);
        tabs.setSelectedIndex(1);
    }

    private String mensajeError(Exception e) {
        String mensaje = e.getMessage();
        if (mensaje != null && (mensaje.contains("doesn't exist") || mensaje.contains("Unknown column"))) {
            return "Falta preparar la base de datos. Ejecuta database/facturacion.sql y vuelve a intentarlo.\n" + mensaje;
        }
        return mensaje == null ? e.getClass().getSimpleName() : mensaje;
    }

    private String euros(BigDecimal amount) {
        return amount == null ? "0,00 €" : String.format("%.2f €", amount);
    }

    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}