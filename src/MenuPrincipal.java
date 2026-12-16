
import Visualizaciones.ItemArbol;
import ClasesArbolB.ArbolB;
import ClasesArbolB.NodoB;
import Metadata.Archivo;
import Metadata.ArchivoException;
import Metadata.Busqueda;
import Metadata.Campo;
import Metadata.ContenidoMetadata;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;
import Metadata.Indice;
import Metadata.Pagina;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.nio.file.Files;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import com.toedter.calendar.JDateChooser;

public class MenuPrincipal extends javax.swing.JFrame {

    private Archivo archivo; //archivo abierto en el momento, null si no hay
    private ArbolB arbolBVista; //arbol que muesta la ventana de visualizacion del arbol b

    private static final int TAM_PAGINA = 10; //filas que se muestran por pagina en la tabla de registro
    
    private final ArrayList<Long> cursoresPagina = new ArrayList<>();// posición del .dat donde empieza cada página
    private int paginaActual = 0; //numero de la pagina que se ve
    private long siguienteCursor = -1L; //posicion donde empieza la pagina siguiente
    
    private boolean modoBusqueda = false;//true si la tabla muestra los resultados de una busqueda
    private boolean modoCruce = false;//true si la tabla muesra el resultado de un cruce de archivos
    private Busqueda ultimaBusqueda = null; //resultado de la ultima busqueda
    
    private Archivo archivoCruce = null; //segundo archivo del cruce que se esta mostrando
    private Archivo archivoCruceTemporal = null; //seugnod archivo cruce antes de confirmar
    private Campo campoPropioCruce = null; // campo del archivo abierto que se usa para cruzar
    private Campo campoAjenoCruce = null; //campo del segundo archivo que se usa para cruzar
    private boolean incluirSinCoincidenciaCruce = false; //si tambien se muestran los registros que no tengan pareja
    private int totalFilasCruce = 0; //total de filas del cruce

    public MenuPrincipal() {
        initComponents();
        //Evita que se pueda salir con X: solo se sale con el boton "Salir"
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        javax.swing.JDialog[] dialogos = {
            DialogMenuArchivo, DialogMenuCampos, DialogAgregarCampos, DialogMenuIndices,
            DialogMenuRegistros, DialogVisualArbolB, DialogCruzarArchivos
        };
        for (javax.swing.JDialog d : dialogos) {
            d.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        }
        
        //columnas de tablas que no se pueden reordenar
        tablaCampos.getTableHeader().setReorderingAllowed(false);
        tablaIndices.getTableHeader().setReorderingAllowed(false);
        jTableRegistros.getTableHeader().setReorderingAllowed(false);
        
        //modal -> mientras el dialogo esta abierto no se puede usar la venttana de atras
        DialogMenuArchivo.setModal(true);
        DialogMenuCampos.setModal(true);
        DialogAgregarCampos.setModal(true);
        DialogMenuIndices.setModal(true);
        DialogCruzarArchivos.setModal(true);
        comboBoxTipoCampo.removeItem(" "); //quita la opcion vacia del combo de tipos
        actualizarBotonesArchivo();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        DialogMenuCampos = new javax.swing.JDialog();
        buttonAgregarCampo1 = new javax.swing.JButton();
        buttonRenombrarCampo1 = new javax.swing.JButton();
        buttonCambiarTipo1 = new javax.swing.JButton();
        buttonRecudirLong1 = new javax.swing.JButton();
        buttonBorrarCampo1 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jSeparator3 = new javax.swing.JSeparator();
        buttonSalir = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaCampos = new javax.swing.JTable();
        buttonLlaveForanea = new javax.swing.JButton();
        DialogMenuArchivo = new javax.swing.JDialog();
        buttonCrearArchivo1 = new javax.swing.JButton();
        buttonListarArchivo1 = new javax.swing.JButton();
        buttonSalirArchivo1 = new javax.swing.JButton();
        buttonGuardarArchivo1 = new javax.swing.JButton();
        buttonCerrarArchivo1 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        DialogAgregarCampos = new javax.swing.JDialog();
        jLabel4 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel5 = new javax.swing.JLabel();
        txtFieldNombreCampo = new javax.swing.JTextField();
        comboBoxTipoCampo = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtFieldLonMaxCampo = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtFieldValorDefectoCampos = new javax.swing.JTextField();
        buttonAceptarAgregarCampo = new javax.swing.JButton();
        buttonCancelarAgregarCampo = new javax.swing.JButton();
        checkBoxLlavePrimCampo = new javax.swing.JCheckBox();
        checkBoxObligatorioCampo = new javax.swing.JCheckBox();
        EnumTexto = new javax.swing.JTextField();
        DialogMenuIndices = new javax.swing.JDialog();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaIndices = new javax.swing.JTable();
        jLabel11 = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        buttonCrearIndice = new javax.swing.JButton();
        buttonBorrarIndice = new javax.swing.JButton();
        buttonCambiarOrIndice = new javax.swing.JButton();
        buttonSalirMenuIndices = new javax.swing.JButton();
        DialogMenuRegistros = new javax.swing.JDialog();
        jLabel12 = new javax.swing.JLabel();
        buttonIntroducir = new javax.swing.JButton();
        buttonBuscar = new javax.swing.JButton();
        buttonModificar = new javax.swing.JButton();
        buttonBorrar = new javax.swing.JButton();
        buttonListar = new javax.swing.JButton();
        buttonCargarRegistroPrueba = new javax.swing.JButton();
        buttonCruzarArchivos = new javax.swing.JButton();
        buttonSalirRegistros = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTableRegistros = new javax.swing.JTable();
        buttonAnterior = new javax.swing.JButton();
        buttonSiguiente = new javax.swing.JButton();
        jLabelNumPagina = new javax.swing.JLabel();
        txtFieldBusqueda = new javax.swing.JTextField();
        buttonPoliticaFit = new javax.swing.JButton();
        buttonVisualizarArbolB = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        jSeparator7 = new javax.swing.JSeparator();
        buttonVisualizarAvailList = new javax.swing.JButton();
        buttonVisualizarMapaArchivos = new javax.swing.JButton();
        jMenuBarExportar = new javax.swing.JMenuBar();
        jMenuExportar = new javax.swing.JMenu();
        menuItemExportarExcel = new javax.swing.JMenuItem();
        menuItemExportarJSON = new javax.swing.JMenuItem();
        DialogVisualArbolB = new javax.swing.JDialog();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTreeArbolB = new javax.swing.JTree();
        jLabel13 = new javax.swing.JLabel();
        jSeparator6 = new javax.swing.JSeparator();
        jButtonCerrarArbol = new javax.swing.JButton();
        labelIndiceMostrandoVisualArbolB = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        txtAreaInfoVisualizarArbolB = new javax.swing.JTextArea();
        DialogCruzarArchivos = new javax.swing.JDialog();
        jLabel15 = new javax.swing.JLabel();
        jSeparator8 = new javax.swing.JSeparator();
        jLabel16 = new javax.swing.JLabel();
        comboBoxCampoBase = new javax.swing.JComboBox<>();
        jLabel_ArchivoBase = new javax.swing.JLabel();
        jLabel_CampoArchivoBase = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        buttonAceptarCruzarArchivo = new javax.swing.JButton();
        buttonCancelarCruzarArchivo = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        comboBoxCampoAjeno = new javax.swing.JComboBox<>();
        jLabel_ArchivoCruzar = new javax.swing.JLabel();
        jLabel_CampoAjeno = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        comboBoxModoCruzar = new javax.swing.JComboBox<>();
        jPanelMenuArchivo = new javax.swing.JPanel();
        buttonAbrirMenuArchivo = new javax.swing.JButton();
        buttonAbrirMenuCampos = new javax.swing.JButton();
        buttonSalirPrincipal = new javax.swing.JButton();
        buttonAbrirMenuRegistros = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        buttonMenuIndices = new javax.swing.JButton();

        buttonAgregarCampo1.setText("Agregar Campo");
        buttonAgregarCampo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonAgregarCampo1ActionPerformed(evt);
            }
        });

        buttonRenombrarCampo1.setText("Renombrar Campo");
        buttonRenombrarCampo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonRenombrarCampo1ActionPerformed(evt);
            }
        });

        buttonCambiarTipo1.setText("Cambiar Tipo");
        buttonCambiarTipo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCambiarTipo1ActionPerformed(evt);
            }
        });

        buttonRecudirLong1.setText("Reducir Longitud Máxima");
        buttonRecudirLong1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonRecudirLong1ActionPerformed(evt);
            }
        });

        buttonBorrarCampo1.setText("Borrar Campo");
        buttonBorrarCampo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonBorrarCampo1ActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel3.setText("Menú Campos");

        buttonSalir.setText("Salir");
        buttonSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonSalirActionPerformed(evt);
            }
        });

        tablaCampos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Nombre", "Tipo", "Longitud Máxima", "Obligatorio", "Llave Primaria", "Valor por Defecto"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Boolean.class, java.lang.Boolean.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tablaCampos);
        if (tablaCampos.getColumnModel().getColumnCount() > 0) {
            tablaCampos.getColumnModel().getColumn(0).setResizable(false);
            tablaCampos.getColumnModel().getColumn(1).setResizable(false);
            tablaCampos.getColumnModel().getColumn(2).setResizable(false);
            tablaCampos.getColumnModel().getColumn(3).setResizable(false);
            tablaCampos.getColumnModel().getColumn(4).setResizable(false);
            tablaCampos.getColumnModel().getColumn(5).setResizable(false);
        }

        buttonLlaveForanea.setText("Declarar LLave Foránea");
        buttonLlaveForanea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonLlaveForaneaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout DialogMenuCamposLayout = new javax.swing.GroupLayout(DialogMenuCampos.getContentPane());
        DialogMenuCampos.getContentPane().setLayout(DialogMenuCamposLayout);
        DialogMenuCamposLayout.setHorizontalGroup(
            DialogMenuCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogMenuCamposLayout.createSequentialGroup()
                .addGroup(DialogMenuCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogMenuCamposLayout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(DialogMenuCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(buttonRecudirLong1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonBorrarCampo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonCambiarTipo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonRenombrarCampo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonAgregarCampo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonLlaveForanea, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, DialogMenuCamposLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(buttonSalir)
                        .addGap(67, 67, 67)))
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 795, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(DialogMenuCamposLayout.createSequentialGroup()
                .addGap(322, 322, 322)
                .addGroup(DialogMenuCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogMenuCamposLayout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addComponent(jLabel3))
                    .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 291, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        DialogMenuCamposLayout.setVerticalGroup(
            DialogMenuCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogMenuCamposLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(DialogMenuCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogMenuCamposLayout.createSequentialGroup()
                        .addComponent(buttonAgregarCampo1)
                        .addGap(18, 18, 18)
                        .addComponent(buttonRenombrarCampo1)
                        .addGap(18, 18, 18)
                        .addComponent(buttonCambiarTipo1)
                        .addGap(18, 18, 18)
                        .addComponent(buttonRecudirLong1)
                        .addGap(19, 19, 19)
                        .addComponent(buttonBorrarCampo1)
                        .addGap(18, 18, 18)
                        .addComponent(buttonLlaveForanea)
                        .addGap(21, 21, 21)
                        .addComponent(buttonSalir))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 253, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(26, Short.MAX_VALUE))
        );

        buttonCrearArchivo1.setText("Crear");
        buttonCrearArchivo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCrearArchivo1ActionPerformed(evt);
            }
        });

        buttonListarArchivo1.setText("Abrir");
        buttonListarArchivo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonListarArchivo1ActionPerformed(evt);
            }
        });

        buttonSalirArchivo1.setText("Salir");
        buttonSalirArchivo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonSalirArchivo1ActionPerformed(evt);
            }
        });

        buttonGuardarArchivo1.setText("Guardar");
        buttonGuardarArchivo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonGuardarArchivo1ActionPerformed(evt);
            }
        });

        buttonCerrarArchivo1.setText("Cerrar");
        buttonCerrarArchivo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCerrarArchivo1ActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel2.setText("Menú Archivo");

        javax.swing.GroupLayout DialogMenuArchivoLayout = new javax.swing.GroupLayout(DialogMenuArchivo.getContentPane());
        DialogMenuArchivo.getContentPane().setLayout(DialogMenuArchivoLayout);
        DialogMenuArchivoLayout.setHorizontalGroup(
            DialogMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogMenuArchivoLayout.createSequentialGroup()
                .addGroup(DialogMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogMenuArchivoLayout.createSequentialGroup()
                        .addGap(53, 53, 53)
                        .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 291, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(DialogMenuArchivoLayout.createSequentialGroup()
                        .addGap(88, 88, 88)
                        .addComponent(jLabel2)))
                .addContainerGap(56, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, DialogMenuArchivoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(buttonSalirArchivo1, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
            .addGroup(DialogMenuArchivoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(DialogMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(buttonListarArchivo1, javax.swing.GroupLayout.DEFAULT_SIZE, 124, Short.MAX_VALUE)
                    .addComponent(buttonGuardarArchivo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(buttonCrearArchivo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(buttonCerrarArchivo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        DialogMenuArchivoLayout.setVerticalGroup(
            DialogMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, DialogMenuArchivoLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(buttonCrearArchivo1)
                .addGap(18, 18, 18)
                .addComponent(buttonListarArchivo1)
                .addGap(18, 18, 18)
                .addComponent(buttonGuardarArchivo1)
                .addGap(18, 18, 18)
                .addComponent(buttonCerrarArchivo1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 87, Short.MAX_VALUE)
                .addComponent(buttonSalirArchivo1)
                .addGap(24, 24, 24))
        );

        DialogAgregarCampos.setTitle("Menú Agregar Campo");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel4.setText("Menú: Agregar Campo");

        jLabel5.setText("Nombre:");

        comboBoxTipoCampo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Entero", "Decimal", "Texto", "Fecha", "Booleano", "Enum", "" }));
        comboBoxTipoCampo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboBoxTipoCampoActionPerformed(evt);
            }
        });

        jLabel6.setText("Tipo:");

        jLabel7.setText("Obligatorio:");

        jLabel8.setText("Longitud Máxima: ");

        txtFieldLonMaxCampo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFieldLonMaxCampoActionPerformed(evt);
            }
        });

        jLabel9.setText("Llave Primaria:");

        jLabel10.setText("Valor Por Defecto:");

        buttonAceptarAgregarCampo.setText("Aceptar");
        buttonAceptarAgregarCampo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonAceptarAgregarCampoActionPerformed(evt);
            }
        });

        buttonCancelarAgregarCampo.setText("Cancelar");
        buttonCancelarAgregarCampo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCancelarAgregarCampoActionPerformed(evt);
            }
        });

        EnumTexto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EnumTextoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout DialogAgregarCamposLayout = new javax.swing.GroupLayout(DialogAgregarCampos.getContentPane());
        DialogAgregarCampos.getContentPane().setLayout(DialogAgregarCamposLayout);
        DialogAgregarCamposLayout.setHorizontalGroup(
            DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                        .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                .addComponent(buttonAceptarAgregarCampo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 234, Short.MAX_VALUE)
                                .addComponent(buttonCancelarAgregarCampo))
                            .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addGap(64, 64, 64)
                                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtFieldNombreCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                        .addGap(24, 24, 24)
                                        .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel4))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap(43, Short.MAX_VALUE))
                    .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                        .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel10)
                                    .addComponent(jLabel9))
                                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                        .addGap(17, 17, 17)
                                        .addComponent(checkBoxLlavePrimCampo))
                                    .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(txtFieldValorDefectoCampos, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                        .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel6)
                                            .addComponent(jLabel7))
                                        .addGap(48, 48, 48)
                                        .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(comboBoxTipoCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(checkBoxObligatorioCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                                        .addComponent(jLabel8)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtFieldLonMaxCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(EnumTexto, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        DialogAgregarCamposLayout.setVerticalGroup(
            DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogAgregarCamposLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtFieldNombreCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(comboBoxTipoCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(EnumTexto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtFieldLonMaxCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(checkBoxObligatorioCampo))
                .addGap(17, 17, 17)
                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtFieldValorDefectoCampos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(checkBoxLlavePrimCampo)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 27, Short.MAX_VALUE)
                .addGroup(DialogAgregarCamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(buttonCancelarAgregarCampo)
                    .addComponent(buttonAceptarAgregarCampo))
                .addGap(23, 23, 23))
        );

        tablaIndices.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Campo", "Orden del Arbol", "Nombre Archivo"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Integer.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tablaIndices);

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel11.setText("Menu Indices");

        buttonCrearIndice.setText("Crear Indice");
        buttonCrearIndice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCrearIndiceActionPerformed(evt);
            }
        });

        buttonBorrarIndice.setText("Borrar Indice");
        buttonBorrarIndice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonBorrarIndiceActionPerformed(evt);
            }
        });

        buttonCambiarOrIndice.setText("Cambiar Orden");
        buttonCambiarOrIndice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCambiarOrIndiceActionPerformed(evt);
            }
        });

        buttonSalirMenuIndices.setText("Salir");
        buttonSalirMenuIndices.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonSalirMenuIndicesActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout DialogMenuIndicesLayout = new javax.swing.GroupLayout(DialogMenuIndices.getContentPane());
        DialogMenuIndices.getContentPane().setLayout(DialogMenuIndicesLayout);
        DialogMenuIndicesLayout.setHorizontalGroup(
            DialogMenuIndicesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogMenuIndicesLayout.createSequentialGroup()
                .addGroup(DialogMenuIndicesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogMenuIndicesLayout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(DialogMenuIndicesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(buttonCambiarOrIndice, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonBorrarIndice, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonCrearIndice, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(buttonSalirMenuIndices, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 557, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(DialogMenuIndicesLayout.createSequentialGroup()
                        .addGap(250, 250, 250)
                        .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(DialogMenuIndicesLayout.createSequentialGroup()
                        .addGap(276, 276, 276)
                        .addComponent(jLabel11)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        DialogMenuIndicesLayout.setVerticalGroup(
            DialogMenuIndicesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, DialogMenuIndicesLayout.createSequentialGroup()
                .addContainerGap(11, Short.MAX_VALUE)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(DialogMenuIndicesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(DialogMenuIndicesLayout.createSequentialGroup()
                        .addComponent(buttonCrearIndice, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(buttonBorrarIndice)
                        .addGap(18, 18, 18)
                        .addComponent(buttonCambiarOrIndice)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(buttonSalirMenuIndices))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50))
        );

        DialogMenuRegistros.setBackground(new java.awt.Color(255, 204, 255));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel12.setText("Menú Registros");

        buttonIntroducir.setText("Introducir");
        buttonIntroducir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonIntroducirActionPerformed(evt);
            }
        });

        buttonBuscar.setText("Buscar");
        buttonBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonBuscarActionPerformed(evt);
            }
        });

        buttonModificar.setText("Modificar");
        buttonModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonModificarActionPerformed(evt);
            }
        });

        buttonBorrar.setText("Borrar");
        buttonBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonBorrarActionPerformed(evt);
            }
        });

        buttonListar.setText("Listar");
        buttonListar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonListarActionPerformed(evt);
            }
        });

        buttonCargarRegistroPrueba.setText("Cargar registros de prueba");
        buttonCargarRegistroPrueba.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCargarRegistroPruebaActionPerformed(evt);
            }
        });

        buttonCruzarArchivos.setText("Cruzar archivo");
        buttonCruzarArchivos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCruzarArchivosActionPerformed(evt);
            }
        });

        buttonSalirRegistros.setText("Salir");
        buttonSalirRegistros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonSalirRegistrosActionPerformed(evt);
            }
        });

        jTableRegistros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(jTableRegistros);

        buttonAnterior.setText("Anterior");
        buttonAnterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonAnteriorActionPerformed(evt);
            }
        });

        buttonSiguiente.setText("Siguiente");
        buttonSiguiente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonSiguienteActionPerformed(evt);
            }
        });

        jLabelNumPagina.setText("Pagina: ");

        buttonPoliticaFit.setText("Cambiar Politica Fit");
        buttonPoliticaFit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonPoliticaFitActionPerformed(evt);
            }
        });

        buttonVisualizarArbolB.setText("Arbol B");
        buttonVisualizarArbolB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonVisualizarArbolBActionPerformed(evt);
            }
        });

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setText("Visualizar");

        buttonVisualizarAvailList.setText("Avail List");
        buttonVisualizarAvailList.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonVisualizarAvailListActionPerformed(evt);
            }
        });

        buttonVisualizarMapaArchivos.setText("Archivo");
        buttonVisualizarMapaArchivos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonVisualizarMapaArchivosActionPerformed(evt);
            }
        });

        jMenuExportar.setText("Exportar");

        menuItemExportarExcel.setText("Exportar Excel");
        menuItemExportarExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuItemExportarExcelActionPerformed(evt);
            }
        });
        jMenuExportar.add(menuItemExportarExcel);

        menuItemExportarJSON.setText("Exportar JSON");
        menuItemExportarJSON.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuItemExportarJSONActionPerformed(evt);
            }
        });
        jMenuExportar.add(menuItemExportarJSON);

        jMenuBarExportar.add(jMenuExportar);

        DialogMenuRegistros.setJMenuBar(jMenuBarExportar);

        javax.swing.GroupLayout DialogMenuRegistrosLayout = new javax.swing.GroupLayout(DialogMenuRegistros.getContentPane());
        DialogMenuRegistros.getContentPane().setLayout(DialogMenuRegistrosLayout);
        DialogMenuRegistrosLayout.setHorizontalGroup(
            DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                        .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(buttonCruzarArchivos, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonIntroducir, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonModificar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonListar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonBorrar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonCargarRegistroPrueba, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(buttonPoliticaFit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jLabelNumPagina, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(278, 278, 278)
                                .addComponent(buttonAnterior)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(buttonSiguiente))
                            .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                                .addGap(19, 19, 19)
                                .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                                        .addComponent(txtFieldBusqueda)
                                        .addGap(18, 18, 18)
                                        .addComponent(buttonBuscar))
                                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 539, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                                        .addGap(39, 39, 39)
                                        .addComponent(jLabel14))
                                    .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                                        .addGap(30, 30, 30)
                                        .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(buttonVisualizarArbolB)
                                            .addComponent(buttonVisualizarAvailList)
                                            .addComponent(buttonVisualizarMapaArchivos))))))))
                .addContainerGap(31, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, DialogMenuRegistrosLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(buttonSalirRegistros)
                .addGap(15, 15, 15))
        );
        DialogMenuRegistrosLayout.setVerticalGroup(
            DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12)
                .addGap(31, 31, 31)
                .addComponent(buttonIntroducir)
                .addGap(18, 18, 18)
                .addComponent(buttonModificar)
                .addGap(18, 18, 18)
                .addComponent(buttonBorrar)
                .addGap(18, 18, 18)
                .addComponent(buttonListar)
                .addGap(59, 59, 59)
                .addComponent(buttonCargarRegistroPrueba)
                .addGap(18, 18, 18)
                .addComponent(buttonCruzarArchivos)
                .addGap(18, 18, 18)
                .addComponent(buttonPoliticaFit)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, DialogMenuRegistrosLayout.createSequentialGroup()
                .addContainerGap(76, Short.MAX_VALUE)
                .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(buttonBuscar, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtFieldBusqueda, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                        .addGap(5, 5, 5)
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, 9, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(buttonVisualizarArbolB)
                        .addGap(18, 18, 18)
                        .addComponent(buttonVisualizarAvailList)
                        .addGap(18, 18, 18)
                        .addComponent(buttonVisualizarMapaArchivos)
                        .addGap(169, 169, 169)
                        .addComponent(buttonSalirRegistros))
                    .addGroup(DialogMenuRegistrosLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(DialogMenuRegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(buttonAnterior)
                            .addComponent(buttonSiguiente)
                            .addComponent(jLabelNumPagina))))
                .addContainerGap())
        );

        DialogVisualArbolB.setTitle("Visualizacion Arbol B");
        DialogVisualArbolB.setModal(true);

        jTreeArbolB.addTreeExpansionListener(new javax.swing.event.TreeExpansionListener() {
            public void treeCollapsed(javax.swing.event.TreeExpansionEvent evt) {
            }
            public void treeExpanded(javax.swing.event.TreeExpansionEvent evt) {
                jTreeArbolBTreeExpanded(evt);
            }
        });
        jScrollPane4.setViewportView(jTreeArbolB);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel13.setText("Visualizacion Arbol B");

        jButtonCerrarArbol.setText("Cerrar");
        jButtonCerrarArbol.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonCerrarArbolActionPerformed(evt);
            }
        });

        labelIndiceMostrandoVisualArbolB.setText("jLabel18");

        jScrollPane5.setEnabled(false);

        txtAreaInfoVisualizarArbolB.setColumns(20);
        txtAreaInfoVisualizarArbolB.setRows(5);
        jScrollPane5.setViewportView(txtAreaInfoVisualizarArbolB);

        javax.swing.GroupLayout DialogVisualArbolBLayout = new javax.swing.GroupLayout(DialogVisualArbolB.getContentPane());
        DialogVisualArbolB.getContentPane().setLayout(DialogVisualArbolBLayout);
        DialogVisualArbolBLayout.setHorizontalGroup(
            DialogVisualArbolBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(DialogVisualArbolBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 29, Short.MAX_VALUE))
                    .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                        .addGroup(DialogVisualArbolBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                                .addGap(151, 151, 151)
                                .addComponent(jLabel13))
                            .addComponent(labelIndiceMostrandoVisualArbolB))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonCerrarArbol)))
                .addContainerGap())
            .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                .addGap(138, 138, 138)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        DialogVisualArbolBLayout.setVerticalGroup(
            DialogVisualArbolBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, DialogVisualArbolBLayout.createSequentialGroup()
                .addGroup(DialogVisualArbolBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                        .addContainerGap(27, Short.MAX_VALUE)
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                    .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(DialogVisualArbolBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(labelIndiceMostrandoVisualArbolB)
                            .addComponent(jButtonCerrarArbol))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(DialogVisualArbolBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                        .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(DialogVisualArbolBLayout.createSequentialGroup()
                        .addGap(38, 38, 38)
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(36, 36, 36))
        );

        DialogCruzarArchivos.setTitle("Menú Agregar Campo");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel15.setText("Cruzar Archivo");

        jLabel16.setText("Archivo base: ");

        comboBoxCampoBase.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Entero", "Decimal", "Texto", "Fecha", "Booleano", "Enum", "" }));
        comboBoxCampoBase.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboBoxCampoBaseActionPerformed(evt);
            }
        });

        jLabel_ArchivoBase.setText("Texto");

        jLabel_CampoArchivoBase.setText("Texto");

        jLabel19.setText("Campo:");

        buttonAceptarCruzarArchivo.setText("Cruzar");
        buttonAceptarCruzarArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonAceptarCruzarArchivoActionPerformed(evt);
            }
        });

        buttonCancelarCruzarArchivo.setText("Cancelar");
        buttonCancelarCruzarArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCancelarCruzarArchivoActionPerformed(evt);
            }
        });

        jLabel17.setText("Archivo a cruzar: ");

        comboBoxCampoAjeno.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Entero", "Decimal", "Texto", "Fecha", "Booleano", "Enum", "" }));
        comboBoxCampoAjeno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboBoxCampoAjenoActionPerformed(evt);
            }
        });

        jLabel_ArchivoCruzar.setText("Texto");

        jLabel_CampoAjeno.setText("Texto");

        jLabel20.setText("Campo:");

        jLabel21.setText("Modo:");

        comboBoxModoCruzar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Solo Registros Relacionados", "Todos los de Archivo Base" }));
        comboBoxModoCruzar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboBoxModoCruzarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout DialogCruzarArchivosLayout = new javax.swing.GroupLayout(DialogCruzarArchivos.getContentPane());
        DialogCruzarArchivos.getContentPane().setLayout(DialogCruzarArchivosLayout);
        DialogCruzarArchivosLayout.setHorizontalGroup(
            DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogCruzarArchivosLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(buttonAceptarCruzarArchivo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(buttonCancelarCruzarArchivo)
                .addGap(58, 58, 58))
            .addGroup(DialogCruzarArchivosLayout.createSequentialGroup()
                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DialogCruzarArchivosLayout.createSequentialGroup()
                        .addGap(140, 140, 140)
                        .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel15)
                            .addComponent(jSeparator8, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(DialogCruzarArchivosLayout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(comboBoxCampoBase, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(DialogCruzarArchivosLayout.createSequentialGroup()
                                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel16)
                                    .addComponent(jLabel19))
                                .addGap(48, 48, 48)
                                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel_CampoArchivoBase)
                                    .addComponent(jLabel_ArchivoBase)))
                            .addComponent(comboBoxCampoAjeno, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(DialogCruzarArchivosLayout.createSequentialGroup()
                                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel17)
                                    .addComponent(jLabel20))
                                .addGap(48, 48, 48)
                                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel_CampoAjeno)
                                    .addComponent(jLabel_ArchivoCruzar)))
                            .addComponent(jLabel21)
                            .addComponent(comboBoxModoCruzar, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(75, Short.MAX_VALUE))
        );
        DialogCruzarArchivosLayout.setVerticalGroup(
            DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DialogCruzarArchivosLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator8, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(jLabel_ArchivoBase))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(jLabel_CampoArchivoBase, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(comboBoxCampoBase, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(jLabel_ArchivoCruzar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(jLabel_CampoAjeno, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(comboBoxCampoAjeno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel21)
                .addGap(18, 18, 18)
                .addComponent(comboBoxModoCruzar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addGroup(DialogCruzarArchivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(buttonCancelarCruzarArchivo)
                    .addComponent(buttonAceptarCruzarArchivo))
                .addGap(23, 23, 23))
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanelMenuArchivo.setBackground(new java.awt.Color(56, 95, 135));
        jPanelMenuArchivo.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        buttonAbrirMenuArchivo.setText("Menu Archivo");
        buttonAbrirMenuArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonAbrirMenuArchivoActionPerformed(evt);
            }
        });

        buttonAbrirMenuCampos.setText("Menu Campos");
        buttonAbrirMenuCampos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonAbrirMenuCamposActionPerformed(evt);
            }
        });

        buttonSalirPrincipal.setText("Salir");
        buttonSalirPrincipal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonSalirPrincipalActionPerformed(evt);
            }
        });

        buttonAbrirMenuRegistros.setText("Menu Registros");
        buttonAbrirMenuRegistros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonAbrirMenuRegistrosActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Menú Principal");

        jSeparator1.setBackground(new java.awt.Color(0, 0, 0));

        buttonMenuIndices.setText("Menu Indices");
        buttonMenuIndices.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonMenuIndicesActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanelMenuArchivoLayout = new javax.swing.GroupLayout(jPanelMenuArchivo);
        jPanelMenuArchivo.setLayout(jPanelMenuArchivoLayout);
        jPanelMenuArchivoLayout.setHorizontalGroup(
            jPanelMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelMenuArchivoLayout.createSequentialGroup()
                .addGap(0, 92, Short.MAX_VALUE)
                .addGroup(jPanelMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelMenuArchivoLayout.createSequentialGroup()
                        .addComponent(buttonSalirPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelMenuArchivoLayout.createSequentialGroup()
                        .addGroup(jPanelMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanelMenuArchivoLayout.createSequentialGroup()
                                .addGap(25, 25, 25)
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 277, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanelMenuArchivoLayout.createSequentialGroup()
                                .addGap(51, 51, 51)
                                .addGroup(jPanelMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(buttonAbrirMenuArchivo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(buttonAbrirMenuCampos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(buttonAbrirMenuRegistros, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(buttonMenuIndices, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(73, 73, 73))))
        );
        jPanelMenuArchivoLayout.setVerticalGroup(
            jPanelMenuArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelMenuArchivoLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(buttonAbrirMenuArchivo)
                .addGap(18, 18, 18)
                .addComponent(buttonAbrirMenuCampos)
                .addGap(18, 18, 18)
                .addComponent(buttonAbrirMenuRegistros)
                .addGap(18, 18, 18)
                .addComponent(buttonMenuIndices)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 72, Short.MAX_VALUE)
                .addComponent(buttonSalirPrincipal)
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanelMenuArchivo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanelMenuArchivo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void buttonAbrirMenuArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonAbrirMenuArchivoActionPerformed
        DialogMenuArchivo.pack();
        DialogMenuArchivo.setLocationRelativeTo(this);
        DialogMenuArchivo.setTitle("Menu Archivo");
        DialogMenuArchivo.setVisible(true);
    }//GEN-LAST:event_buttonAbrirMenuArchivoActionPerformed

    //Abre el menu de campo del archivo abierto, si el registro tiene archivos activos los botones cambian apra que queden deshabilitados
    private void buttonAbrirMenuCamposActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonAbrirMenuCamposActionPerformed
        if (archivo == null) {
            JOptionPane.showMessageDialog(this, "Primero cree o abra un archivo.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        //los campos solo se pueden modificar mientras el archivo no tenga registros
        boolean editable = !archivo.getMetadata().tieneRegistrosActivos();
        buttonAgregarCampo1.setEnabled(editable);
        buttonRenombrarCampo1.setEnabled(editable);
        buttonCambiarTipo1.setEnabled(editable);
        buttonRecudirLong1.setEnabled(editable);
        buttonBorrarCampo1.setEnabled(editable);

        //llena la tabla con los cmapos del archivo y muestra el menu
        refreshTablaCampos();
        DialogMenuCampos.pack();
        DialogMenuCampos.setLocationRelativeTo(this);
        DialogMenuCampos.setTitle("Menu Campos: " + archivo.getMetadata().getNombreArchivo());
        DialogMenuCampos.setVisible(true);
    }//GEN-LAST:event_buttonAbrirMenuCamposActionPerformed

    /*
    Cambia el tipo del campo seleccionado
    Si el tiepo nuevo es texto, pide la longitud maxima y si es enum pide sus opciones
    */
    private void buttonCambiarTipo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCambiarTipo1ActionPerformed
        //campo de la fila seleccionado en la tabla
        Campo campo = campoSeleccionado();
        if (campo == null) {
            return;
        }
        //arma la lista de tipos disponibles para eligir
        Campo.Tipo[] tipos = Campo.Tipo.values();
        String[] strTipos = new String[tipos.length];
        for (int i = 0; i < tipos.length; i++) {
            strTipos[i] = tipos[i].name();
        }
        //pide el tipo nuevo, null si cancela
        Object tipoElegido = JOptionPane.showInputDialog(DialogMenuCampos, "Tipo nuevo para campo: " + campo.getNombre() + ": ", "Cambiar Tipo", JOptionPane.QUESTION_MESSAGE, null, strTipos, campo.getTipo().name());
        if (tipoElegido == null) {
            return;
        }
        Campo.Tipo tipoNuevo = Campo.Tipo.valueOf((String) tipoElegido);
        //solo el tipo texto lleva long max
        int longNueva = 0;
        if (tipoNuevo == Campo.Tipo.TEXTO) {
            String longTxt = JOptionPane.showInputDialog(DialogMenuCampos, "Campos de tipo texto deben tener una longitud máxima. Ingrese la nueva longitud: ", "Nueva Longitud", JOptionPane.INFORMATION_MESSAGE);
            if (longTxt == null) {
                return;
            }
            try {
                longNueva = Integer.parseInt(longTxt.trim());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(DialogMenuCampos, "La longitud debe ser un número entero.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }//if tipo texto
        //enum con opciones
        ArrayList<String> opciones = new ArrayList<>();
        if (tipoNuevo == Campo.Tipo.ENUM) {
            String txt = JOptionPane.showInputDialog(DialogMenuCampos, "Ingrese las opciones separadas por coma:", "Opciones Enum", JOptionPane.INFORMATION_MESSAGE);
            if (txt == null) {
                return;
            }
            for (String o : txt.split(",")) {
                if (!o.trim().isEmpty()) {
                    opciones.add(o.trim());
                }
            }
        }//if tipo enum
        //la metadata valida el cambio
        String mensaje = archivo.getMetadata().cambiarTipo(campo, tipoNuevo, longNueva, opciones);
        JOptionPane.showMessageDialog(DialogMenuCampos, mensaje);
        //si salio bien marca el archivo con cambios y actualiza la tabla
        if (!ContenidoMetadata.esError(mensaje)) {
            archivo.marcarCambios();
            refreshTablaCampos();
        }
    }//GEN-LAST:event_buttonCambiarTipo1ActionPerformed

    private void buttonSalirArchivo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSalirArchivo1ActionPerformed
        DialogMenuArchivo.dispose();
    }//GEN-LAST:event_buttonSalirArchivo1ActionPerformed

    private void buttonSalirPrincipalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSalirPrincipalActionPerformed
        if (!confirmarCambios()) {
            return;
        }
        System.exit(0);
    }//GEN-LAST:event_buttonSalirPrincipalActionPerformed

    private void buttonSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSalirActionPerformed
        DialogMenuCampos.dispose();
    }//GEN-LAST:event_buttonSalirActionPerformed
    //Boton crear, pide el nombre y la carpeta, politica fit y crea un archico nuevo sin campos
    private void buttonCrearArchivo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCrearArchivo1ActionPerformed
        if (!confirmarCambios()) {//si hay cambios sin guardar pregunta antes de reemplazar
            return;
        }
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        if (fc.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;//cancelo
        }
        java.io.File f = fc.getSelectedFile().getAbsoluteFile();//carpeta y nombre elegidos

        //la politica de reutilizacon de huecos se elige al crear
        ContenidoMetadata.PoliticaFit politica = elegirPolitica(ContenidoMetadata.PoliticaFit.FIRSTFIT);
        if (politica == null) {
            return;//cancelo
        }
        try {
            archivo = Archivo.crear(f.getParentFile(), quitarExtension(f.getName()));
        } catch (ArchivoException ex) {
            mostrarError(ex.getMessage());//nombre invalido, carpeta inexistente o archivo ya existente
            return;
        }
        archivo.getMetadata().setPoliticaFit(politica);//se guarda en la metadata
        actualizarBotonesArchivo(); //con archivo abierto, crear y abrir estan desabilitados
        JOptionPane.showMessageDialog(DialogMenuArchivo, "Archivo creado: " + archivo.getMetadata().getNombreArchivo() + "\nPolítica: " + archivo.getMetadata().getPoliticaFit() + "\nAhora agregue campos desde el Menú Campos.");
    }//GEN-LAST:event_buttonCrearArchivo1ActionPerformed

    private void buttonListarArchivo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonListarArchivo1ActionPerformed
        if (!confirmarCambios()) {
            return;
        }
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos Mini DBMS (*.dat)", "dat"));
        if (fc.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            archivo = Archivo.abrir(fc.getSelectedFile());
        } catch (ArchivoException ex) {
            mostrarError(ex.getMessage());
            return;
        }
        actualizarBotonesArchivo();
        JOptionPane.showMessageDialog(DialogMenuArchivo, "Archivo abierto: " + archivo.getMetadata().getNombreArchivo());
    }//GEN-LAST:event_buttonListarArchivo1ActionPerformed

    //Guarda el archivo
    private void buttonGuardarArchivo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonGuardarArchivo1ActionPerformed
        if (archivo == null) {
            JOptionPane.showMessageDialog(DialogMenuArchivo, "No hay archivo abierto.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (guardarArchivo()) {
            JOptionPane.showMessageDialog(DialogMenuArchivo, "Archivo guardado correctamente.");
        }
    }//GEN-LAST:event_buttonGuardarArchivo1ActionPerformed

    private void buttonCerrarArchivo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCerrarArchivo1ActionPerformed
        if (archivo == null) {
            JOptionPane.showMessageDialog(DialogMenuArchivo, "No hay archivo abierto.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!confirmarCambios()) {
            return;
        }
        archivo = null;
        actualizarBotonesArchivo();
        JOptionPane.showMessageDialog(DialogMenuArchivo, "Archivo cerrado.");
    }//GEN-LAST:event_buttonCerrarArchivo1ActionPerformed

    private void buttonCancelarAgregarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCancelarAgregarCampoActionPerformed
        DialogAgregarCampos.dispose();
    }//GEN-LAST:event_buttonCancelarAgregarCampoActionPerformed

    private void comboBoxTipoCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxTipoCampoActionPerformed
        actualizarLongitudMax();
    }//GEN-LAST:event_comboBoxTipoCampoActionPerformed

    //Abre el formulario para agregar un campo nuevo con los datos en blanco
    private void buttonAgregarCampo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonAgregarCampo1ActionPerformed
        txtFieldNombreCampo.setText("");
        comboBoxTipoCampo.setSelectedIndex(0);
        txtFieldLonMaxCampo.setText("");
        txtFieldValorDefectoCampos.setText("");
        EnumTexto.setText("");
        checkBoxLlavePrimCampo.setSelected(false);
        //la llave primaria solo se puede maracr si el archivo no tiene una
        checkBoxLlavePrimCampo.setEnabled(archivo.getMetadata().getLlavePrimaria() == null);
        checkBoxObligatorioCampo.setSelected(false);
        
        //muestra la longitud maxima o opciones de enum del tipo elegido
        actualizarLongitudMax();

        DialogAgregarCampos.pack();
        DialogAgregarCampos.setLocationRelativeTo(DialogMenuCampos);
        DialogAgregarCampos.setVisible(true);
    }//GEN-LAST:event_buttonAgregarCampo1ActionPerformed

    //Crea el campo con los datos del formulario y lo agrega a metadata
    //Si hay un error muestra el mensaje y deja el formulario abierto para corregirlo
    private void buttonAceptarAgregarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonAceptarAgregarCampoActionPerformed
        //Lee datos del formulario
        String nombre = txtFieldNombreCampo.getText().trim();
        Campo.Tipo tipo = Campo.Tipo.valueOf(((String) comboBoxTipoCampo.getSelectedItem()).toUpperCase());
        int longitud = 0;
        //campos de texto necesitan long maxima
        if (tipo == Campo.Tipo.TEXTO) {
            try {
                longitud = Integer.parseInt(txtFieldLonMaxCampo.getText());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "La longitud debe ser un número entero", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        //los campos enum necesitan opciones
        ArrayList<String> opciones = new ArrayList<>();
        if (tipo == Campo.Tipo.ENUM) {
            for (String linea : EnumTexto.getText().split(",")) {
                if (!linea.trim().isEmpty()) {
                    opciones.add(linea.trim());
                }
            }
            if (opciones.isEmpty()) {
                JOptionPane.showMessageDialog(DialogAgregarCampos, "Ingrese al menos dos opción.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        String valorDefecto = txtFieldValorDefectoCampos.getText();
        if (valorDefecto.isEmpty()) {
            valorDefecto = null;
        }
        
        // la metadata valida el campo y lo agrega
        Campo campoAgregar = new Campo(nombre, longitud, tipo, checkBoxObligatorioCampo.isSelected(), valorDefecto);
        campoAgregar.setOpciones(opciones);
        String mensaje = archivo.getMetadata().agregarCampo(campoAgregar, checkBoxLlavePrimCampo.isSelected());
        
        //muestra el resultado
        JOptionPane.showMessageDialog(DialogAgregarCampos, mensaje);
        if (!ContenidoMetadata.esError(mensaje)) {
            archivo.marcarCambios();
            refreshTablaCampos();
            DialogAgregarCampos.dispose();
        }
    }//GEN-LAST:event_buttonAceptarAgregarCampoActionPerformed

    //Cambia el nombre del campo seleccionado
    //Modifica solo la metadata
    private void buttonRenombrarCampo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonRenombrarCampo1ActionPerformed
        Campo campo = campoSeleccionado();
        if (campo == null) {
            return;
        }
        //nombre nuevo
        String nombreNuevo = JOptionPane.showInputDialog(DialogMenuCampos, "Ingrese el nombre nuevo para el campo " + campo.getNombre() + ": ", "Renombrar Campo", JOptionPane.INFORMATION_MESSAGE);
        if (nombreNuevo != null) {
            //metadata valida el nomrbre
            String mensaje = archivo.getMetadata().renombrarCampo(campo, nombreNuevo);
            JOptionPane.showMessageDialog(DialogMenuCampos, mensaje);
            //marca el archivo con cambios y actualiza la tabla
            if (!ContenidoMetadata.esError(mensaje)) {
                archivo.marcarCambios();
                refreshTablaCampos();
            }
        }
    }//GEN-LAST:event_buttonRenombrarCampo1ActionPerformed

    //Borra el camp seleccionado
    //Rechaza la llave primaria, si este tiene indice o llave foranea se eliminan
    private void buttonBorrarCampo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonBorrarCampo1ActionPerformed
        Campo campo = campoSeleccionado();
        if (campo == null) {
            return;
        }
        //confirma antes de borrar
        int respuesta = JOptionPane.showConfirmDialog(DialogMenuCampos, "¿Desea borrar el campo: " + campo.getNombre() + "?", "Confirmar Borrar", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        String mensaje = archivo.getMetadata().borrarCampo(campo);
        JOptionPane.showMessageDialog(DialogMenuCampos, mensaje);
        //si salio bien marca el archivo con cambios y actualiza la tabla
        if (!ContenidoMetadata.esError(mensaje)) {
            archivo.marcarCambios();
            refreshTablaCampos();
        }
    }//GEN-LAST:event_buttonBorrarCampo1ActionPerformed

    //Reduce la longitud maxima del campo de texto seleccionado
    //La longitud debe ser menor y el valor defecto debe caber ene lla
    private void buttonRecudirLong1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonRecudirLong1ActionPerformed
        Campo campo = campoSeleccionado();
        if (campo == null) {
            return;
        }
        //si no es texto
        if (campo.getTipo() != Campo.Tipo.TEXTO) {
            JOptionPane.showMessageDialog(DialogMenuCampos, "Solo los campos de texto tienen longitud máxima.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        //longitud nueva
        String strLongMax = JOptionPane.showInputDialog(DialogMenuCampos, "Ingrese la nueva longitud máxima de " + campo.getNombre() + ": ", "Nueva Longitud Máxima", JOptionPane.INFORMATION_MESSAGE);
        if (strLongMax == null) {
            return;//cancelar
        }
        int nuevaLongitud;
        try {
            nuevaLongitud = Integer.parseInt(strLongMax.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(DialogMenuCampos, "Longitud nueva invalida.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        //Se valida la longitud nueva
        String mensaje = archivo.getMetadata().reducirLongitud(campo, nuevaLongitud);
        JOptionPane.showMessageDialog(DialogMenuCampos, mensaje);
        if (!ContenidoMetadata.esError(mensaje)) { //marcar cambios
            archivo.marcarCambios();
            refreshTablaCampos();
        }

    }//GEN-LAST:event_buttonRecudirLong1ActionPerformed

    //Cambia el orden del arbol B del indice seleccionado
    //Orden nuevo queda en la metadata, hay que reconstruir para aplciar
    private void buttonCambiarOrIndiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCambiarOrIndiceActionPerformed
        Indice indice = indiceSeleccionado();
        if (indice == null) {
            return;
        }
        String strOrden = JOptionPane.showInputDialog(DialogMenuIndices, "Orden nuevo para " + indice.getCampo().getNombre() + ": ", String.valueOf(indice.getOrdenArbol()));
        if (strOrden == null) {
            return;
        }
        int orden;
        try {
            orden = Integer.parseInt(strOrden.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(DialogMenuIndices, "El orden debe ser un numero entero.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        //se valida el orden y lo guarda en el indice
        String mensaje = archivo.getMetadata().cambiarOrdenIndice(indice.getCampo(), orden);
        JOptionPane.showMessageDialog(DialogMenuIndices, mensaje);
        //si salio bien marca el archivo con cambios y actualiza
        if (!ContenidoMetadata.esError(mensaje)) {
            archivo.marcarCambios();
            refreshTablaIndices();
        }
    }//GEN-LAST:event_buttonCambiarOrIndiceActionPerformed

    //abre menu de indices con la lista de los indices
    private void buttonMenuIndicesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonMenuIndicesActionPerformed
        if (archivo == null) {
            JOptionPane.showMessageDialog(this, "Primero cree o abra un archivo.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        //lena la tabla y muestra el menu
        refreshTablaIndices();
        DialogMenuIndices.pack();
        DialogMenuIndices.setLocationRelativeTo(this);
        DialogMenuIndices.setTitle("Menu Indices: " + archivo.getMetadata().getNombreArchivo());
        DialogMenuIndices.setVisible(true);
    }//GEN-LAST:event_buttonMenuIndicesActionPerformed

    //Crea un indice par aun campo que no tiene
    //Pide el campo y el orden del arbolB (por defecto 6)
    private void buttonCrearIndiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCrearIndiceActionPerformed
        ArrayList<Campo> campos = archivo.getMetadata().getCampos();
        ArrayList<Campo> sinIndice = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            if (archivo.getMetadata().getIndicePorCampo(campos.get(i)) == null) {
                sinIndice.add(campos.get(i)); //arma la lista de campos sin indice
            }
        }
        if (sinIndice.isEmpty()) {
            JOptionPane.showMessageDialog(DialogMenuIndices, "Todos los campos ya tienen un indice", "Error", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        //campo a indexar
        Campo campo = (Campo) JOptionPane.showInputDialog(DialogMenuIndices, "Campo a indexar:", "Crear Indice", JOptionPane.QUESTION_MESSAGE, null, sinIndice.toArray(new Campo[0]), sinIndice.get(0));
        if (campo == null) {
            return;
        }
        
        //orden del arbol
        String strOrden = JOptionPane.showInputDialog(DialogMenuIndices, "Orden del arbol B:", String.valueOf(ContenidoMetadata.ORDEN_DEFECTO));
        if (strOrden == null) {
            return;
        }
        int orden;
        try {
            orden = Integer.parseInt(strOrden.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(DialogMenuIndices, "El orden debe ser un numero entero.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        //validar el orden
        String mensajerErr = archivo.getMetadata().crearIndice(campo, orden);
        JOptionPane.showMessageDialog(DialogMenuIndices, mensajerErr);
        if (!ContenidoMetadata.esError(mensajerErr)) { //marcar cambios y actualizar tabla
            archivo.marcarCambios();
            refreshTablaIndices();
        }

    }//GEN-LAST:event_buttonCrearIndiceActionPerformed
    
    //borra el indice seleccionado en la tabla
    //el indice de la llave primaria no se puede borrar
    private void buttonBorrarIndiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonBorrarIndiceActionPerformed
        Indice indice = indiceSeleccionado();
        if (indice == null) {
            return;
        }
        //confirmar eliminacion
        int respuesta = JOptionPane.showConfirmDialog(DialogMenuIndices, "¿Desea borrar el índice de " + indice.getCampo().getNombre() + "?", "Borrar Indice", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        
        //metadata quita el indice, el .idx se borra de disco al guardar
        String mensaje = archivo.getMetadata().borrarIndice(indice);
        JOptionPane.showMessageDialog(DialogMenuIndices, mensaje);
        if (!ContenidoMetadata.esError(mensaje)) { //marcar cambios y actualizar tabla
            archivo.marcarCambios();
            refreshTablaIndices();
        }
    }//GEN-LAST:event_buttonBorrarIndiceActionPerformed

    //cierra menu indices
    private void buttonSalirMenuIndicesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSalirMenuIndicesActionPerformed
        DialogMenuIndices.dispose();
    }//GEN-LAST:event_buttonSalirMenuIndicesActionPerformed

    private void buttonIntroducirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonIntroducirActionPerformed
        if (archivo == null) {
            return;
        }
        String[] valores = null;
        while (true) {
            valores = pedirValores("Introducir Registro - " + archivo.getMetadata().getNombreArchivo(), valores);
            if (valores == null) {
                return;
            }
            try {
                archivo.introducirRegistro(valores);
                JOptionPane.showMessageDialog(DialogMenuRegistros, "Registro introducido correctamente.");
                if (modoBusqueda) {
                    iniciarListadoPaginado();
                } else {
                    cargarPaginaActual();
                }
                return;
            } catch (ArchivoException ex) {
                JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_buttonIntroducirActionPerformed

    //Muestra el formulario para introducir o modificar un registro, una fila por campo
    private String[] pedirValores(String titulo, String[] previos) {
        ArrayList<Campo> campos = archivo.getMetadata().getCampos();
        Campo pk = archivo.getMetadata().getLlavePrimaria();//maracr llave primaria

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));//dos colmunas, etiqueta y caja
        JTextField[] cajas = new JTextField[campos.size()]; //una caja por campo

        for (int i = 0; i < cajas.length; i++) {
            Campo c = campos.get(i);
            //texto que indica si el campo es llave primaria, obligatorio u opcional
            String marca = (c == pk) ? " (llave primaria)"
                    : (c.isObligatorio() ? " (obligatorio)" : " (opcional)");
            //tipo del campo, en texto se agrega long max
            String tipoTxt = c.getTipo() == Campo.Tipo.TEXTO
                    ? "TEXTO(" + c.getLongitudMaxima() + ")"
                    : c.getTipo().name();

            panel.add(new JLabel(c.getNombre() + " [" + tipoTxt + "]" + marca + pista(c)));

            String inicial = "";
            if (previos != null && i < previos.length && previos[i] != null) {
                inicial = previos[i];
            } else if (c.getValorDefecto() != null) {
                inicial = c.getValorDefecto();
            }
            //campos fechas con calendario
            if (c.getTipo() == Campo.Tipo.FECHA) {
                JDateChooser dateChooser = new JDateChooser();
                dateChooser.setDateFormatString("yyyy-MM-dd");//mismo formato de Campo
                try {
                    dateChooser.setDate(java.sql.Date.valueOf(java.time.LocalDate.parse(inicial.trim())));
                } catch (Exception e) {
                    //fecha no valida, calendario vacio
                }
                //se guarda la caja de texto interna del calendario
                cajas[i] = (JTextField) dateChooser.getDateEditor().getUiComponent();
                panel.add(dateChooser); //anadir calendario
            } else {
                cajas[i] = new JTextField(inicial, 20);
                panel.add(cajas[i]);
            }
        }

        JScrollPane sp = new JScrollPane(panel); //scroll por los campos
        int ancho = Math.min(1100, panel.getPreferredSize().width + 30); //ajusta el ancho del contenido
        sp.setPreferredSize(new Dimension(ancho, Math.min(420, 50 + 34 * cajas.length)));
        if (JOptionPane.showConfirmDialog(DialogMenuRegistros, sp, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return null; //usuario cancelo
        }
        
        String[] valores = new String[cajas.length];
        for (int i = 0; i < valores.length; i++) {
            valores[i] = cajas[i].getText();
        }
        return valores;
    }
    
    //devuelve una ayuda corta para un campo
    private String pista(Campo c) {
        StringBuilder sb = new StringBuilder();
        switch (c.getTipo()) {
            case FECHA:
                sb.append(" [AAAA-MM-DD]");
                break;
            case BOOLEANO:
                sb.append(" [true/false]");
                break;
            case ENUM:
                sb.append(" ").append(c.getOpciones());
                break;
            default:
                break;
        }
        if (c.getValorDefecto() != null) {
            sb.append(" (defecto: ").append(c.getValorDefecto()).append(")");
        }
        return sb.toString();
    }
    
    //inicia el listado normal desde la primera pagina
    private void iniciarListadoPaginado() {
        modoBusqueda = false;
        ultimaBusqueda = null;
        if (modoCruce) {
            // si venía de un cruce, hay que volver a las columnas normales de la tabla
            modoCruce = false;
            archivoCruce = null;
            configurarColumnasTablaRegistros();
        }
        cursoresPagina.clear();
        cursoresPagina.add((long) ContenidoMetadata.INICIO_DATOS); //primera pagina empieza donde empiezan los datos
        paginaActual = 0;
        siguienteCursor = -1L;
        cargarPaginaActual();
    }
    
    /*
    Llena la tabla con la pagina actual segune l modo
    cruce (pide la página al archivo), búsqueda (lee los registros de la lista de offsets) o listado normal (lee desde un cursor)
    */
    private void cargarPaginaActual() {
        DefaultTableModel model = (DefaultTableModel) jTableRegistros.getModel();
        model.setRowCount(0); //vacia la tabla
        if (archivo == null) {
            return;
        }

        try {
            if (modoCruce && archivoCruce != null) {
                long cursor = cursoresPagina.get(paginaActual); //donde empieza la pagina
                Pagina p = archivo.cruzarPagina(archivoCruce, campoPropioCruce, campoAjenoCruce,
                        incluirSinCoincidenciaCruce, cursor, TAM_PAGINA);
                mostrarPaginaCruceEnTabla(p);
            } else if (modoBusqueda && ultimaBusqueda != null) {
                int total = ultimaBusqueda.offsets.size(); //resultados de busqueda
                int inicio = paginaActual * TAM_PAGINA; //primer resultado de esta pagina
                int fin = Math.min(inicio + TAM_PAGINA, total); //ultimo
                for (int i = inicio; i < fin; i++) {
                    String[] fila = archivo.leerRegistro(ultimaBusqueda.offsets.get(i));
                    model.addRow(fila);
                }
                int totalPags = Math.max(1, (int) Math.ceil((double) total / TAM_PAGINA));
                jLabelNumPagina.setText("Pagina: " + (paginaActual + 1) + "/" + totalPags);
                buttonAnterior.setEnabled(paginaActual > 0);
                buttonSiguiente.setEnabled(fin < total);
            } else {
                long cursor = cursoresPagina.get(paginaActual);
                Pagina p = archivo.listarPagina(cursor, TAM_PAGINA); //lee solo una pagina del .dat
                for (String[] fila : p.filas) {
                    model.addRow(fila);
                }
                siguienteCursor = p.siguiente; //-1 si no hay mas registros
                jLabelNumPagina.setText("Pagina: " + (paginaActual + 1));
                buttonAnterior.setEnabled(paginaActual > 0);
                buttonSiguiente.setEnabled(siguienteCursor >= 0);
            }
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //muestra en la tabla una pagina de resultados del cruce
    private void mostrarPaginaCruceEnTabla(Pagina p) {
        DefaultTableModel model = (DefaultTableModel) jTableRegistros.getModel();
        model.setRowCount(0);

        int colsBase = archivo.getMetadata().getCampos().size(); // las primeras columnas son del archivo abierto, el resto del otro
        for (String[] fila : p.filas) {
            if (incluirSinCoincidenciaCruce) {
                //si todas las columnas del otro estan vacias, el registro no tiene pareja
                boolean sinMatch = true;
                for (int i = colsBase; i < fila.length; i++) {
                    if (fila[i] != null && !fila[i].isEmpty()) {
                        sinMatch = false;
                        break;
                    }
                }
                if (sinMatch) {
                    for (int i = colsBase; i < fila.length; i++) {
                        fila[i] = "---"; //marca visual de sin coincidencia
                    }
                }
            }
            model.addRow(fila);
        }

        siguienteCursor = p.siguiente;
        int totalPags = Math.max(1, (int) Math.ceil((double) totalFilasCruce / TAM_PAGINA));
        jLabelNumPagina.setText("Pagina: " + (paginaActual + 1) + "/" + totalPags);
        buttonAnterior.setEnabled(paginaActual > 0);
        buttonSiguiente.setEnabled(siguienteCursor >= 0);
    }

    private void buttonCruzarArchivosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCruzarArchivosActionPerformed
        if (archivo == null) {
            return;
        }
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser(archivo.getCarpeta().toFile());
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos Mini DBMS (*.dat)", "dat"));
        if (fc.showOpenDialog(DialogMenuRegistros) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }

        Archivo otro;
        try {
            otro = Archivo.abrir(fc.getSelectedFile());
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (otro.getMetadata().getCampos().isEmpty()) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, "El archivo seleccionado no tiene campos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        archivoCruceTemporal = otro;
        jLabel_ArchivoBase.setText(archivo.getMetadata().getNombreArchivo());
        jLabel_ArchivoCruzar.setText(otro.getMetadata().getNombreArchivo());

        comboBoxCampoBase.removeAllItems();
        for (Campo c : archivo.getMetadata().getCampos()) {
            comboBoxCampoBase.addItem(c.getNombre());
        }

        comboBoxCampoAjeno.removeAllItems();
        for (Campo c : otro.getMetadata().getCampos()) {
            comboBoxCampoAjeno.addItem(c.getNombre());
        }

        // Preselecciona automáticamente si ambos archivos comparten un campo con el mismo nombre
        for (Campo cp : archivo.getMetadata().getCampos()) {
            Campo match = otro.getMetadata().buscarCampo(cp.getNombre());
            if (match != null) {
                comboBoxCampoBase.setSelectedItem(cp.getNombre());
                comboBoxCampoAjeno.setSelectedItem(match.getNombre());
                break;
            }
        }

        comboBoxModoCruzar.setSelectedIndex(0);
        actualizarEtiquetasCamposCruce();
        DialogCruzarArchivos.pack();
        DialogCruzarArchivos.setLocationRelativeTo(DialogMenuRegistros);
        DialogCruzarArchivos.setVisible(true);
    }//GEN-LAST:event_buttonCruzarArchivosActionPerformed

    private void buttonSalirRegistrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSalirRegistrosActionPerformed
        DialogMenuRegistros.dispose();
    }//GEN-LAST:event_buttonSalirRegistrosActionPerformed

    //Boton que abre el menu registros, valida que el archivo este listo, guarda y muestra el listado de registros
    private void buttonAbrirMenuRegistrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonAbrirMenuRegistrosActionPerformed
        if (archivo == null) {
            JOptionPane.showMessageDialog(this, "Primero cree o abra un archivo.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        //sin campos y sin llave primaria no se puede guardar ningun registro
        if (archivo.getMetadata().getCampos().isEmpty() || archivo.getMetadata().getLlavePrimaria() == null) {
            JOptionPane.showMessageDialog(this, "Defina los campos y la llave primaria antes de gestionar registros.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        //los registros se escriben directo en el .dat, asi que el archivo debe existir y estar guardado
        if (!Files.exists(archivo.rutaDat()) || archivo.hayCambios()) {
            if (!guardarArchivo()) {
                return;//fallo el guardado, no se abre el menu
            }
        }

        txtFieldBusqueda.setText("");
        configurarColumnasTablaRegistros(); //columnas = campos del archivo
        iniciarListadoPaginado(); //muestra la primera pagina

        DialogMenuRegistros.pack();
        DialogMenuRegistros.setLocationRelativeTo(this);
        DialogMenuRegistros.setTitle("Menú Registros: " + archivo.getMetadata().getNombreArchivo());
        DialogMenuRegistros.setVisible(true);;
    }//GEN-LAST:event_buttonAbrirMenuRegistrosActionPerformed

    private void buttonSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSiguienteActionPerformed
        if (archivo == null) {
            return;
        }
        if (modoBusqueda) {
            if (ultimaBusqueda != null && (paginaActual + 1) * TAM_PAGINA < ultimaBusqueda.offsets.size()) {
                paginaActual++;
                cargarPaginaActual();
            }
        } else if (siguienteCursor >= 0) {
            paginaActual++;
            if (paginaActual >= cursoresPagina.size()) {
                cursoresPagina.add(siguienteCursor);
            }
            cargarPaginaActual();
        }
    }//GEN-LAST:event_buttonSiguienteActionPerformed
    
    //Pide campo, tipo y valores, ejecuta la busqueda y muestra las metricas
    private void buttonBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonBuscarActionPerformed
        if (archivo == null) {
            return;
        }
        ArrayList<Campo> campos = archivo.getMetadata().getCampos();
        Campo pk = archivo.getMetadata().getLlavePrimaria();
        
        //ventana de busqueda
        JComboBox<Campo> comboCampo = new JComboBox<>(campos.toArray(new Campo[0]));//campo donde se busca
        if (pk != null) {
            comboCampo.setSelectedItem(pk);//por defecto la llave primaria
        }
        JComboBox<String> comboTipo = new JComboBox<>(new String[]{"Exacta", "Por Rango"});
        JTextField txtDesde = new JTextField(txtFieldBusqueda.getText().trim(), 16);//valor exacto o inicio del rango
        JTextField txtHasta = new JTextField(16); //fin del rango
        txtHasta.setEnabled(false); //hasta solo se usa en busqueda por rango

        //al cambiar el tipo se activa o desactiva la caja hasta
        comboTipo.addActionListener(e -> {
            boolean rango = comboTipo.getSelectedIndex() == 1;
            txtHasta.setEnabled(rango);
            if (!rango) {
                txtHasta.setText("");
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Campo:"));
        panel.add(comboCampo);
        panel.add(new JLabel("Tipo de búsqueda:"));
        panel.add(comboTipo);
        panel.add(new JLabel("Valor / Desde:"));
        panel.add(txtDesde);
        panel.add(new JLabel("Hasta (solo rango):"));
        panel.add(txtHasta);

        int op = JOptionPane.showConfirmDialog(DialogMenuRegistros, panel, "Buscar Registros",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op != JOptionPane.OK_OPTION) {
            return;//cancelo
        }

        Campo campo = (Campo) comboCampo.getSelectedItem();
        boolean esRango = comboTipo.getSelectedIndex() == 1;
        txtFieldBusqueda.setText(txtDesde.getText().trim()); //recuerda lo escrito para la proxima busqueda

        try {
            //el archivo decide si utiliza el indice o secuencial
            Busqueda b = esRango
                    ? archivo.buscarPorRango(campo, txtDesde.getText(), txtHasta.getText())
                    : archivo.buscarPorCampo(campo, txtDesde.getText());

            if (modoCruce) { //si la talba esta mostrando un cruce vuelve a las columnas normales
                modoCruce = false;
                archivoCruce = null;
                configurarColumnasTablaRegistros();
            }

            //la tabla pasa a mostrar los resultados, desde la primera pagina
            modoBusqueda = true;
            ultimaBusqueda = b;
            paginaActual = 0;
            cargarPaginaActual();
            
            //metricas, con indice se visitan nodos en el arbol, sin indice se leen registros del disco
            String metodo = b.usoIndice ? "Índice Árbol B" : "Secuencial";
            JOptionPane.showMessageDialog(DialogMenuRegistros,
                    "Resultados encontrados: " + b.offsets.size()
                    + "\nMétodo: " + metodo
                    + "\nRegistros leídos: " + b.registrosLeidos
                    + "\nNodos visitados: " + b.nodosVisitados
                    + "\nTiempo: " + String.format("%.3f", b.tiempoMs) + " ms (" + b.tiempoNs + " ns)", //3 decimales
                    "Métricas de Búsqueda", JOptionPane.INFORMATION_MESSAGE);
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonBuscarActionPerformed

    private void buttonModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonModificarActionPerformed
        if (archivo == null) {
            return;
        }
        try {
            int offset = pedirOffsetPorLlavePrimaria("Modificar Registro");
            if (offset < 0) {
                return;
            }
            String[] valores = archivo.leerRegistro(offset);
            while (true) {
                valores = pedirValores("Modificar Registro - " + archivo.getMetadata().getNombreArchivo(), valores);
                if (valores == null) {
                    return;
                }
                try {
                    archivo.modificarRegistro(offset, valores);
                    JOptionPane.showMessageDialog(DialogMenuRegistros, "Registro modificado correctamente.");
                    if (modoBusqueda) {
                        iniciarListadoPaginado();
                    } else {
                        cargarPaginaActual();
                    }
                    return;
                } catch (ArchivoException ex) {
                    JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonModificarActionPerformed

    private void buttonBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonBorrarActionPerformed
        if (archivo == null) {
            return;
        }
        try {
            int offset = pedirOffsetPorLlavePrimaria("Borrar Registro");
            if (offset < 0) {
                return;
            }
            String[] valores = archivo.leerRegistro(offset);
            Metadata.Campo campo = archivo.getMetadata().getLlavePrimaria();
            int ipk = archivo.getMetadata().getCampos().indexOf(campo);
            String valorPk = (ipk >= 0) ? valores[ipk] : "";
            int opcion = JOptionPane.showConfirmDialog(DialogMenuRegistros,
                    "¿Seguro que quiere borrar el registro (" + valorPk + ")?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }

            archivo.borrarRegistro(offset);
            JOptionPane.showMessageDialog(DialogMenuRegistros, "Registro eliminado correctamente.");

            if (modoBusqueda) {
                ultimaBusqueda.offsets.remove(Integer.valueOf(offset));
                int totalPags = Math.max(1, (int) Math.ceil((double) ultimaBusqueda.offsets.size() / TAM_PAGINA));
                if (paginaActual >= totalPags) {
                    paginaActual = totalPags - 1;
                }
            } else if (jTableRegistros.getRowCount() == 1 && paginaActual > 0) {
                paginaActual--;
            }
            cargarPaginaActual();
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonBorrarActionPerformed
    //Pide el valor de la llave primaria y busca el registro, se usa para modificar o borrar
    private int pedirOffsetPorLlavePrimaria(String titulo) throws ArchivoException {
        Campo pk = archivo.getMetadata().getLlavePrimaria();
        if (pk == null) {
            throw new ArchivoException("El archivo no tiene llave primaria definida.");
        }

        String valorPk = JOptionPane.showInputDialog(DialogMenuRegistros,
                "Ingrese el valor de " + pk.getNombre() + " (Llave Primaria):",
                titulo, JOptionPane.QUESTION_MESSAGE);
        if (valorPk == null) {
            return -1; // cancelo
        }
        if (valorPk.trim().isEmpty()) {
            JOptionPane.showMessageDialog(DialogMenuRegistros,
                    "Debe ingresar un valor para " + pk.getNombre() + ".",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return -1;
        }

        Busqueda b = archivo.buscarPorCampo(pk, valorPk.trim()); //usa el indice de la llave primaria
        if (b.offsets.isEmpty()) {
            JOptionPane.showMessageDialog(DialogMenuRegistros,
                    "No se encontró ningún registro con " + pk.getNombre() + " = " + valorPk.trim(),
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
            return -1;
        }
        return b.offsets.get(0); //la llave primara es unica, solo hay un resultado
    }

    private void buttonListarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonListarActionPerformed
        if (archivo == null) {
            return;
        }
        txtFieldBusqueda.setText("");
        iniciarListadoPaginado();
    }//GEN-LAST:event_buttonListarActionPerformed

    //Lee un csv y lo inserta fila por fila, mostrando cuales entraron y cuales fallaron
    private void buttonCargarRegistroPruebaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCargarRegistroPruebaActionPerformed
        if (archivo == null) {
            return;
        }
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos CSV", "csv"));
        if (fc.showOpenDialog(DialogMenuRegistros) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return; //cancelo
        }
        long t0 = System.nanoTime(); //inicio del cronometro para mostrar cuanto tardo la carga
        //cursor de espera mientras carga
        DialogMenuRegistros.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            Metadata.ResumenCarga r = archivo.cargarCSV(fc.getSelectedFile());
            //mensaje con resumen
            String msg = "Insertados: " + r.insertados
                    + "\nRechazados: " + r.rechazados
                    + "\nTiempo: " + String.format("%.2f", (System.nanoTime() - t0) / 1_000_000_000.0) + " s";
            if (!r.errores.isEmpty()) {
                msg += "\n\nPrimeros errores:";
                for (int i = 0; i < Math.min(10, r.errores.size()); i++) { //primeros 10 errores
                    msg += "\n" + r.errores.get(i);
                }
            }
            //advertencia si hubo filas rechazadas
            JOptionPane.showMessageDialog(DialogMenuRegistros, msg, "Carga de registros",
                    r.rechazados == 0 ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        } catch (ArchivoException ex) {
            //error que impidio la carga completa
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            DialogMenuRegistros.setCursor(java.awt.Cursor.getDefaultCursor());//restaura cursor
        }
        txtFieldBusqueda.setText("");
        iniciarListadoPaginado();//refresca la tabla con registros cargados
    }//GEN-LAST:event_buttonCargarRegistroPruebaActionPerformed

    private void buttonAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonAnteriorActionPerformed
        if (archivo == null || paginaActual <= 0) {
            return;
        }
        paginaActual--;
        cargarPaginaActual();
    }//GEN-LAST:event_buttonAnteriorActionPerformed
    
    //Cambia la politica fit del archivo abierto
    private void buttonPoliticaFitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonPoliticaFitActionPerformed
        if (archivo == null) {
            return;
        }
        //el combo en la politica actual
        ContenidoMetadata m = archivo.getMetadata();
        ContenidoMetadata.PoliticaFit nueva = elegirPolitica(m.getPoliticaFit());
        if (nueva == null || nueva == m.getPoliticaFit()) {
            return; //cancelo o se eligio la misma
        }

        try {
            archivo.cambiarPoliticaFit(nueva);//archivo aplica la nueva politica
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuArchivo, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(DialogMenuArchivo, "Política cambiada a " + nueva);
    }//GEN-LAST:event_buttonPoliticaFitActionPerformed
    
    //Dispara al abrir la flecha del arbol, cargando sus hijos reales
    private void jTreeArbolBTreeExpanded(javax.swing.event.TreeExpansionEvent evt) {//GEN-FIRST:event_jTreeArbolBTreeExpanded
        //el utlimo componete del camino es el nodo que se acaba de abrir
        cargarHijos((DefaultMutableTreeNode) evt.getPath().getLastPathComponent());
    }//GEN-LAST:event_jTreeArbolBTreeExpanded
   
    //cerrar ventana del arbolB
    private void jButtonCerrarArbolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonCerrarArbolActionPerformed
        DialogVisualArbolB.dispose();
    }//GEN-LAST:event_jButtonCerrarArbolActionPerformed

    //Elige un indice y abre la ventana con el arbol
    private void buttonVisualizarArbolBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonVisualizarArbolBActionPerformed
        if (archivo == null) {
            return;
        }
        Indice indice = elegirIndice(); //elegir indice
        if (indice == null) {
            return; //cancelo o no hay indices
        }
        try {
            arbolBVista = archivo.getArbol(indice); //arbol cargado (se crea vacio)
            DialogVisualArbolB.setTitle("Árbol B - " + indice.getCampo().getNombre());
            refreshVistaArbol(); //dibuja la raiz con los primeros niveles abeirtos
            labelIndiceMostrandoVisualArbolB.setText("Indice: " + indice.getCampo().getNombre());
            DialogVisualArbolB.pack(); //ajusta el tamano de la ventana a su contenido
            DialogVisualArbolB.setLocationRelativeTo(this); // se centra despues de tener su tamano
            DialogVisualArbolB.setVisible(true);
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuIndices, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonVisualizarArbolBActionPerformed

    private void buttonVisualizarAvailListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonVisualizarAvailListActionPerformed
        if (archivo == null) {
            return;
        }
        try {
            JOptionPane.showMessageDialog(DialogMenuRegistros, archivo.obtenerResumenAvailList(),
                    "Avail List", JOptionPane.INFORMATION_MESSAGE);
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonVisualizarAvailListActionPerformed

    private void comboBoxCampoBaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxCampoBaseActionPerformed
        actualizarEtiquetasCamposCruce();
    }//GEN-LAST:event_comboBoxCampoBaseActionPerformed

    private void buttonAceptarCruzarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonAceptarCruzarArchivoActionPerformed
        if (archivo == null || archivoCruceTemporal == null
                || comboBoxCampoBase.getSelectedItem() == null
                || comboBoxCampoAjeno.getSelectedItem() == null) {
            return;
        }

        Campo propio = archivo.getMetadata().buscarCampo(comboBoxCampoBase.getSelectedItem().toString());
        Campo ajeno = archivoCruceTemporal.getMetadata().buscarCampo(comboBoxCampoAjeno.getSelectedItem().toString());

        String err = archivo.validarCruce(archivoCruceTemporal, propio, ajeno);
        if (!err.isEmpty()) {
            JOptionPane.showMessageDialog(DialogCruzarArchivos, err, "Campos incompatibles", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean incluirSinCoincidenciaTemp = (comboBoxModoCruzar.getSelectedIndex() == 1);

        try {
            // 1. Ejecutar el cruce y medir métricas antes de pedir archivo de salida
            long t0 = System.nanoTime();
            Pagina primera = archivo.cruzarPagina(archivoCruceTemporal, propio, ajeno,
                    incluirSinCoincidenciaTemp, ContenidoMetadata.INICIO_DATOS, TAM_PAGINA);

            int filasTotales = primera.filas.size();
            int totalLeidos = primera.registrosLeidos;
            int totalNodos = primera.nodosVisitados;

            long cur = primera.siguiente;
            while (cur >= 0) {
                Pagina resto = archivo.cruzarPagina(archivoCruceTemporal, propio, ajeno,
                        incluirSinCoincidenciaTemp, cur, 500);
                filasTotales += resto.filas.size();
                totalLeidos += resto.registrosLeidos;
                totalNodos += resto.nodosVisitados;
                cur = resto.siguiente;
            }
            double ms = (System.nanoTime() - t0) / 1_000_000.0;

            // 2. Validar que exista al menos 1 registro resultante antes de crear el archivo
            if (filasTotales == 0) {
                JOptionPane.showMessageDialog(
                        DialogCruzarArchivos,
                        "El cruce dio 0 registros asociados. No se generará ningún archivo.",
                        "Sin coincidencias",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // 3. Activar modo cruce en la tabla principal y cerrar el diálogo de selección
            modoBusqueda = false;
            ultimaBusqueda = null;
            modoCruce = true;
            archivoCruce = archivoCruceTemporal;
            campoPropioCruce = propio;
            campoAjenoCruce = ajeno;
            incluirSinCoincidenciaCruce = incluirSinCoincidenciaTemp;
            totalFilasCruce = filasTotales;

            DialogCruzarArchivos.dispose();
            configurarColumnasTablaCruce(archivoCruce);
            cursoresPagina.clear();
            cursoresPagina.add((long) ContenidoMetadata.INICIO_DATOS);
            paginaActual = 0;
            siguienteCursor = -1L;
            cargarPaginaActual();
            mostrarPaginaCruceEnTabla(primera);

            // 4. Pedir carpeta y nombre de destino con JFileChooser
            java.io.File carpetaInicial = archivo.getCarpeta().toFile();
            String nombreSugerido = archivo.getMetadata().getNombreArchivo() + "_"
                    + archivoCruce.getMetadata().getNombreArchivo() + ".dat";

            java.io.File carpetaDestino = null;
            String nombreBase = null;

            while (true) {
                javax.swing.JFileChooser fc = new javax.swing.JFileChooser(carpetaInicial);
                fc.setDialogTitle("Guardar archivo del cruce (.dat)");
                fc.setSelectedFile(new java.io.File(carpetaInicial, nombreSugerido));
                fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de datos (*.dat)", "dat"));

                if (fc.showSaveDialog(DialogMenuRegistros) != javax.swing.JFileChooser.APPROVE_OPTION) {
                    JOptionPane.showMessageDialog(DialogMenuRegistros,
                            "Total de filas resultantes: " + totalFilasCruce
                            + "\nRegistros leídos: " + totalLeidos
                            + "\nNodos Árbol B visitados: " + totalNodos
                            + "\nTiempo total: " + String.format("%.3f", ms) + " ms",
                            "Métricas de Cruce", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                java.io.File seleccionado = fc.getSelectedFile();
                carpetaInicial = (seleccionado.getParentFile() != null)
                        ? seleccionado.getParentFile()
                        : archivo.getCarpeta().toFile();

                String nombreIngresado = seleccionado.getName().trim();
                if (nombreIngresado.toLowerCase().endsWith(".dat")) {
                    nombreIngresado = nombreIngresado.substring(0, nombreIngresado.length() - 4);
                }

                String errNombre = Archivo.validarNombreBase(nombreIngresado);
                if (!errNombre.isEmpty()) {
                    JOptionPane.showMessageDialog(DialogMenuRegistros, errNombre, "Nombre inválido", JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                if (java.nio.file.Files.exists(carpetaInicial.toPath().resolve(nombreIngresado + ".dat"))) {
                    JOptionPane.showMessageDialog(DialogMenuRegistros,
                            "Ya existe '" + nombreIngresado + ".dat' en esa carpeta. Elija otro nombre.",
                            "Nombre duplicado", JOptionPane.WARNING_MESSAGE);
                    nombreSugerido = nombreIngresado + ".dat";
                    continue;
                }

                carpetaDestino = carpetaInicial;
                nombreBase = nombreIngresado;
                break;
            }

            // 5. Generar el .dat y su .idx en la carpeta elegida
            Archivo generado = archivo.generarArchivoCruce(
                    archivoCruce,
                    campoPropioCruce,
                    campoAjenoCruce,
                    incluirSinCoincidenciaCruce,
                    carpetaDestino,
                    nombreBase
            );

            JOptionPane.showMessageDialog(DialogMenuRegistros,
                    "Archivo generado: " + generado.getMetadata().getNombreArchivo() + ".dat"
                    + "\nTotal de filas resultantes: " + totalFilasCruce
                    + "\nRegistros leídos: " + totalLeidos
                    + "\nNodos Árbol B visitados: " + totalNodos
                    + "\nTiempo total: " + String.format("%.3f", ms) + " ms",
                    "Métricas de Cruce", JOptionPane.INFORMATION_MESSAGE);
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonAceptarCruzarArchivoActionPerformed
    //Arma las columnas de la tabla del cruce, las del archivo abierto seguidas de las del otro
    private void configurarColumnasTablaCruce(Archivo otro) {
        ArrayList<Campo> c1 = archivo.getMetadata().getCampos(); //campos del archivo abierto
        ArrayList<Campo> c2 = otro.getMetadata().getCampos(); // campos del otro archivo
        String n1 = archivo.getMetadata().getNombreArchivo();
        String n2 = otro.getMetadata().getNombreArchivo();

        String[] columnas = new String[c1.size() + c2.size()];
        for (int i = 0; i < c1.size(); i++) {
            columnas[i] = n1 + "." + c1.get(i).getNombre();
        }
        for (int i = 0; i < c2.size(); i++) {
            columnas[c1.size() + i] = n2 + "." + c2.get(i).getNombre();
        }

        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; //la tabla solo es de lectura
            }
        };
        jTableRegistros.setModel(model);
        jTableRegistros.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF); //scroll horizontal por las columnas
        for (int i = 0; i < jTableRegistros.getColumnCount(); i++) {
            jTableRegistros.getColumnModel().getColumn(i).setPreferredWidth(120);
        }
    }
    private void buttonCancelarCruzarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCancelarCruzarArchivoActionPerformed
        archivoCruceTemporal = null;
        DialogCruzarArchivos.dispose();
    }//GEN-LAST:event_buttonCancelarCruzarArchivoActionPerformed

    private void txtFieldLonMaxCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFieldLonMaxCampoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFieldLonMaxCampoActionPerformed

    private void EnumTextoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EnumTextoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_EnumTextoActionPerformed

    private void comboBoxCampoAjenoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxCampoAjenoActionPerformed
        actualizarEtiquetasCamposCruce();
    }//GEN-LAST:event_comboBoxCampoAjenoActionPerformed

    private void comboBoxModoCruzarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxModoCruzarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comboBoxModoCruzarActionPerformed

    private void buttonVisualizarMapaArchivosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonVisualizarMapaArchivosActionPerformed
        if (archivo == null) {
            JOptionPane.showMessageDialog(this, "Abra o cree un archivo primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            JOptionPane.showMessageDialog(
                    this,
                    archivo.obtenerEstadisticasArchivo(),
                    "Estadísticas del Archivo",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (ArchivoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonVisualizarMapaArchivosActionPerformed

    private void buttonLlaveForaneaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonLlaveForaneaActionPerformed
        if (archivo == null) {
            return;
        }
        java.util.ArrayList<Metadata.Campo> campos = archivo.getMetadata().getCampos();
        if (campos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue campos primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 1. Elegir campo local
        String[] nombresCampos = new String[campos.size()];
        for (int i = 0; i < campos.size(); i++) {
            nombresCampos[i] = campos.get(i).getNombre();
        }
        String elegido = (String) JOptionPane.showInputDialog(
                this,
                "Seleccione el campo que será llave foránea:",
                "Declarar Llave Foránea",
                JOptionPane.QUESTION_MESSAGE,
                null,
                nombresCampos,
                nombresCampos[0]
        );
        if (elegido == null) {
            return;
        }
        Metadata.Campo campoLocal = archivo.getMetadata().buscarCampo(elegido);

        // 2. Elegir archivo .dat referenciado
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser(archivo.getCarpeta().toFile());
        fc.setDialogTitle("Seleccione el archivo .dat referenciado (Padre)");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de datos (*.dat)", "dat"));
        if (fc.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            archivo.declararLlaveForanea(campoLocal, fc.getSelectedFile());
            Metadata.LlaveForanea fk = archivo.getMetadata().getLlaveForaneaPorCampo(campoLocal);
            JOptionPane.showMessageDialog(
                    this,
                    "Llave foránea declarada correctamente:\n"
                    + archivo.getMetadata().getNombreArchivo() + "." + fk.toString(),
                    "Integridad Referencial",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Metadata.ArchivoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonLlaveForaneaActionPerformed

    private void menuItemExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuItemExportarExcelActionPerformed
        exportarVistaActual(true);
    }//GEN-LAST:event_menuItemExportarExcelActionPerformed

    private void menuItemExportarJSONActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuItemExportarJSONActionPerformed
        exportarVistaActual(false);
    }//GEN-LAST:event_menuItemExportarJSONActionPerformed

    //Exporta lo que se muestra en la tabla a CSV o JSON
    private void exportarVistaActual(boolean esExcel) {
        if (archivo == null) {
            JOptionPane.showMessageDialog(this, "Abra o cree un archivo primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Define extensión y sufijo del nombre sugerido según lo que se está visualizando
        String ext = esExcel ? "csv" : "json";
        String sufijo = modoCruce ? "_cruce" : (modoBusqueda ? "_busqueda" : "");
        String nombreSugerido = archivo.getMetadata().getNombreArchivo() + sufijo + "." + ext;

        // Configura el selector de archivo en la misma carpeta del proyecto
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser(archivo.getCarpeta().toFile());
        fc.setDialogTitle(esExcel ? "Exportar para Excel (.csv)" : "Exportar a JSON (.json)");
        fc.setSelectedFile(new java.io.File(archivo.getCarpeta().toFile(), nombreSugerido));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                esExcel ? "Archivo CSV para Excel (*.csv)" : "Archivo JSON (*.json)", ext));

        if (fc.showSaveDialog(DialogMenuRegistros) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return; // El usuario canceló el diálogo
        }

        // Asegura que el archivo termine con .csv o .json aunque el usuario no escriba la extensión
        java.io.File destino = fc.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith("." + ext)) {
            destino = new java.io.File(destino.getParentFile(), destino.getName() + "." + ext);
        }

        try {
            int exportados;
            String origenTexto;

            // Caso 1: La tabla tiene activo el resultado de un cruce
            if (modoCruce && archivoCruce != null) {
                origenTexto = "resultado de cruce";
                exportados = esExcel
                        ? archivo.exportarCruceExcel(destino, archivoCruce, campoPropioCruce, campoAjenoCruce, incluirSinCoincidenciaCruce)
                        : archivo.exportarCruceJSON(destino, archivoCruce, campoPropioCruce, campoAjenoCruce, incluirSinCoincidenciaCruce);

                // Caso 2: La tabla tiene activo el resultado de una búsqueda
            } else if (modoBusqueda && ultimaBusqueda != null) {
                origenTexto = "resultado de búsqueda";
                java.util.List<String[]> filasBusqueda = obtenerTodasLasFilasDeBusqueda();
                exportados = esExcel
                        ? archivo.exportarBusquedaExcel(destino, filasBusqueda)
                        : archivo.exportarBusquedaJSON(destino, filasBusqueda);

                // Caso 3: Vista normal del archivo completo
            } else {
                origenTexto = "archivo completo";
                exportados = esExcel
                        ? archivo.exportarCompletoExcel(destino)
                        : archivo.exportarCompletoJSON(destino);
            }

            JOptionPane.showMessageDialog(
                    DialogMenuRegistros,
                    "Exportación completada (" + origenTexto + ").\n"
                    + "Registros exportados: " + exportados + "\n"
                    + "Ubicación: " + destino.getAbsolutePath(),
                    "Exportar datos",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Metadata.ArchivoException ex) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, ex.getMessage(), "Error al exportar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private java.util.List<String[]> obtenerTodasLasFilasDeBusqueda() throws Metadata.ArchivoException {
        if (ultimaBusqueda == null || ultimaBusqueda.offsets == null) {
            return new java.util.ArrayList<>();
        }
        return archivo.leerRegistrosPorOffsets(ultimaBusqueda.offsets);
    }
    //Actualiza los textos que muestran el nombre y tipo de campo elegido en cada combo del dialogo del cruce
    private void actualizarEtiquetasCamposCruce() {
        if (archivo != null && comboBoxCampoBase.getSelectedItem() != null) {
            Campo cBase = archivo.getMetadata().buscarCampo(comboBoxCampoBase.getSelectedItem().toString());
            if (cBase != null) {
                jLabel_CampoArchivoBase.setText(cBase.getNombre() + " [" + cBase.getTipo().name() + "]");
            }
        }
        if (archivoCruceTemporal != null && comboBoxCampoAjeno.getSelectedItem() != null) {
            Campo cAjeno = archivoCruceTemporal.getMetadata().buscarCampo(comboBoxCampoAjeno.getSelectedItem().toString());
            if (cAjeno != null) {
                jLabel_CampoAjeno.setText(cAjeno.getNombre() + " [" + cAjeno.getTipo().name() + "]");
            }
        }
    }

    //Arma las columnas de la tabla de registros con los nombres de los campos del archivo
    private void configurarColumnasTablaRegistros() {
        ArrayList<Campo> campos = archivo.getMetadata().getCampos();
        String[] columnas = new String[campos.size()];
        for (int i = 0; i < campos.size(); i++) {
            columnas[i] = campos.get(i).getNombre();
        }
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; //no se edita la tabla
            }
        };
        jTableRegistros.setModel(model);
        jTableRegistros.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        jTableRegistros.setRowSelectionAllowed(false);
    }
    
    //llena la tabla de indices con los datos de la metadata
    private void refreshTablaIndices() {
        DefaultTableModel model = (DefaultTableModel) tablaIndices.getModel();
        model.setRowCount(0);
        if (archivo == null) {
            return;
        }
        ArrayList<Indice> indices = archivo.getMetadata().getIndices();
        for (int i = 0; i < indices.size(); i++) {
            Indice indice = indices.get(i);
            Vector<Object> row = new Vector<>(); //fila nueva de la tabla
            row.add(indice.getCampo().getNombre());
            row.add(indice.getOrdenArbol());
            row.add(indice.getNombreArchivo());
            model.addRow(row);
        }
    }

    //Guarda el archivo abierto (metadata o indices)
    //False si fallo
    private boolean guardarArchivo() {
        if (archivo == null) {
            return true;
        }
        try {
            archivo.guardar();
        } catch (ArchivoException ex) {
            mostrarError(ex.getMessage());
            return false;
        }

        return true;
    }

    //Muestra un mensaje de error en una ventana
    private void mostrarError(String msg) {
        javax.swing.JOptionPane.showMessageDialog(this, msg, "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }

    //Quita la extension .meta o .dat de un archivo
    private static String quitarExtension(String n) {
        if (n.endsWith(".meta")) {
            return n.substring(0, n.length() - 5);
        }
        if (n.endsWith(".dat")) {
            return n.substring(0, n.length() - 4);
        }
        return n;
    }

    //Antes de cerrar, abrir u otro archivo, revisa si hay cambios sin guardar
    //True si se puede continuar, false si el usairo cancelo o fallo el guardado
    private boolean confirmarCambios() {
        if (archivo == null || !archivo.hayCambios()) {
            return true;
        }
        int r = javax.swing.JOptionPane.showConfirmDialog(this,
                "Hay cambios sin guardar. ¿Guardar antes de continuar?", "Cambios sin guardar",
                javax.swing.JOptionPane.YES_NO_CANCEL_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        if (r == javax.swing.JOptionPane.YES_OPTION) {
            return guardarArchivo();
        }
        return r == javax.swing.JOptionPane.NO_OPTION; //no = descartar y continuar, cancelar = quedarse
    }

    //Llena la tabla de campos con la metadata
    private void refreshTablaCampos() {
        DefaultTableModel model = (DefaultTableModel) tablaCampos.getModel();
        model.setRowCount(0);
        if (archivo == null) {
            return;
        }
        Campo llavePrimaria = archivo.getMetadata().getLlavePrimaria();
        ArrayList<Campo> campos = archivo.getMetadata().getCampos();
        for (int i = 0; i < campos.size(); i++) {
            Campo campo = campos.get(i);
            Vector<Object> row = new Vector<>(); //una fila de la tabla
            row.add(campo.getNombre());
            //enum se muestan las opciones
            row.add(campo.getTipo() == Campo.Tipo.ENUM ? "ENUM " + campo.getOpciones() : campo.getTipo().name());
            //longitud si es texto
            row.add(campo.getTipo() == Campo.Tipo.TEXTO ? String.valueOf(campo.getLongitudMaxima()) : "-");
            row.add(campo.isObligatorio());
            row.add(campo == llavePrimaria);
            row.add(campo.getValorDefecto() == null ? "-" : campo.getValorDefecto());
            model.addRow(row);
        }
    }//refresh tabla campos

    //devuelve el campo de la fila seleccionada en la tabla de campos, null si no hay ninguno
    private Campo campoSeleccionado() {
        int fila = tablaCampos.getSelectedRow(); // -1 = no hay final seleccionada
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un campo para realizar esta acción.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return archivo.getMetadata().getCampos().get(fila); //la fila coincide con la posicion en la metadata
    }
    //Aplica solo en texto y las opciones solo en enum
    private void actualizarLongitudMax() {
        String t = (String) comboBoxTipoCampo.getSelectedItem();
        boolean esTexto = "Texto".equals(t);
        boolean esEnum = "Enum".equals(t);

        jLabel8.setVisible(esTexto);
        txtFieldLonMaxCampo.setVisible(esTexto);
        txtFieldLonMaxCampo.setEnabled(esTexto);
        if (!esTexto) {
            txtFieldLonMaxCampo.setText("");
        }

        EnumTexto.setVisible(esEnum);
        EnumTexto.setEnabled(esEnum);
        if (!esEnum) {
            EnumTexto.setText("");
        }
        //redibuja el dialogo y ajusta su tamano a lo visible
        DialogAgregarCampos.getContentPane().revalidate();
        DialogAgregarCampos.getContentPane().repaint();
        if (DialogAgregarCampos.isVisible()) {
            DialogAgregarCampos.pack();
        }
    }

    //Devuelve el indice de la fila seleccionada en la tabla de indices, si no hay ninguna avisa y devuelve null
    private Indice indiceSeleccionado() {
        int fila = tablaIndices.getSelectedRow(); //-1 si no hay fila seleccionada
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un indice para realizar esta acción.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return archivo.getMetadata().getIndices().get(fila);
    }

    //Pregunta que indice visualizar, si el archivo solo tiene uno, avisa y lo usa directo
    private Indice elegirIndice() {
        java.util.ArrayList<Indice> indices = archivo.getMetadata().getIndices();
        if (indices.isEmpty()) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, "El archivo no tiene índices.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (indices.size() == 1) {
            JOptionPane.showMessageDialog(DialogMenuRegistros, "El archivo solamente tiene un indice.\nMostrando el indice: " + indices.get(0).getCampo().getNombre(), "Visualizacion ArbolB", JOptionPane.WARNING_MESSAGE);
            return indices.get(0);
        }
        JComboBox<String> combo = new JComboBox<>(); //un elemnto por indice, con el nombre de su campo
        for (Indice indice : indices) {
            combo.addItem(indice.getCampo().getNombre());
        }
        int op = JOptionPane.showConfirmDialog(DialogMenuRegistros, combo, "Indice a visualizar", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (op != JOptionPane.OK_OPTION) {
            return null; //cancelo
        }
        return indices.get(combo.getSelectedIndex()); //el combo tiene el mismo orden que la lista
    }

    //Miesta un combo box con las politicas fit
    private ContenidoMetadata.PoliticaFit elegirPolitica(ContenidoMetadata.PoliticaFit actual) {
        JComboBox<ContenidoMetadata.PoliticaFit> combo = new JComboBox<>(ContenidoMetadata.PoliticaFit.values());
        combo.setSelectedItem(actual); // arranca en la política actual
        int op = JOptionPane.showConfirmDialog(null, combo, "Política de reutilización de huecos", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (op != JOptionPane.OK_OPTION) {
            return null;
        }
        return (ContenidoMetadata.PoliticaFit) combo.getSelectedItem();
    }

    //Crea la linea del JTree para un nodo del arbol B
    //Si el nodo tiene hijos le agrega un hijo falso "-" solo para que aparezca la flecha de expandir
    //los hijos reales se cargan cuando el usuario lo abre
    private DefaultMutableTreeNode crearNodoArbol(NodoB nodo, int nivel) {
        DefaultMutableTreeNode treeNode = new DefaultMutableTreeNode(new ItemArbol(nodo, nivel));
        if (!nodo.isEsHoja()) {
            treeNode.add(new DefaultMutableTreeNode("-")); //marcador, se remplzada en cargar hijos
        }
        return treeNode;
    }

    //Cambia el hijo falose "-" por los hijos reales
    private void cargarHijos(DefaultMutableTreeNode treeNode) {
        if (!(treeNode.getUserObject() instanceof ItemArbol) || treeNode.getChildCount() == 0) {
            return;
        }
        ItemArbol item = (ItemArbol) treeNode.getUserObject();
        DefaultMutableTreeNode primero = (DefaultMutableTreeNode) treeNode.getFirstChild();
        //si es hoja o el primer hijo es un nodo real no hay nada que cargar
        if (item.getNodo().isEsHoja() || primero.getUserObject() instanceof ItemArbol) {
            return;
        }

        treeNode.removeAllChildren(); //quita el marcador
        for (int i = 0; i <= item.getNodo().getCantidadLlaves(); i++) {
            treeNode.add(crearNodoArbol(item.getNodo().getHijos()[i], item.getNivel() + 1));
        }
        ((DefaultTreeModel) jTreeArbolB.getModel()).nodeStructureChanged(treeNode);//abisa que el JTree cambio
    }
    
    //Dbuja la vista del arbol B, crea raiz, escribe el orden, niveles y llaves
    private void refreshVistaArbol() {
        if (arbolBVista == null) {
            return;
        }
        DefaultMutableTreeNode raiz = crearNodoArbol(arbolBVista.getRaiz(), 0);
        jTreeArbolB.setModel(new DefaultTreeModel(raiz));
        txtAreaInfoVisualizarArbolB.setText("Orden: " + arbolBVista.getGrado() + "\nNiveles: " + arbolBVista.altura() + "\nLlaves: " + arbolBVista.getRaiz().contarLlaves());
        cargarHijos(raiz);//hijos de la raiz
        for (int i = 0; i < raiz.getChildCount(); i++) {
            DefaultMutableTreeNode hijo = (DefaultMutableTreeNode) raiz.getChildAt(i);
            cargarHijos(hijo); //nietos de la raiz
            jTreeArbolB.expandPath(new TreePath(hijo.getPath()));//abre el hijo
        }
        //expandPath deja el scroll abajo
        javax.swing.SwingUtilities.invokeLater(() -> jTreeArbolB.scrollRowToVisible(0));
    }

    //Crear y Abrir solo se pueden usar cuando no hay un archivo abierto
    private void actualizarBotonesArchivo() {
        boolean hayArchivo = archivo != null;
        buttonCrearArchivo1.setEnabled(!hayArchivo);
        buttonListarArchivo1.setEnabled(!hayArchivo);
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MenuPrincipal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDialog DialogAgregarCampos;
    private javax.swing.JDialog DialogCruzarArchivos;
    private javax.swing.JDialog DialogMenuArchivo;
    private javax.swing.JDialog DialogMenuCampos;
    private javax.swing.JDialog DialogMenuIndices;
    private javax.swing.JDialog DialogMenuRegistros;
    private javax.swing.JDialog DialogVisualArbolB;
    private javax.swing.JTextField EnumTexto;
    private javax.swing.JButton buttonAbrirMenuArchivo;
    private javax.swing.JButton buttonAbrirMenuCampos;
    private javax.swing.JButton buttonAbrirMenuRegistros;
    private javax.swing.JButton buttonAceptarAgregarCampo;
    private javax.swing.JButton buttonAceptarCruzarArchivo;
    private javax.swing.JButton buttonAgregarCampo1;
    private javax.swing.JButton buttonAnterior;
    private javax.swing.JButton buttonBorrar;
    private javax.swing.JButton buttonBorrarCampo1;
    private javax.swing.JButton buttonBorrarIndice;
    private javax.swing.JButton buttonBuscar;
    private javax.swing.JButton buttonCambiarOrIndice;
    private javax.swing.JButton buttonCambiarTipo1;
    private javax.swing.JButton buttonCancelarAgregarCampo;
    private javax.swing.JButton buttonCancelarCruzarArchivo;
    private javax.swing.JButton buttonCargarRegistroPrueba;
    private javax.swing.JButton buttonCerrarArchivo1;
    private javax.swing.JButton buttonCrearArchivo1;
    private javax.swing.JButton buttonCrearIndice;
    private javax.swing.JButton buttonCruzarArchivos;
    private javax.swing.JButton buttonGuardarArchivo1;
    private javax.swing.JButton buttonIntroducir;
    private javax.swing.JButton buttonListar;
    private javax.swing.JButton buttonListarArchivo1;
    private javax.swing.JButton buttonLlaveForanea;
    private javax.swing.JButton buttonMenuIndices;
    private javax.swing.JButton buttonModificar;
    private javax.swing.JButton buttonPoliticaFit;
    private javax.swing.JButton buttonRecudirLong1;
    private javax.swing.JButton buttonRenombrarCampo1;
    private javax.swing.JButton buttonSalir;
    private javax.swing.JButton buttonSalirArchivo1;
    private javax.swing.JButton buttonSalirMenuIndices;
    private javax.swing.JButton buttonSalirPrincipal;
    private javax.swing.JButton buttonSalirRegistros;
    private javax.swing.JButton buttonSiguiente;
    private javax.swing.JButton buttonVisualizarArbolB;
    private javax.swing.JButton buttonVisualizarAvailList;
    private javax.swing.JButton buttonVisualizarMapaArchivos;
    private javax.swing.JCheckBox checkBoxLlavePrimCampo;
    private javax.swing.JCheckBox checkBoxObligatorioCampo;
    private javax.swing.JComboBox<String> comboBoxCampoAjeno;
    private javax.swing.JComboBox<String> comboBoxCampoBase;
    private javax.swing.JComboBox<String> comboBoxModoCruzar;
    private javax.swing.JComboBox<String> comboBoxTipoCampo;
    private javax.swing.JButton jButtonCerrarArbol;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelNumPagina;
    private javax.swing.JLabel jLabel_ArchivoBase;
    private javax.swing.JLabel jLabel_ArchivoCruzar;
    private javax.swing.JLabel jLabel_CampoAjeno;
    private javax.swing.JLabel jLabel_CampoArchivoBase;
    private javax.swing.JMenuBar jMenuBarExportar;
    private javax.swing.JMenu jMenuExportar;
    private javax.swing.JPanel jPanelMenuArchivo;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JSeparator jSeparator7;
    private javax.swing.JSeparator jSeparator8;
    private javax.swing.JTable jTableRegistros;
    private javax.swing.JTree jTreeArbolB;
    private javax.swing.JLabel labelIndiceMostrandoVisualArbolB;
    private javax.swing.JMenuItem menuItemExportarExcel;
    private javax.swing.JMenuItem menuItemExportarJSON;
    private javax.swing.JTable tablaCampos;
    private javax.swing.JTable tablaIndices;
    private javax.swing.JTextArea txtAreaInfoVisualizarArbolB;
    private javax.swing.JTextField txtFieldBusqueda;
    private javax.swing.JTextField txtFieldLonMaxCampo;
    private javax.swing.JTextField txtFieldNombreCampo;
    private javax.swing.JTextField txtFieldValorDefectoCampos;
    // End of variables declaration//GEN-END:variables
}
