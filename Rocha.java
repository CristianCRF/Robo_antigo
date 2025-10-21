/**
 * 4) Rocha: o método bater faz o robô voltar para a posição anterior.
 */
public class Rocha extends Obstaculo {
    public static final String SIMBOLO = "R";

    public Rocha(int id, int x, int y) {
        super(id, x, y);
    }

    @Override
    public void bater(Robo robo, Tabuleiro tab, int oldX, int oldY) {
        if (!robo.isExplodiu()) {
            // O robô volta para a posição anterior
            robo.setX(oldX);
            robo.setY(oldY);
            // Reduz o contador de movimentos válidos (pois o movimento foi desfeito)
            robo.movimentosValidos--;
            // A rocha não desaparece
            System.out.println(Robo.ANSI_YELLOW + "Atenção: O Robô " + robo.getCor() + " bateu na Rocha (" + getX() + "," + getY() + ") e recuou para (" + oldX + ", " + oldY + ")!" + Robo.ANSI_RESET);
        }
    }

    @Override
    public String getSimbolo() {
        return SIMBOLO;
    }
}