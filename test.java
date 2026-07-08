import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.AbstractCellEditor;

public class test {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new ScheduleApp().createAndShowGUI());
    }
}

class ScheduleApp {
    
    private JFrame frame;
    private JTextField timeField;
    private JTextField activityField;
    private DefaultTableModel tableModel;
    private JTable scheduleTable;

    void createAndShowGUI() {
        frame = new JFrame("Daftar Jadwal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(380, 700);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        frame.getContentPane().setBackground(new Color(248, 250, 252));
        frame.getContentPane().setLayout(new BorderLayout(12, 12));

        JLabel titleLabel = new JLabel("Daftar Jadwal Harian", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(17, 24, 39));

        JLabel subtitleLabel = new JLabel("Catat aktivitas pentingmu setiap hari", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(107, 114, 128));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        frame.getContentPane().add(headerPanel, BorderLayout.NORTH);

        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.setOpaque(false);
        inputContainer.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(new Color(255, 255, 255));
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        JLabel timeLabel = new JLabel("Jam:");
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        timeLabel.setForeground(new Color(17, 24, 39));
        inputPanel.add(timeLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        timeField = new JTextField(12);
        timeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        styleTextField(timeField);
        inputPanel.add(timeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        JLabel activityLabel = new JLabel("Aktivitas:");
        activityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        activityLabel.setForeground(new Color(17, 24, 39));
        inputPanel.add(activityLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        activityField = new JTextField(12);
        activityField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        styleTextField(activityField);
        inputPanel.add(activityField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0.0;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttonPanel.setOpaque(false);
        JButton addButton = createStyledButton("Tambahkan", new Color(34, 197, 94));
        JButton editButton = createStyledButton("Edit", new Color(59, 130, 246));
        JButton deleteButton = createStyledButton("Hapus", new Color(239, 68, 68));
        addButton.addActionListener(new AddButtonListener());
        editButton.addActionListener(new EditButtonListener());
        deleteButton.addActionListener(new DeleteButtonListener());
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        inputPanel.add(buttonPanel, gbc);

        inputContainer.add(inputPanel, BorderLayout.NORTH);
        frame.getContentPane().add(inputContainer, BorderLayout.CENTER);

        tableModel = new DefaultTableModel(new Object[]{"Jam", "Aktivitas", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };
        scheduleTable = new JTable(tableModel);
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduleTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        scheduleTable.setRowHeight(50);
        scheduleTable.setIntercellSpacing(new Dimension(0, 0));
        scheduleTable.setShowGrid(false);
        scheduleTable.setFillsViewportHeight(true);
        scheduleTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        scheduleTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        scheduleTable.getTableHeader().setBackground(new Color(243, 244, 246));
        scheduleTable.getTableHeader().setForeground(new Color(17, 24, 39));
        scheduleTable.getTableHeader().setReorderingAllowed(false);
        scheduleTable.setSelectionBackground(new Color(219, 234, 254));
        scheduleTable.setSelectionForeground(new Color(15, 23, 42));
        scheduleTable.setGridColor(new Color(229, 231, 235));
        scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        scheduleTable.getColumnModel().getColumn(1).setPreferredWidth(240);
        scheduleTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        scheduleTable.getColumnModel().getColumn(1).setCellRenderer(new TextAreaRenderer());
        scheduleTable.getColumnModel().getColumn(2).setCellRenderer(new ActionCellRenderer());
        scheduleTable.getColumnModel().getColumn(2).setCellEditor(new ActionCellEditor());
        scheduleTable.setDefaultRenderer(Object.class, new AlternatingRowRenderer());
 
        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        scrollPane.setBackground(new Color(248, 250, 252));
        scrollPane.setPreferredSize(new Dimension(340, 360));
 
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        frame.getContentPane().add(tablePanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

   // renderer untuk membungkus teks dan menyesuaikan tinggi baris (berguna pada layar kecil)
   private JButton createStyledButton(String text, Color color) {
       JButton button = new JButton(text);
       button.setFocusPainted(false);
       button.setContentAreaFilled(true);
       button.setOpaque(true);
       button.setBackground(color);
       button.setForeground(Color.WHITE);
       button.setFont(new Font("Segoe UI", Font.BOLD, 14));
       button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
       button.setBorderPainted(false);
       button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
       return button;
   }

   private void styleTextField(JTextField field) {
       field.setBackground(new Color(249, 250, 251));
       field.setForeground(new Color(17, 24, 39));
       field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
       field.setOpaque(true);
       field.setBorder(BorderFactory.createCompoundBorder(
               BorderFactory.createLineBorder(new Color(209, 213, 219), 1, true),
               BorderFactory.createEmptyBorder(10, 12, 10, 12)));
   }

   private static class AlternatingRowRenderer extends DefaultTableCellRenderer {
       @Override
       public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
           Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
           if (!isSelected) {
               component.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
           }
           return component;
       }
   }
 
   private static class ActionCellRenderer extends JButton implements TableCellRenderer {
       ActionCellRenderer() {
           setOpaque(true);
           setContentAreaFilled(true);
           setBorderPainted(false);
           setHorizontalAlignment(SwingConstants.CENTER);
           setVerticalAlignment(SwingConstants.CENTER);
           setFocusPainted(false);
           setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
           setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
           setText("✓");
           setForeground(Color.WHITE);
           setBackground(new Color(34, 197, 94));
       }

       @Override
       public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
           setText("✓");
           setBackground(new Color(34, 197, 94));
           setForeground(Color.WHITE);
           return this;
       }
   }

   private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
       private final JButton button = new JButton("✓");
       private int currentRow = -1;
       private JTable currentTable;

       ActionCellEditor() {
           button.setOpaque(true);
           button.setContentAreaFilled(true);
           button.setFocusPainted(false);
           button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
           button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
           button.setHorizontalAlignment(SwingConstants.CENTER);
           button.setVerticalAlignment(SwingConstants.CENTER);
           button.setForeground(Color.WHITE);
           button.setBackground(new Color(34, 197, 94));
           button.setBorderPainted(false);
           button.addMouseListener(new java.awt.event.MouseAdapter() {
               @Override
               public void mouseEntered(java.awt.event.MouseEvent e) {
                   button.setBackground(new Color(72, 180, 97));
               }

               @Override
               public void mouseExited(java.awt.event.MouseEvent e) {
                   button.setBackground(new Color(40, 167, 69));
               }
           });
           button.addActionListener(e -> {
               if (currentTable == null || currentRow < 0) {
                   fireEditingStopped();
                   return;
               }

               int modelRow = currentTable.convertRowIndexToModel(currentRow);
               if (modelRow >= 0 && modelRow < tableModel.getRowCount()) {
                   fireEditingStopped();
                   tableModel.removeRow(modelRow);
                   currentTable.removeEditor();
                   currentTable.revalidate();
                   currentTable.repaint();
               } else {
                   fireEditingStopped();
               }
           });
       }

       @Override
       public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
           currentRow = row;
           currentTable = table;
           button.setText("✓");
           button.setForeground(Color.WHITE);
           button.setBackground(new Color(40, 167, 69));
           return button;
       }

       @Override
       public Object getCellEditorValue() {
           return Boolean.TRUE;
       }
   }
 
   private static class TextAreaRenderer extends JTextArea implements javax.swing.table.TableCellRenderer {
       TextAreaRenderer() {
           setLineWrap(true);
           setWrapStyleWord(true);
           setOpaque(true);
       }
 
       @Override
       public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
           setText(value == null ? "" : value.toString());
           setFont(table.getFont());
           if (isSelected) {
               setBackground(table.getSelectionBackground());
               setForeground(table.getSelectionForeground());
           } else {
               setBackground(row % 2 == 0 ? Color.WHITE : new Color(238, 243, 248));
               setForeground(table.getForeground());
           }
           int colWidth = table.getColumnModel().getColumn(column).getWidth();
           setSize(new Dimension(colWidth, Integer.MAX_VALUE));
           int prefHeight = getPreferredSize().height;
           if (table.getRowHeight(row) != prefHeight) {
               table.setRowHeight(row, prefHeight);
           }
           return this;
       }
   }
 
   private class AddButtonListener implements ActionListener {
       @Override
       public void actionPerformed(ActionEvent e) {
           String time = timeField.getText().trim();
           String activity = activityField.getText().trim();
           if (time.isEmpty() || activity.isEmpty()) {
               JOptionPane.showMessageDialog(frame, "Silakan isi Jam dan Aktivitas", "Input Kosong", JOptionPane.WARNING_MESSAGE);
               return;
           }
           String formattedTime;
           try {
               formattedTime = formatJam(time);
           } catch (IllegalArgumentException ex) {
               JOptionPane.showMessageDialog(frame, ex.getMessage(), "Format Jam Tidak Valid", JOptionPane.WARNING_MESSAGE);
               return;
           }
           tableModel.addRow(new Object[]{formattedTime, activity, Boolean.TRUE});
           timeField.setText("");
           activityField.setText("");
           timeField.requestFocusInWindow();
       }   }

   private class EditButtonListener implements ActionListener {
       @Override
       public void actionPerformed(ActionEvent e) {
           int selectedRow = scheduleTable.getSelectedRow();
           if (selectedRow < 0) {
               JOptionPane.showMessageDialog(frame, "Silakan pilih baris yang ingin diedit", "Tidak Ada Pilihan", JOptionPane.WARNING_MESSAGE);
               return;
           }

           String currentTime = tableModel.getValueAt(selectedRow, 0).toString();
           String currentActivity = tableModel.getValueAt(selectedRow, 1).toString();
           JTextField editTime = new JTextField(currentTime);
           JTextField editActivity = new JTextField(currentActivity);
           JPanel editPanel = new JPanel(new GridLayout(0, 1, 0, 5));
           editPanel.add(new JLabel("Jam:"));
           editPanel.add(editTime);
           editPanel.add(new JLabel("Aktivitas:"));
           editPanel.add(editActivity);

           int result = JOptionPane.showConfirmDialog(frame, editPanel, "Edit Jadwal", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
           if (result == JOptionPane.OK_OPTION) {
               String updatedTime = editTime.getText().trim();
               String updatedActivity = editActivity.getText().trim();
               if (updatedTime.isEmpty() || updatedActivity.isEmpty()) {
                   JOptionPane.showMessageDialog(frame, "Jam dan Aktivitas tidak boleh kosong", "Input Kosong", JOptionPane.WARNING_MESSAGE);
                   return;
               }
               tableModel.setValueAt(updatedTime, selectedRow, 0);
               tableModel.setValueAt(updatedActivity, selectedRow, 1);
           }
       }
   }

   private String formatJam(String input) {
       if (input == null) {
           throw new IllegalArgumentException("Format jam tidak boleh kosong.");
       }
       String normalized = input.trim().toLowerCase();
       normalized = normalized.replaceAll("\\b(jam|pukul|wib|wita|wit)\\b", "");
       normalized = normalized.replaceAll("\\s+", " ").trim();

       boolean isHalfPast = false;
       if (normalized.startsWith("setengah ")) {
           isHalfPast = true;
           normalized = normalized.substring(9).trim();
       } else if (normalized.startsWith("set ")) {
           isHalfPast = true;
           normalized = normalized.substring(4).trim();
       }

       Pattern pattern = Pattern.compile("^(\\d{1,2})(?::|\\.)?(\\d{1,2})?\\s*(pagi|siang|sore|malam|dini hari)?$");
       Matcher matcher = pattern.matcher(normalized);
       if (!matcher.matches()) {
           throw new IllegalArgumentException("Format jam tidak dikenali. Contoh yang valid: 04.00, 3.30, 4 pagi, setengah 8 malam.");
       }

       int hour = Integer.parseInt(matcher.group(1));
       String minuteText = matcher.group(2);
       String period = matcher.group(3);

       int minute = 0;
       if (minuteText != null && !minuteText.isEmpty()) {
           minute = Integer.parseInt(minuteText);
       } else if (isHalfPast) {
           minute = 30;
       }

       if (minute < 0 || minute > 59) {
           throw new IllegalArgumentException("Menit tidak valid. Gunakan nilai antara 00 sampai 59.");
       }

       if (isHalfPast) {
           hour = hour == 0 ? 23 : hour - 1;
       }

       if (period != null) {
           switch (period) {
               case "pagi":
                   if (hour == 12) {
                       hour = 0;
                   }
                   break;
               case "siang":
               case "sore":
               case "malam":
                   if (hour < 12) {
                       hour += 12;
                   }
                   if (period.equals("malam") && hour == 24) {
                       hour = 0;
                   }
                   break;
               case "dini hari":
                   if (hour == 12) {
                       hour = 0;
                   }
                   break;
               default:
                   break;
           }
       }

       if (hour < 0 || hour > 23) {
           throw new IllegalArgumentException("Jam tidak valid. Gunakan nilai dari 0 sampai 23.");
       }

       return String.format("%02d.%02d WIB", hour, minute);
   }

   private class DeleteButtonListener implements ActionListener {
       @Override
       public void actionPerformed(ActionEvent e) {
           int[] selectedRows = scheduleTable.getSelectedRows();
           if (selectedRows.length == 0) {
               JOptionPane.showMessageDialog(frame, "Silakan pilih baris yang ingin dihapus", "Tidak Ada Pilihan", JOptionPane.WARNING_MESSAGE);
               return;
           }

           int answer = JOptionPane.showConfirmDialog(frame, "Yakin ingin menghapus " + selectedRows.length + " baris terpilih?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
           if (answer != JOptionPane.YES_OPTION) {
               return;
           }

           for (int i = selectedRows.length - 1; i >= 0; i--) {
               tableModel.removeRow(selectedRows[i]);
           }
       }
   }}
