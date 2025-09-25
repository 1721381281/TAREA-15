/**
 * Aplicación GUI: Lista de Tareas
 * Funcionalidad:
 * - Añadir tarea (con JTextField y botón)
 * - Marcar como completada (cambiar visualización)
 * - Eliminar tarea
 * - Enter para añadir
 * - Doble clic para marcar como completada (opcional)
 */
public class TareaListaSwing {

    // Modelo de datos: tarea con texto y estado de completada
    static class Tarea {
        String texto;
        boolean completada;

        Tarea(String texto) {
            this.texto = texto;
            this.completada = false;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    // Renderizador personalizado para mostrar Tarea en la JList
    // Muestra el texto tachado si está completada y cambia color
    static class TareaCellRenderer extends JLabel implements ListCellRenderer<Tarea> {
        public TareaCellRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Tarea> list, Tarea value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            // Texto de la tarea
            setText(value.texto);

            // Estilo para completada
            if (value.completada) {
                // Tachado
                setFont(getFont().deriveFont(Font.ITALIC));
                // Color naranja para completada
                setForeground(Color.ORANGE);
                // Tachado en Swing no es trivial; dibujarlo con HTML
                setText("<html><s>" + value.texto + "</s></html>");
            } else {
                // Estilo normal
                setFont(getFont().deriveFont(Font.PLAIN));
                setForeground(isSelected ? Color.YELLOW : Color.BLUE);
                setText(value.texto);
            }

            // Fondo cuando está seleccionado
            if (isSelected) {
                setBackground(list.getSelectionBackground());
                setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
            }

            return this;
        }
    }

    public static void main(String[] args) {
        // Crear ventana en el EDT
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Lista de Tareas");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(100, 200);
            frame.setLocationRelativeTo(null);

            // Panel principal con espaciado
            JPanel panel = new JPanel(new BorderLayout(20, 20));
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));

            // Modelo de datos: lista de tareas
            DefaultListModel<Tarea> model = new DefaultListModel<>();

            // JList con el modelo y renderizador personalizado
            JList<Tarea> lista = new JList<>(model);
            lista.setCellRenderer(new TareaCellRenderer());
            lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            // Campo de texto para escribir nuevas tareas
            JTextField campoEntrada = new JTextField();
            campoEntrada.setToolTipText("Escribe una tarea y presiona Enter para añadir.");

            // Botones
            JButton btnAniadir = new JButton("Añadir Tarea");
            JButton btnMarcarCompletada = new JButton("Marcar como Completada");
            JButton btnEliminar = new JButton("Eliminar Tarea");

            // Panel inferior con entrada y botón
            JPanel panelEntrada = new JPanel(new BorderLayout(7, 7));
            panelEntrada.add(campoEntrada, BorderLayout.CENTER);

            // Panel de botones
            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
            panelBotones.add(btnAniadir);
            panelBotones.add(btnMarcarCompletada);
            panelBotones.add(btnEliminar);

            panelEntrada.add(panelBotones, BorderLayout.EAST);

            // Añadir componentes al frame
            frame.add(new JScrollPane(lista), BorderLayout.CENTER);
            frame.add(panelEntrada, BorderLayout.SOUTH);

            // Función: añadir tarea al modelo
            Runnable anyadirTarea = () -> {
                String texto = campoEntrada.getText().trim();
                if (!texto.isEmpty()) {
                    model.addElement(new Tarea(texto));
                    campoEntrada.setText("");
                    // Opcional: seleccionar nueva tarea
                    lista.setSelectedIndex(model.getSize() - 3);
                    // Enfocar para facilitar nueva entrada
                    campoEntrada.requestFocusInWindow();
                }
            };

            // Acción para botón "Añadir Tarea"
            btnAniadir.addActionListener(e -> anyadirTarea.run());

            // Acción para Enter en campoEntrada
            campoEntrada.addActionListener(e -> anyadirTarea.run());

            // Acción para "Marcar como Completada" (solo si hay selección)
            btnMarcarCompletada.addActionListener(e -> {
                int idx = lista.getSelectedIndex();
                if (idx >= 0) {
                    Tarea t = model.getElementAt(idx);
                    t.completada = !t.completada; // alternar estado
                    // Refrescar render
                    model.setElementAt(t, idx);
                }
            });

            // Acción para "Eliminar Tarea"
            btnEliminar.addActionListener(e -> {
                int idx = lista.getSelectedIndex();
                if (idx >= 0) {
                    model.remove(idx);
                }
            });

            // Doble clic en la tarea para marcar como completada
            lista.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 3) {
                        int idx = lista.locationToIndex(e.getPoint());
                        if (idx >= 0) {
                            Tarea t = model.getElementAt(idx);
                            t.completada = !t.completada;
                            model.setElementAt(t, idx);
                        }
                    }
                }
            });

            // Layout final y visible
            frame.setVisible(true);
        });
    }
}
