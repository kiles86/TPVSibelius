package com.mycompany.tpvbar;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FacturacionService {
    private static final BigDecimal DIVISOR_IVA = new BigDecimal("1.10");
    private final Connection connection;

    public FacturacionService(Connection connection) {
        this.connection = connection;
    }

    public List<TicketInfo> buscarTickets(String idTicket) throws SQLException {
        String filtro = idTicket == null ? "" : idTicket.trim();
        String sql = "SELECT idticket, idpedido, fecha, importe, metodopago, facturado FROM tickets";
        if (!filtro.isEmpty()) {
            sql += " WHERE idticket = ? OR idpedido = ?";
        }
        sql += " ORDER BY idticket DESC";

        List<TicketInfo> tickets = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (!filtro.isEmpty()) {
                int id = Integer.parseInt(filtro);
                statement.setInt(1, id);
                statement.setInt(2, id);
            }
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    Timestamp fecha = results.getTimestamp("fecha");
                    tickets.add(new TicketInfo(
                            results.getInt("idticket"),
                            results.getInt("idpedido"),
                            fecha == null ? null : fecha.toLocalDateTime(),
                            results.getBigDecimal("importe"),
                            results.getString("metodopago"),
                            results.getBoolean("facturado")));
                }
            }
        }
        return tickets;
    }

    public List<ClienteInfo> listarClientes() throws SQLException {
        String sql = "SELECT idcliente, nombre, nif, direccion, codigopostal, ciudad, provincia, telefono, email "
                + "FROM clientes ORDER BY nombre";
        List<ClienteInfo> clientes = new ArrayList<>();
        try (Statement statement = connection.createStatement();
                ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                clientes.add(leerCliente(results));
            }
        }
        return clientes;
    }

    public void guardarCliente(ClienteInfo cliente) throws SQLException {
        if (cliente.nombre().isBlank() || cliente.nif().isBlank()) {
            throw new IllegalArgumentException("Nombre y NIF son obligatorios.");
        }

        if (cliente.id() == 0) {
            String sql = "INSERT INTO clientes (nombre, nif, direccion, codigopostal, ciudad, provincia, telefono, email) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                asignarDatosCliente(statement, cliente, 1);
                statement.executeUpdate();
            }
        } else {
            String sql = "UPDATE clientes SET nombre=?, nif=?, direccion=?, codigopostal=?, ciudad=?, provincia=?, "
                    + "telefono=?, email=? WHERE idcliente=?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                asignarDatosCliente(statement, cliente, 1);
                statement.setInt(9, cliente.id());
                statement.executeUpdate();
            }
        }
    }

    public void eliminarCliente(int clienteId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM clientes WHERE idcliente = ?")) {
            statement.setInt(1, clienteId);
            statement.executeUpdate();
        }
    }

    public List<FacturaInfo> listarFacturas() throws SQLException {
        String sql = "SELECT idfactura, numerofactura, fecha, cliente_nombre, total, rutapdf "
                + "FROM facturas ORDER BY idfactura DESC";
        List<FacturaInfo> facturas = new ArrayList<>();
        try (Statement statement = connection.createStatement();
                ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                Timestamp fecha = results.getTimestamp("fecha");
                facturas.add(new FacturaInfo(
                        results.getInt("idfactura"),
                        results.getString("numerofactura"),
                        fecha == null ? null : fecha.toLocalDateTime(),
                        results.getString("cliente_nombre"),
                        results.getBigDecimal("total"),
                        results.getString("rutapdf")));
            }
        }
        return facturas;
    }

    public String crearFactura(int clienteId, List<Integer> ticketIds) throws Exception {
        List<Integer> ids = new ArrayList<>(new LinkedHashSet<>(ticketIds));
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un ticket.");
        }

        boolean autoCommitOriginal = connection.getAutoCommit();
        Path pdfCreado = null;
        try {
            connection.setAutoCommit(false);
            ClienteInfo cliente = obtenerCliente(clienteId);
            List<TicketInfo> tickets = new ArrayList<>();
            BigDecimal base = BigDecimal.ZERO;
            BigDecimal iva = BigDecimal.ZERO;
            BigDecimal total = BigDecimal.ZERO;

            for (int ticketId : ids) {
                TicketInfo ticket = obtenerTicketParaFactura(ticketId);
                if (ticket.facturado()) {
                    throw new IllegalArgumentException("El ticket " + ticketId + " ya está facturado.");
                }
                tickets.add(ticket);
                BigDecimal baseTicket = ticket.importe().divide(DIVISOR_IVA, 2, RoundingMode.HALF_UP);
                base = base.add(baseTicket);
                iva = iva.add(ticket.importe().subtract(baseTicket));
                total = total.add(ticket.importe());
            }

            String numeroTemporal = "PENDIENTE-" + UUID.randomUUID();
            int facturaId = insertarFacturaTemporal(numeroTemporal, cliente, base, iva, total);
            String numeroFactura = String.format("FACT-%d-%06d", LocalDate.now().getYear(), facturaId);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE facturas SET numerofactura = ? WHERE idfactura = ?")) {
                statement.setString(1, numeroFactura);
                statement.setInt(2, facturaId);
                statement.executeUpdate();
            }

            for (int ticketId : ids) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO detallefactura (idfactura, idticket) VALUES (?, ?)")) {
                    statement.setInt(1, facturaId);
                    statement.setInt(2, ticketId);
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE tickets SET facturado = TRUE, idfactura = ? WHERE idticket = ? AND facturado = FALSE")) {
                    statement.setInt(1, facturaId);
                    statement.setInt(2, ticketId);
                    if (statement.executeUpdate() != 1) {
                        throw new IllegalStateException("No se pudo reservar el ticket " + ticketId + ".");
                    }
                }
            }

            FacturaInfo factura = new FacturaInfo(facturaId, numeroFactura, LocalDateTime.now(),
                    cliente.nombre(), total, null);
            pdfCreado = generarPdf(factura, cliente, tickets, base, iva, total, null);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE facturas SET rutapdf = ? WHERE idfactura = ?")) {
                statement.setString(1, pdfCreado.toString());
                statement.setInt(2, facturaId);
                statement.executeUpdate();
            }

            connection.commit();
            return pdfCreado.toString();
        } catch (Exception e) {
            connection.rollback();
            if (pdfCreado != null) {
                Files.deleteIfExists(pdfCreado);
            }
            throw e;
        } finally {
            connection.setAutoCommit(autoCommitOriginal);
        }
    }

    public String regenerarPdf(int facturaId) throws Exception {
        FacturaInfo factura;
        ClienteInfo cliente;
        BigDecimal base;
        BigDecimal iva;
        BigDecimal total;
        String sql = "SELECT idfactura, numerofactura, fecha, idcliente, cliente_nombre, cliente_nif, "
                + "cliente_direccion, cliente_codigopostal, cliente_ciudad, cliente_provincia, cliente_telefono, "
                + "cliente_email, totalbase, totaliva, total, rutapdf FROM facturas WHERE idfactura = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, facturaId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("No existe la factura seleccionada.");
                }
                Timestamp fecha = results.getTimestamp("fecha");
                factura = new FacturaInfo(results.getInt("idfactura"), results.getString("numerofactura"),
                        fecha == null ? null : fecha.toLocalDateTime(), results.getString("cliente_nombre"),
                        results.getBigDecimal("total"), results.getString("rutapdf"));
                cliente = new ClienteInfo(results.getInt("idcliente"), results.getString("cliente_nombre"),
                        results.getString("cliente_nif"), results.getString("cliente_direccion"),
                        results.getString("cliente_codigopostal"), results.getString("cliente_ciudad"),
                        results.getString("cliente_provincia"), results.getString("cliente_telefono"),
                        results.getString("cliente_email"));
                base = results.getBigDecimal("totalbase");
                iva = results.getBigDecimal("totaliva");
                total = results.getBigDecimal("total");
            }
        }

        List<TicketInfo> tickets = listarTicketsDeFactura(facturaId);
        Path pdf = generarPdf(factura, cliente, tickets, base, iva, total, factura.rutaPdf());
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE facturas SET rutapdf = ? WHERE idfactura = ?")) {
            statement.setString(1, pdf.toString());
            statement.setInt(2, facturaId);
            statement.executeUpdate();
        }
        return pdf.toString();
    }

    private ClienteInfo obtenerCliente(int clienteId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT idcliente, nombre, nif, direccion, codigopostal, ciudad, provincia, telefono, email "
                        + "FROM clientes WHERE idcliente = ?")) {
            statement.setInt(1, clienteId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("El cliente seleccionado ya no existe.");
                }
                return leerCliente(results);
            }
        }
    }

    private TicketInfo obtenerTicketParaFactura(int ticketId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "SELECT idticket, idpedido, fecha, importe, metodopago, facturado FROM tickets WHERE idticket = ? FOR UPDATE")) {
            statement.setInt(1, ticketId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("No existe el ticket " + ticketId + ".");
                }
                Timestamp fecha = results.getTimestamp("fecha");
                return new TicketInfo(results.getInt("idticket"), results.getInt("idpedido"),
                        fecha == null ? null : fecha.toLocalDateTime(),
                        results.getBigDecimal("importe"), results.getString("metodopago"),
                        results.getBoolean("facturado"));
            }
        }
    }

    private int insertarFacturaTemporal(String numeroTemporal, ClienteInfo cliente,
            BigDecimal base, BigDecimal iva, BigDecimal total) throws SQLException {
        String sql = "INSERT INTO facturas (numerofactura, idcliente, fecha, totalbase, totaliva, total, rutapdf, "
                + "cliente_nombre, cliente_nif, cliente_direccion, cliente_codigopostal, cliente_ciudad, "
                + "cliente_provincia, cliente_telefono, cliente_email) VALUES (?, ?, NOW(), ?, ?, ?, '', ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, numeroTemporal);
            statement.setInt(2, cliente.id());
            statement.setBigDecimal(3, base);
            statement.setBigDecimal(4, iva);
            statement.setBigDecimal(5, total);
            asignarSnapshotCliente(statement, cliente, 6);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("La base de datos no devolvió el ID de la factura.");
                }
                return keys.getInt(1);
            }
        }
    }

    private List<TicketInfo> listarTicketsDeFactura(int facturaId) throws SQLException {
        String sql = "SELECT t.idticket, t.idpedido, t.fecha, t.importe, t.metodopago, t.facturado "
                + "FROM detallefactura d JOIN tickets t ON t.idticket = d.idticket "
                + "WHERE d.idfactura = ? ORDER BY t.idticket";
        List<TicketInfo> tickets = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, facturaId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    Timestamp fecha = results.getTimestamp("fecha");
                    tickets.add(new TicketInfo(results.getInt("idticket"), results.getInt("idpedido"),
                            fecha == null ? null : fecha.toLocalDateTime(),
                            results.getBigDecimal("importe"), results.getString("metodopago"),
                            results.getBoolean("facturado")));
                }
            }
        }
        return tickets;
    }

    private Path generarPdf(FacturaInfo factura, ClienteInfo cliente, List<TicketInfo> tickets,
            BigDecimal base, BigDecimal iva, BigDecimal total, String rutaExistente) throws Exception {
        Map<String, String> ajustes = cargarAjustesEmpresa();
        String directorioConfigurado = valorAjuste(ajustes, "DIRECTORIO_FACTURAS",
            Path.of(System.getProperty("user.home"), "Facturas").toString());
        Path directorio = Path.of(directorioConfigurado);
        Files.createDirectories(directorio);
        String nombreSeguro = cliente.nombre().replaceAll("[^a-zA-Z0-9_-]", "_");
        Path destino = rutaExistente == null || rutaExistente.isBlank()
                ? directorio.resolve(factura.numero() + "-" + nombreSeguro + ".pdf")
                : Path.of(rutaExistente);
        if (destino.getParent() != null) {
            Files.createDirectories(destino.getParent());
        }

        Document document = new Document(PageSize.A4, 40, 40, 42, 42);
        try (FileOutputStream output = new FileOutputStream(destino.toFile())) {
            PdfWriter.getInstance(document, output);
            document.open();
            Font title = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Font heading = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
            Font body = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);
            Font tableHead = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE);

            PdfPTable cabecera = new PdfPTable(new float[]{1, 2.4f});
            cabecera.setWidthPercentage(100);
            PdfPCell celdaLogo = new PdfPCell();
            celdaLogo.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
                com.itextpdf.text.Image logo = cargarLogo(ajustes);
                if (logo != null) {
                logo.scaleToFit(125, 68);
                logo.setAlignment(Element.ALIGN_LEFT);
                celdaLogo.addElement(logo);
            }
            cabecera.addCell(celdaLogo);

            PdfPCell celdaEmisor = new PdfPCell();
            celdaEmisor.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            Paragraph emisor = new Paragraph();
            emisor.add(new com.itextpdf.text.Chunk(valorAjuste(ajustes, "EMPRESA_NOMBRE", "BAR CAFETERIA SIBELIUS") + "\n", heading));
            emisor.add(new com.itextpdf.text.Chunk(valorAjuste(ajustes, "EMPRESA_DIRECCION", "Plaza de la Libertad, 1") + "\n", body));
            emisor.add(new com.itextpdf.text.Chunk(valorAjuste(ajustes, "EMPRESA_CP_CIUDAD", "03160 Almoradi (Alicante)") + "\n", body));
            emisor.add(new com.itextpdf.text.Chunk("CIF: " + valorAjuste(ajustes, "EMPRESA_NIF", "E22439384") + "\n", body));
            agregarSiExiste(emisor, ajustes.get("EMPRESA_TELEFONO"), body);
            agregarSiExiste(emisor, ajustes.get("EMPRESA_EMAIL"), body);
            emisor.setAlignment(Element.ALIGN_RIGHT);
            celdaEmisor.addElement(emisor);
            cabecera.addCell(celdaEmisor);
            document.add(cabecera);
            document.add(new Paragraph(" "));

            Paragraph titulo = new Paragraph("FACTURA", title);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(8);
            document.add(titulo);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Número: " + factura.numero(), heading));
            LocalDateTime fecha = factura.fecha() == null ? LocalDateTime.now() : factura.fecha();
            document.add(new Paragraph("Fecha: " + fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), body));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("CLIENTE", heading));
            document.add(new Paragraph(cliente.nombre(), body));
            document.add(new Paragraph("NIF: " + cliente.nif(), body));
            document.add(new Paragraph(cliente.direccion(), body));
            document.add(new Paragraph(cliente.codigoPostal() + " " + cliente.ciudad()
                    + (cliente.provincia().isBlank() ? "" : " (" + cliente.provincia() + ")"), body));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{1, 2, 2, 1, 1, 1.4f});
            table.setWidthPercentage(100);
            for (String label : new String[]{"Ticket", "Fecha", "Concepto", "Base", "IVA 10%", "Total"}) {
                PdfPCell cell = new PdfPCell(new Phrase(label, tableHead));
                cell.setBackgroundColor(new BaseColor(48, 81, 92));
                cell.setBorderColor(new BaseColor(190, 91, 25));
                cell.setPadding(6);
                table.addCell(cell);
            }
                boolean filaAlterna = false;
            for (TicketInfo ticket : tickets) {
                BigDecimal ticketBase = ticket.importe().divide(DIVISOR_IVA, 2, RoundingMode.HALF_UP);
                BigDecimal ticketIva = ticket.importe().subtract(ticketBase);
                String fechaTicket = ticket.fecha() == null ? "" : ticket.fecha().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                String[] celdas = {
                    ticket.id() + " / " + ticket.idPedido(),
                    fechaTicket,
                    "Venta de TPV (" + (ticket.metodoPago() == null ? "" : ticket.metodoPago()) + ")",
                    euros(ticketBase),
                    euros(ticketIva),
                    euros(ticket.importe())
                };
                BaseColor fondoFila = filaAlterna ? new BaseColor(242, 245, 247) : BaseColor.WHITE;
                for (String valor : celdas) {
                    PdfPCell celda = new PdfPCell(new Phrase(valor, body));
                    celda.setBackgroundColor(fondoFila);
                    celda.setBorderColor(new BaseColor(211, 219, 224));
                    celda.setPadding(6);
                    table.addCell(celda);
                }
                filaAlterna = !filaAlterna;
            }
            document.add(table);
            document.add(new Paragraph(" "));
                PdfPTable totales = new PdfPTable(new float[]{2, 1});
                totales.setWidthPercentage(42);
                totales.setHorizontalAlignment(Element.ALIGN_RIGHT);
                agregarFilaTotal(totales, "Base imponible", euros(base), body, BaseColor.WHITE,
                    new BaseColor(211, 219, 224));
                agregarFilaTotal(totales, "IVA (10%)", euros(iva), body, BaseColor.WHITE,
                    new BaseColor(211, 219, 224));
                Font totalDestacado = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.WHITE);
                agregarFilaTotal(totales, "TOTAL", euros(total), totalDestacado,
                    new BaseColor(190, 91, 25), new BaseColor(190, 91, 25));
                document.add(totales);
            document.close();
        } catch (Exception e) {
            if (document.isOpen()) {
                document.close();
            }
            Files.deleteIfExists(destino);
            throw e;
        }
        return destino;
    }

    private void agregarFilaTotal(PdfPTable tabla, String etiqueta, String valor,
            Font fuente, BaseColor fondo, BaseColor borde) {
        for (String contenido : new String[]{etiqueta, valor}) {
            PdfPCell celda = new PdfPCell(new Phrase(contenido, fuente));
            celda.setBackgroundColor(fondo);
            celda.setBorderColor(borde);
            celda.setPadding(6);
            tabla.addCell(celda);
        }
    }

    private Map<String, String> cargarAjustesEmpresa() throws SQLException {
        String[] claves = {"EMPRESA_NOMBRE", "EMPRESA_NIF", "EMPRESA_DIRECCION", "EMPRESA_CP_CIUDAD",
            "EMPRESA_TELEFONO", "EMPRESA_EMAIL", "DIRECTORIO_FACTURAS", "LOGO_PATH"};
        String placeholders = String.join(",", java.util.Collections.nCopies(claves.length, "?"));
        Map<String, String> ajustes = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT estado, valorchar FROM valores WHERE estado IN (" + placeholders + ")")) {
            for (int index = 0; index < claves.length; index++) {
                statement.setString(index + 1, claves[index]);
            }
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    ajustes.put(results.getString("estado"), results.getString("valorchar"));
                }
            }
        }
        return ajustes;
    }

    private com.itextpdf.text.Image cargarLogo(Map<String, String> ajustes) {
        String ruta = ajustes.get("LOGO_PATH");
        if (ruta != null && !ruta.isBlank()) {
            try {
                Path archivo = Path.of(ruta.trim());
                if (Files.isRegularFile(archivo)) {
                    return com.itextpdf.text.Image.getInstance(archivo.toAbsolutePath().toString());
                }
            } catch (Exception e) {
                System.err.println("No se pudo cargar el logo configurado: " + e.getMessage());
            }
        }
        try {
            java.net.URL recurso = FacturacionService.class.getResource(
                    "/com/mycompany/tpvbar/imagenes/logo.png");
            return recurso == null ? null : com.itextpdf.text.Image.getInstance(recurso);
        } catch (Exception e) {
            System.err.println("No se pudo cargar el logo incluido: " + e.getMessage());
            return null;
        }
    }

    private String valorAjuste(Map<String, String> ajustes, String clave, String defecto) {
        String valor = ajustes.get(clave);
        return valor == null || valor.isBlank() ? defecto : valor.trim();
    }

    private void agregarSiExiste(Paragraph paragraph, String valor, Font fuente) {
        if (valor != null && !valor.isBlank()) {
            paragraph.add(new com.itextpdf.text.Chunk(valor.trim() + "\n", fuente));
        }
    }

    private ClienteInfo leerCliente(ResultSet results) throws SQLException {
        return new ClienteInfo(results.getInt("idcliente"), results.getString("nombre"),
                results.getString("nif"), nvl(results.getString("direccion")),
                nvl(results.getString("codigopostal")), nvl(results.getString("ciudad")),
                nvl(results.getString("provincia")), nvl(results.getString("telefono")),
                nvl(results.getString("email")));
    }

    private void asignarDatosCliente(PreparedStatement statement, ClienteInfo cliente, int start) throws SQLException {
        statement.setString(start, cliente.nombre());
        statement.setString(start + 1, cliente.nif());
        statement.setString(start + 2, cliente.direccion());
        statement.setString(start + 3, cliente.codigoPostal());
        statement.setString(start + 4, cliente.ciudad());
        statement.setString(start + 5, cliente.provincia());
        statement.setString(start + 6, cliente.telefono());
        statement.setString(start + 7, cliente.email());
    }

    private void asignarSnapshotCliente(PreparedStatement statement, ClienteInfo cliente, int start) throws SQLException {
        statement.setString(start, cliente.nombre());
        statement.setString(start + 1, cliente.nif());
        statement.setString(start + 2, cliente.direccion());
        statement.setString(start + 3, cliente.codigoPostal());
        statement.setString(start + 4, cliente.ciudad());
        statement.setString(start + 5, cliente.provincia());
        statement.setString(start + 6, cliente.telefono());
        statement.setString(start + 7, cliente.email());
    }

    private static String euros(BigDecimal amount) {
        return String.format("%.2f €", amount);
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    public record ClienteInfo(int id, String nombre, String nif, String direccion,
            String codigoPostal, String ciudad, String provincia, String telefono, String email) {
        @Override
        public String toString() {
            return nombre + " (" + nif + ")";
        }
    }

    public record TicketInfo(int id, int idPedido, LocalDateTime fecha, BigDecimal importe,
            String metodoPago, boolean facturado) {
    }

    public record FacturaInfo(int id, String numero, LocalDateTime fecha,
            String cliente, BigDecimal total, String rutaPdf) {
    }
}