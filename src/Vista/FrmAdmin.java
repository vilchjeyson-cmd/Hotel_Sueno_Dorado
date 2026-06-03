/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Vista;

import ConexionBD.Conexion_BD;
import Modelo.NodoReporte;
import java.awt.Color;
import java.awt.Font;
import javax.swing.ImageIcon;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author USUARIO
 */
public class FrmAdmin extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmAdmin.class.getName());

    private NodoReporte listaFijaEnMemoria = null;
    private String reporteActual = "";

    public FrmAdmin() {
        initComponents();
        // simple, para que salga en medio
        this.setLocationRelativeTo(null);
        // Variable global para guardar el tren de nodos activo en la RAM
        NodoReporte listaFijaEnMemoria = null;
        String reporteActual = ""; // guarda cualquier accion en los reportes 

        // para el label registros
        lblReportes.setBackground(new java.awt.Color(212, 175, 55));
        lblReportes.setForeground(java.awt.Color.WHITE);
        lblReportes.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        lblReportes.setOpaque(true);

        // --- BOTÓN RESERVAS (Seleccionado en Mostaza) ---
        btnReservas.setBackground(new java.awt.Color(212, 175, 55));
        btnReservas.setForeground(java.awt.Color.WHITE);
        btnReservas.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnReservas.setBorderPainted(false);
        btnReservas.setContentAreaFilled(true);
        btnReservas.setFocusPainted(false);
        btnReservas.setOpaque(true);

        // --- BOTÓN VENTAS (Transparente con el fondo oscuro) ---
        // Reemplazamos 'colorFondoLateral' por el color exacto de tu panel (Gris Pizarra)
        btnVentas.setBackground(new java.awt.Color(212, 175, 55));
        btnVentas.setForeground(java.awt.Color.WHITE);
        btnVentas.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnVentas.setBorderPainted(false);
        btnVentas.setContentAreaFilled(true);
        btnVentas.setFocusPainted(false);
        btnVentas.setOpaque(true);

        // --- BOTÓN FACTURACIÓN (Transparente con el fondo oscuro) ---
        btnFacturacion.setBackground(new java.awt.Color(212, 175, 55));
        btnFacturacion.setForeground(java.awt.Color.WHITE);
        btnFacturacion.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnFacturacion.setBorderPainted(false);
        btnFacturacion.setContentAreaFilled(true);
        btnFacturacion.setFocusPainted(false);
        btnFacturacion.setOpaque(true);

        // ------------------------------------------------------------------
        // SOLUCIÓN DEFINITIVA PARA PINTAR LA CABECERA DE LA TABLA
        // ------------------------------------------------------------------
        // 1. Este es el truco clave: le quitamos el diseño aburrido de Windows
        TablaHistorial.getTableHeader().setReorderingAllowed(false);
        TablaHistorial.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

                // Creamos una etiqueta común para el título de la columna
                javax.swing.JLabel etiquetaHeader = new javax.swing.JLabel(value.toString());

                // Le metemos la pintura Turquesa y letras blancas como en la foto
                etiquetaHeader.setBackground(new java.awt.Color(38, 115, 115)); // Turquesa oscuro
                etiquetaHeader.setForeground(java.awt.Color.WHITE); // Letras blancas
                etiquetaHeader.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12)); // Letra profesional
                etiquetaHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Centramos el texto
                etiquetaHeader.setOpaque(true); // Obligatorio para que pinte el fondo

                // Le ponemos un borde sutil para separar las columnas
                etiquetaHeader.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(48, 135, 135), 1));

                return etiquetaHeader;
            }
        });

        // 2. Ajustes extra para el cuerpo de la tabla (Filas más altas y limpias)
        TablaHistorial.setRowHeight(28); // Le damos aire a las filas
        TablaHistorial.setShowGrid(false); // Quitamos las líneas cruzadas negras

    }
    // ====================================================================
// MOTOR LÓGICO: CONECTA POSTGRESQL ➔ LISTA ENLAZADA ➔ JTABLE
// ====================================================================

    private NodoReporte cargarReporteDinamico(String querySQL, String[] titulosColumnas, int totalColumnas) {
        NodoReporte cabeza = null;
        NodoReporte ultimo = null;

        // pasar los datos de postgre a las listas enlazadas 
        try {
            ConexionBD.Conexion_BD con = new ConexionBD.Conexion_BD();
            java.sql.Connection cn = con.conectar();
            java.sql.Statement st = cn.createStatement();
            java.sql.ResultSet rs = st.executeQuery(querySQL);

            while (rs.next()) {
                Object[] fila = new Object[totalColumnas];
                for (int i = 0; i < totalColumnas; i++) {
                    fila[i] = rs.getObject(i + 1);
                }

                NodoReporte nuevoNodo = new NodoReporte(fila);

                if (cabeza == null) {
                    cabeza = nuevoNodo;
                    ultimo = nuevoNodo;
                } else {
                    ultimo.siguiente = nuevoNodo;
                    ultimo = nuevoNodo;
                }
            }
            con.desconectar(cn);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        // cambia los titulos de la tabla segun lo seleccionado
        DefaultTableModel modeloTabla = new DefaultTableModel(null, titulosColumnas);
        NodoReporte temp = cabeza;
        while (temp != null) {
            modeloTabla.addRow(temp.filaDatos);
            temp = temp.siguiente;
        }
        TablaHistorial.setModel(modeloTabla);

        return cabeza;
    }

    private void actualizarCards(NodoReporte listaActual, String tipoReporte) {
        int contador = 0;
        double sumaTotal = 0.0;

        NodoReporte temp = listaActual;
        while (temp != null) {
            contador++; // Cuenta cuántos nodos (filas) hay

            // suma el total de la ganancias para que se muestre en el card
            if (tipoReporte.equals("VENTAS") && temp.filaDatos[4] != null) {
                sumaTotal += Double.parseDouble(temp.filaDatos[4].toString());
            }
            temp = temp.siguiente;
        }

        // actualiza el registro de los card segun los registros ingresados
        if (tipoReporte.equals("RESERVAS")) {
            lblcontadorHuesped.setText(String.valueOf(contador));
        } else if (tipoReporte.equals("VENTAS")) {
            lblventasDelDia.setText("S/. " + String.format("%.2f", sumaTotal));
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        PanelMenuSuperior = new javax.swing.JPanel();
        PanelDeTrabajo = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnReservas = new javax.swing.JButton();
        btnVentas = new javax.swing.JButton();
        btnFacturacion = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        lblReportes = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TablaHistorial = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        HuespedHoy = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        lblcontadorHuesped = new javax.swing.JLabel();
        HabitacionesLibres = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        VentasDia = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lblventasDelDia = new javax.swing.JLabel();
        txtBuscador = new javax.swing.JTextField();
        btnOrdenar = new javax.swing.JButton();
        txtBuscadorDNI = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        btnOrdenarDni = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        PanelMenuSuperior.setBackground(new java.awt.Color(255, 255, 255));
        PanelMenuSuperior.setForeground(new java.awt.Color(225, 225, 225));

        PanelDeTrabajo.setBackground(new java.awt.Color(50, 60, 70));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/5-estrellas.png"))); // NOI18N

        btnReservas.setBackground(new java.awt.Color(225, 225, 225));
        btnReservas.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        btnReservas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/calendario.png"))); // NOI18N
        btnReservas.setText("RESERVAS");
        btnReservas.setBorderPainted(false);
        btnReservas.setContentAreaFilled(false);
        btnReservas.setFocusPainted(false);
        btnReservas.addActionListener(this::btnReservasActionPerformed);

        btnVentas.setBackground(new java.awt.Color(225, 225, 225));
        btnVentas.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        btnVentas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/carrito-de-compras.png"))); // NOI18N
        btnVentas.setText("VENTAS");
        btnVentas.setBorderPainted(false);
        btnVentas.setContentAreaFilled(false);
        btnVentas.setFocusPainted(false);
        btnVentas.addActionListener(this::btnVentasActionPerformed);

        btnFacturacion.setBackground(new java.awt.Color(225, 225, 225));
        btnFacturacion.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        btnFacturacion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/proyecto-de-ley.png"))); // NOI18N
        btnFacturacion.setText("FACTURACION");
        btnFacturacion.setBorderPainted(false);
        btnFacturacion.setContentAreaFilled(false);
        btnFacturacion.setFocusPainted(false);
        btnFacturacion.addActionListener(this::btnFacturacionActionPerformed);

        jLabel12.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel12.setText("SUEÑO DORADO");

        lblReportes.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblReportes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/informe.png"))); // NOI18N
        lblReportes.setText("REPORTES");

        javax.swing.GroupLayout PanelDeTrabajoLayout = new javax.swing.GroupLayout(PanelDeTrabajo);
        PanelDeTrabajo.setLayout(PanelDeTrabajoLayout);
        PanelDeTrabajoLayout.setHorizontalGroup(
            PanelDeTrabajoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelDeTrabajoLayout.createSequentialGroup()
                .addGroup(PanelDeTrabajoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelDeTrabajoLayout.createSequentialGroup()
                        .addGap(62, 62, 62)
                        .addComponent(jLabel1))
                    .addGroup(PanelDeTrabajoLayout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(PanelDeTrabajoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel12)
                            .addComponent(btnVentas)
                            .addComponent(btnFacturacion)
                            .addGroup(PanelDeTrabajoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(lblReportes)
                                .addComponent(btnReservas)))))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        PanelDeTrabajoLayout.setVerticalGroup(
            PanelDeTrabajoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelDeTrabajoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel12)
                .addGap(18, 18, 18)
                .addComponent(lblReportes)
                .addGap(34, 34, 34)
                .addComponent(btnReservas)
                .addGap(18, 18, 18)
                .addComponent(btnVentas)
                .addGap(18, 18, 18)
                .addComponent(btnFacturacion)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        TablaHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "HUESPED", "DNI", "HABITACION", "FECHA INGRESO"
            }
        ));
        jScrollPane1.setViewportView(TablaHistorial);

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("REGISTRO GENERAL - ADMINISTRACION");

        HuespedHoy.setBackground(new java.awt.Color(255, 255, 255));
        HuespedHoy.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        HuespedHoy.setForeground(new java.awt.Color(0, 0, 0));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/usuarios.png"))); // NOI18N
        jLabel3.setText("jLabel3");

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Huespedes Hoy ");

        lblcontadorHuesped.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblcontadorHuesped.setForeground(new java.awt.Color(0, 0, 0));
        lblcontadorHuesped.setText("3");

        javax.swing.GroupLayout HuespedHoyLayout = new javax.swing.GroupLayout(HuespedHoy);
        HuespedHoy.setLayout(HuespedHoyLayout);
        HuespedHoyLayout.setHorizontalGroup(
            HuespedHoyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HuespedHoyLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(HuespedHoyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(HuespedHoyLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 143, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(HuespedHoyLayout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(lblcontadorHuesped, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        HuespedHoyLayout.setVerticalGroup(
            HuespedHoyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HuespedHoyLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblcontadorHuesped))
            .addGroup(HuespedHoyLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        HabitacionesLibres.setBackground(new java.awt.Color(255, 255, 255));
        HabitacionesLibres.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        HabitacionesLibres.setForeground(new java.awt.Color(0, 0, 0));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/cama.png"))); // NOI18N
        jLabel4.setText("jLabel4");

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Habitaciones Libres");

        jLabel10.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(51, 51, 51));
        jLabel10.setText("15");

        javax.swing.GroupLayout HabitacionesLibresLayout = new javax.swing.GroupLayout(HabitacionesLibres);
        HabitacionesLibres.setLayout(HabitacionesLibresLayout);
        HabitacionesLibresLayout.setHorizontalGroup(
            HabitacionesLibresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HabitacionesLibresLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(HabitacionesLibresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(HabitacionesLibresLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7))
                    .addGroup(HabitacionesLibresLayout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        HabitacionesLibresLayout.setVerticalGroup(
            HabitacionesLibresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HabitacionesLibresLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(HabitacionesLibresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, HabitacionesLibresLayout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel10)
                        .addContainerGap())
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        VentasDia.setBackground(new java.awt.Color(255, 255, 255));
        VentasDia.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        VentasDia.setForeground(new java.awt.Color(0, 0, 0));
        VentasDia.setPreferredSize(new java.awt.Dimension(170, 110));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/personal.png"))); // NOI18N
        jLabel5.setText("jLabel5");

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Ventas Dia (S/.)");

        lblventasDelDia.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblventasDelDia.setForeground(new java.awt.Color(0, 0, 0));
        lblventasDelDia.setText("1,250.00");

        javax.swing.GroupLayout VentasDiaLayout = new javax.swing.GroupLayout(VentasDia);
        VentasDia.setLayout(VentasDiaLayout);
        VentasDiaLayout.setHorizontalGroup(
            VentasDiaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(VentasDiaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(VentasDiaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 143, Short.MAX_VALUE)
                    .addGroup(VentasDiaLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblventasDelDia)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        VentasDiaLayout.setVerticalGroup(
            VentasDiaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(VentasDiaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(VentasDiaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(VentasDiaLayout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblventasDelDia))
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        txtBuscador.setToolTipText("Ingrese un Nombre");
        txtBuscador.addActionListener(this::txtBuscadorActionPerformed);
        txtBuscador.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscadorKeyReleased(evt);
            }
        });

        btnOrdenar.setBackground(new java.awt.Color(255, 255, 255));
        btnOrdenar.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        btnOrdenar.setForeground(new java.awt.Color(0, 0, 0));
        btnOrdenar.setText("ORDENAR POR NOMBRE");
        btnOrdenar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        btnOrdenar.addActionListener(this::btnOrdenarActionPerformed);

        txtBuscadorDNI.setToolTipText("Ingresa un DNI");
        txtBuscadorDNI.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscadorDNIKeyReleased(evt);
            }
        });

        jLabel9.setBackground(new java.awt.Color(255, 255, 255));
        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/buscar.png"))); // NOI18N
        jLabel9.setText("NOMBRE");

        jLabel11.setBackground(new java.awt.Color(255, 255, 255));
        jLabel11.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/buscar.png"))); // NOI18N
        jLabel11.setText("DNI");

        btnOrdenarDni.setBackground(new java.awt.Color(255, 255, 255));
        btnOrdenarDni.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        btnOrdenarDni.setForeground(new java.awt.Color(0, 0, 0));
        btnOrdenarDni.setText("ORDENAR POR DNI");
        btnOrdenarDni.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        btnOrdenarDni.addActionListener(this::btnOrdenarDniActionPerformed);

        javax.swing.GroupLayout PanelMenuSuperiorLayout = new javax.swing.GroupLayout(PanelMenuSuperior);
        PanelMenuSuperior.setLayout(PanelMenuSuperiorLayout);
        PanelMenuSuperiorLayout.setHorizontalGroup(
            PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelMenuSuperiorLayout.createSequentialGroup()
                .addComponent(PanelDeTrabajo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelMenuSuperiorLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelMenuSuperiorLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 672, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(17, 17, 17))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelMenuSuperiorLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(PanelMenuSuperiorLayout.createSequentialGroup()
                                .addGap(2, 2, 2)
                                .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(18, 18, 18)
                                .addComponent(txtBuscadorDNI, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelMenuSuperiorLayout.createSequentialGroup()
                                .addGap(15, 31, Short.MAX_VALUE)
                                .addComponent(HuespedHoy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelMenuSuperiorLayout.createSequentialGroup()
                                .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(18, 18, 18)
                                .addComponent(txtBuscador, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addGroup(PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(PanelMenuSuperiorLayout.createSequentialGroup()
                                .addComponent(HabitacionesLibres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(VentasDia, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(30, 30, 30))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelMenuSuperiorLayout.createSequentialGroup()
                                .addGroup(PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(btnOrdenar, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnOrdenarDni, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(100, 100, 100))))))
        );
        PanelMenuSuperiorLayout.setVerticalGroup(
            PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelDeTrabajo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelMenuSuperiorLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(VentasDia, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(HabitacionesLibres, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(HuespedHoy, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel9)
                        .addComponent(txtBuscador, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnOrdenar, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(PanelMenuSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscadorDNI, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(btnOrdenarDni))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 13, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 390, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );

        getContentPane().add(PanelMenuSuperior, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 940, 650));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnReservasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReservasActionPerformed

        // seguna las columnas de la bd cambia en el jtable 
        String query = "SELECT id, nombre_huesped, dni, num_habitacion, fecha_ingreso FROM admin_reservas";
        String[] columnas = {"ID", "HUÉSPED", "DNI", "HABITACIÓN", "FECHA INGRESO"};

        listaFijaEnMemoria = cargarReporteDinamico(query, columnas, 5); // Guardamos la lista
        actualizarCards(listaFijaEnMemoria, "RESERVAS"); // Actualizamos Card

    }//GEN-LAST:event_btnReservasActionPerformed

    private void btnVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVentasActionPerformed

        String query = "SELECT id_venta, num_habitacion, descripcion_producto, cantidad, monto_total FROM ventas";
        String[] columnas = {"ID VENTA", "HABITACIÓN", "PRODUCTO / SERVICIO", "CANTIDAD", "TOTAL (S/.)"};

        listaFijaEnMemoria = cargarReporteDinamico(query, columnas, 5);
        actualizarCards(listaFijaEnMemoria, "VENTAS");

    }//GEN-LAST:event_btnVentasActionPerformed

    private void btnFacturacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFacturacionActionPerformed

        String query = "SELECT num_factura, receptor, subtotal, igv, total_pagado FROM facturacion";
        String[] columnas = {"NRO FACTURA", "CLIENTE / RECEPTOR", "SUBTOTAL", "IGV (18%)", "TOTAL PAGADO"};

        listaFijaEnMemoria = cargarReporteDinamico(query, columnas, 5);

    }//GEN-LAST:event_btnFacturacionActionPerformed

    private void txtBuscadorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscadorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscadorActionPerformed

    private void btnOrdenarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOrdenarActionPerformed

        if (listaFijaEnMemoria == null) {
            return;
        }

        // se esta usando bubble sort para la busqueda por nombre
        boolean ordenado = false;
        while (!ordenado) {
            ordenado = true;
            NodoReporte temp = listaFijaEnMemoria;

            while (temp != null && temp.siguiente != null) {
                String actual = temp.filaDatos[1].toString(); // Nombre actual
                String siguiente = temp.siguiente.filaDatos[1].toString(); // Nombre del siguiente nodo

                // Comparamos alfabéticamente
                if (actual.compareToIgnoreCase(siguiente) > 0) {

                    Object[] copiaContenido = temp.filaDatos;
                    temp.filaDatos = temp.siguiente.filaDatos;
                    temp.siguiente.filaDatos = copiaContenido;

                    ordenado = false; // Hubo un cambio, se debe verificar otra vez
                }
                temp = temp.siguiente;
            }
        }

        // Refrescamos la tabla con los nodos ya ordenados en memoria
        javax.swing.table.DefaultTableModel modeloOriginal = (javax.swing.table.DefaultTableModel) TablaHistorial.getModel();
        int totalColumnas = modeloOriginal.getColumnCount();
        String[] columnas = new String[totalColumnas];
        for (int i = 0; i < totalColumnas; i++) {
            columnas[i] = modeloOriginal.getColumnName(i);
        }

        javax.swing.table.DefaultTableModel modeloOrdenado = new javax.swing.table.DefaultTableModel(null, columnas);
        NodoReporte recorrer = listaFijaEnMemoria;
        while (recorrer != null) {
            modeloOrdenado.addRow(recorrer.filaDatos);
            recorrer = recorrer.siguiente;
        }
        TablaHistorial.setModel(modeloOrdenado);

    }//GEN-LAST:event_btnOrdenarActionPerformed

    private void txtBuscadorKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscadorKeyReleased

        String textoBuscar = txtBuscador.getText().toLowerCase().trim();

        // Si no hay datos cargados o el buscador está vacío, no hacemos nada
        if (listaFijaEnMemoria == null) {
            return;
        }

        // Conseguimos los títulos actuales de la tabla
        javax.swing.table.DefaultTableModel modeloOriginal = (javax.swing.table.DefaultTableModel) TablaHistorial.getModel();
        int totalColumnas = modeloOriginal.getColumnCount();
        String[] columnas = new String[totalColumnas];
        for (int i = 0; i < totalColumnas; i++) {
            columnas[i] = modeloOriginal.getColumnName(i);
        }

        // Creamos un nuevo modelo para mostrar solo las coincidencias
        javax.swing.table.DefaultTableModel modeloFiltrado = new javax.swing.table.DefaultTableModel(null, columnas);

        // RECORRIDO LINEAL DE LA LISTA ENLAZADA EN RAM
        NodoReporte temp = listaFijaEnMemoria;
        while (temp != null) {
            // Buscamos coincidencia en el nombre del Huésped o Cliente (siempre está en la posición 1 de la fila)
            String nombreHuesped = temp.filaDatos[1].toString().toLowerCase();

            if (nombreHuesped.contains(textoBuscar)) {
                modeloFiltrado.addRow(temp.filaDatos); // Si coincide, lo agregamos a la pantalla
            }
            temp = temp.siguiente;
        }

        TablaHistorial.setModel(modeloFiltrado);

    }//GEN-LAST:event_txtBuscadorKeyReleased

    private void txtBuscadorDNIKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscadorDNIKeyReleased

        String textoBuscarDNI = txtBuscadorDNI.getText().toLowerCase().trim();

        txtBuscador.setText("");
        // Si no hay datos cargados o el buscador está vacío, no hacemos nada
        if (listaFijaEnMemoria == null) {
            return;
        }

        // Conseguimos los títulos actuales de la tabla
        javax.swing.table.DefaultTableModel modeloOriginal = (javax.swing.table.DefaultTableModel) TablaHistorial.getModel();
        int totalColumnas = modeloOriginal.getColumnCount();
        String[] columnas = new String[totalColumnas];
        for (int i = 0; i < totalColumnas; i++) {
            columnas[i] = modeloOriginal.getColumnName(i);
        }

        // Creamos un nuevo modelo para mostrar solo las coincidencias
        javax.swing.table.DefaultTableModel modeloFiltrado = new javax.swing.table.DefaultTableModel(null, columnas);

        NodoReporte temp = listaFijaEnMemoria;
        while (temp != null) {
            String dniHuesped = temp.filaDatos[2] != null ? temp.filaDatos[2].toString().trim() : "";

            // 2. Comparamos si el DNI contiene lo que el usuario está escribiendo
            if (dniHuesped.contains(textoBuscarDNI)) {
                modeloFiltrado.addRow(temp.filaDatos); // Si coincide, se muestra en la tabla
            }

            temp = temp.siguiente; // Avanzamos al siguiente nodo
        }
        TablaHistorial.setModel(modeloFiltrado);
    }//GEN-LAST:event_txtBuscadorDNIKeyReleased

    private void btnOrdenarDniActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOrdenarDniActionPerformed

        if (listaFijaEnMemoria == null) {
            return;
        }

        // ALGORITMO BUBBLE SORT MODIFICADO PARA ORDENAR POR DNI
        boolean ordenado = false;
        while (!ordenado) {
            ordenado = true;
            NodoReporte temp = listaFijaEnMemoria;

            while (temp != null && temp.siguiente != null) {
                // Extraemos los DNI de los dos nodos consecutivos 
                String dniActual = temp.filaDatos[2] != null ? temp.filaDatos[2].toString().trim() : "";
                String dniSiguiente = temp.siguiente.filaDatos[2] != null ? temp.siguiente.filaDatos[2].toString().trim() : "";

                // Comparamos los DNI. Al ser números en formato texto, compareTo funciona genial de menor a mayor
                if (dniActual.compareTo(dniSiguiente) > 0) {
                    // Intercambiamos los arreglos de datos (la carga útil del nodo)
                    Object[] copiaContenido = temp.filaDatos;
                    temp.filaDatos = temp.siguiente.filaDatos;
                    temp.siguiente.filaDatos = copiaContenido;

                    ordenado = false; // Hubo un intercambio, necesitamos validar una vuelta más
                }
                temp = temp.siguiente;
            }
        }

        // RE-RENDERIZAR: Refrescamos la tabla con los nodos ya ordenados en memoria por DNI
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) TablaHistorial.getModel();
        int totalColumnas = modelo.getColumnCount();
        String[] columnas = new String[totalColumnas];
        for (int i = 0; i < totalColumnas; i++) {
            columnas[i] = modelo.getColumnName(i);
        }

        javax.swing.table.DefaultTableModel modeloOrdenado = new javax.swing.table.DefaultTableModel(null, columnas);
        NodoReporte recorrer = listaFijaEnMemoria;
        while (recorrer != null) {
            modeloOrdenado.addRow(recorrer.filaDatos);
            recorrer = recorrer.siguiente;
        }
        TablaHistorial.setModel(modeloOrdenado);

    }//GEN-LAST:event_btnOrdenarDniActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmAdmin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel HabitacionesLibres;
    private javax.swing.JPanel HuespedHoy;
    private javax.swing.JPanel PanelDeTrabajo;
    private javax.swing.JPanel PanelMenuSuperior;
    private javax.swing.JTable TablaHistorial;
    private javax.swing.JPanel VentasDia;
    private javax.swing.JButton btnFacturacion;
    private javax.swing.JButton btnOrdenar;
    private javax.swing.JButton btnOrdenarDni;
    private javax.swing.JButton btnReservas;
    private javax.swing.JButton btnVentas;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblReportes;
    private javax.swing.JLabel lblcontadorHuesped;
    private javax.swing.JLabel lblventasDelDia;
    private javax.swing.JTextField txtBuscador;
    private javax.swing.JTextField txtBuscadorDNI;
    // End of variables declaration//GEN-END:variables
}
