/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package luisaaran.sistema_experto.vistas.helpers;

import luisaaran.sistema_experto.entidades.Sintoma;

/**
 *
 * @author luisaAran
 */
public class CheckableItem {

    private Sintoma sintoma;
    private boolean selected;

    public CheckableItem(Sintoma sintoma) {
        this.sintoma = sintoma;
        this.selected = false;
    }

    public Sintoma getSintoma() {
        return sintoma;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public String toString() {
        return this.sintoma.getNombre();
    }
}
