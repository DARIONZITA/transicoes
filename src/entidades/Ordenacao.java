/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

import java.util.ArrayList;

/**
 *
 * @author LENOVO
 */
public class Ordenacao {

    public static int posCorreta(ArrayList<Transacao> l, long epoch) {
        int i = 0;
        for (i = 0; i < l.size(); i++) {
            if (epoch > l.get(i).getEpoch()) {
                break;
            }
        }
        return i;
    }

}
