/**
 * 4) Bomba: o robô que encostou nela explode (desaparece do jogo ou não anda mais).
 * Ao explodir a bomba desaparece do tabuleiro.
 */
public class Bomba extends Obstaculo {
    public static final String SIMBOLO = "B";

    public Bomba(int id, int x, int y) {
        super(id, x, y);
    }

    @Override
    public void bater(Robo robo, Tabuleiro tab, int oldX, int oldY) {
        if (!robo.isExplodiu()) { // Garante que só explode uma vez
            robo.setExplodiu(true);
            System.out.println(Robo.ANSI_RED + "!!! AVISO: O Robô " + robo.getCor() + " explodiu na Bomba (" + getX() + "," + getY() + ") e não pode mais se mover! !!!" + Robo.ANSI_RESET);
            tab.removerObstaculo(this); // A bomba desaparece do tabuleiro
        }
    }

    @Override
    public String getSimbolo() {
        return SIMBOLO;
    }
}