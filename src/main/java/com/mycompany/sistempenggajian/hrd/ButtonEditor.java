package com.mycompany.sistempenggajian.hrd;

import java.awt.Component;
import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

public class ButtonEditor extends AbstractCellEditor implements TableCellEditor {

    private JTable table;
    JButton button;

    public ButtonEditor() {

        button = new JButton("Detail");

        button.setBackground(new java.awt.Color(51, 153, 0));
        button.setForeground(java.awt.Color.WHITE);

        button.addActionListener(e -> {

            int row = table.getEditingRow();

            int idPegawai = Integer.parseInt(
                    table.getValueAt(row, 0).toString());

            System.out.println(
                    "ID = " + idPegawai
                    + " | Nama = "
                    + table.getValueAt(row, 1)
                    + " | Total = "
                    + table.getValueAt(row, 6)
            );
            new Detail(idPegawai).setVisible(true);

            fireEditingStopped();
        });
    }

    @Override
    public Object getCellEditorValue() {
        return "Detail";
    }

    @Override
    public Component getTableCellEditorComponent(
            JTable table,
            Object value,
            boolean isSelected,
            int row,
            int column) {

        this.table = table;

        return button;
    }
}
