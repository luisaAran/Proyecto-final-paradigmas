/**
 * Renderiza ítems chequeables en listas.
 * @author luisaAran
 */
package luisaaran.sistema_experto.vistas.helpers;

import java.awt.Component;
import javax.swing.JCheckBox;
import javax.swing.JList;
import javax.swing.ListCellRenderer;

public class CheckListRenderer extends JCheckBox implements ListCellRenderer<CheckableItem>{
    @Override
    public Component getListCellRendererComponent(JList<? extends CheckableItem> list,
            CheckableItem value, int index, boolean isSelected, boolean cellHasFocus) {
        
        setEnabled(list.isEnabled());
        setSelected(value.isSelected());
        setText(value.getSintoma().getNombre());
        setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
        setForeground(isSelected ? list.getSelectionForeground() : list.getForeground());
        return this;
    }
}
