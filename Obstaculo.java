/**
 * 4) Crie uma classe abstrata Osbtaculo que possui como atributo um id e o método
 * abstrato bater.
 */
public abstract class Obstaculo {
    private final int id;
    private final int x;
    private final int y;

    public Obstaculo(int id, int x, int y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /**
     * Método abstrato que define a consequência de um robô bater neste obstáculo.
     * @param robo O robô que bateu no obstáculo.
     * @param tab O Tabuleiro onde a colisão ocorreu.
     * @param oldX A posição X anterior do robô (necessário para a Rocha).
     * @param oldY A posição Y anterior do robô (necessário para a Rocha).
     */
    public abstract void bater(Robo robo, Tabuleiro tab, int oldX, int oldY);

    /**
     * Retorna um símbolo para representação no tabuleiro.
     * @return O símbolo do obstáculo.
     */
    public abstract String getSimbolo();
}