// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;
import java.util.ArrayList;
import java.util.List;

/**
 * Il computer che vince se può, altrimenti blocca. Fra le mosse valide sceglie, in quest'ordine:
 * 1. una mossa che vince la partita;
 * 2. se non c'è, una mossa che vince un tris piccolo;
 * 3. se non c'è, una mossa che blocca: una casella dove l'avversario, se ci giocasse lui,
 *    vincerebbe quel tris piccolo;
 * 4. se non c'è, una mossa valida qualunque.
 * Se a un passo le mosse buone sono più di una, ne sceglie una qualunque.
 */
public class VinceOBlocca implements Giocatore {

    @Override
    public Mossa scegli(UltimateTris partita) {
        Segno io = partita.getTurno();
        Segno avversario = io.altro();
        List<Mossa> valide = mosseValide(partita);
    
        for (Mossa m : valide){
            if (vincePartita(partita, m, io)) {
                return m;
            }
        }
        for (Mossa m : valide) {
            if (vinceTrisPiccolo(partita, m, io)) {
                return m;
            }
        }
        for (Mossa m : valide) {
            if (vinceTrisPiccolo(partita, m, avversario)) {
                return m;
            }
        }
        return valide.get(0);
    }

    private List<Mossa> mosseValide(UltimateTris partita) {
        List<Mossa> valide = new ArrayList<>();
        for (int rg = 0; rg < 3; rg++) {
            for (int cg = 0; cg < 3; cg++){
                for (int r = 0; r < 3; r++){
                    for (int c = 0; c < 3; c++){
                        if (partita.isValida(rg, cg, r, c)) {
                            valide.add(new Mossa(rg, cg, r, c));
                        }
                    }
                }
            }
        }
        return valide;
    }

    private boolean vinceTrisPiccolo(UltimateTris partita, Mossa mossa, Segno segno) {
        Griglia<Segno> copiaPiccola = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++){
            for (int c = 0; c < 3; c++){
                Segno attuale = partita.get(mossa.rigaGrande(), mossa.colonnaGrande(), r, c);
                if (attuale != null){
                    copiaPiccola.metti(r, c, attuale);
                }
            }
        }
        copiaPiccola.metti(mossa.riga(), mossa.colonna(), segno);
        return copiaPiccola.tris() == segno;
    }

    private boolean vincePartita(UltimateTris partita, Mossa mossa, Segno segno) {
        boolean vincePiccoloConMossa = vinceTrisPiccolo(partita, mossa, segno);
        Griglia<Segno> copiaGrande = new Griglia<>(3, 3);
        for (int rg = 0; rg < 3; rg++) {
            for (int cg = 0; cg < 3; cg++){
                Segno vincitore = partita.getVincitore(rg, cg);
                if (vincitore != null) {
                    copiaGrande.metti(rg, cg, vincitore);
                } else if (rg == mossa.rigaGrande() && cg == mossa.colonnaGrande() && vincePiccoloConMossa) {
                    copiaGrande.metti(rg, cg, segno);
                }
            }
        }
        return copiaGrande.tris() == segno;
    }
}
