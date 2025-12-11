/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package luisaaran.sistema_experto;

import luisaaran.sistema_experto.prolog.Experto;
import luisaaran.sistema_experto.vistas.Inicio;

import org.jpl7.Query;

/**
 *
 * @author luisaAran
 */
public class Sistema_experto {

    public static void main(String[] args) {
        Query q = new Query("consult('prolog.pl')");
        if (q.hasSolution()) {
            System.out.println("Prolog consultado correctamente.");
        } else {
            System.out.println("Error al consultar Prolog.");
        }
        int hechosCreados = Experto.inicializarHechosDinamicosDesdeBd();
        System.out.println("Hechos dinámicos inicializados: " + hechosCreados);

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Inicio().setVisible(true);
            }
        });
    }
}
