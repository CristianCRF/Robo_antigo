
/**
 * b) Crie uma classe Robo que represente esse personagem contendo dois atributos
 * representando sua posição no eixo cartesiano e uma cor que o identifica.
 * Crie um construtor que recebe a cor do robô e o inicialize na posição (0,0).
 * Crie também métodos de get e set para as posições.
 * e) Um método que verifique se o robô encontrou o alimento (está na mesma posição)
 * e retorne um boolean.
 */
public class Robo {
    protected int x;
    protected int y;
    protected final String cor;
    protected boolean explodiu; // Estado para o Cenario 4
    protected int movimentosValidos;
    protected int movimentosInvalidos;

    // Constantes de cores ANSI para visualização no console (opcional, para estética)
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";

    /**
     * Construtor.
     * @param cor A cor do robô.
     */
    public Robo(String cor) {
        this.cor = cor;
        this.x = 0;
        this.y = 0;
        this.explodiu = false;
        this.movimentosValidos = 0;
        this.movimentosInvalidos = 0;
    }

    // --- Métodos Getters e Setters ---

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public String getCor() {
        return cor;
    }

    public boolean isExplodiu() {
        return explodiu;
    }

    public void setExplodiu(boolean explodiu) {
        this.explodiu = explodiu;
    }

    public int getMovimentosValidos() {
        return movimentosValidos;
    }

    public int getMovimentosInvalidos() {
        return movimentosInvalidos;
    }
    
    // Método utilitário para obter a cor ANSI
    public String getCorANSI() {
        switch (cor.toUpperCase()) {
            case "VERMELHO": return ANSI_RED;
            case "AZUL": return ANSI_BLUE;
            case "VERDE": return ANSI_GREEN;
            case "AMARELO": return ANSI_YELLOW;
            default: return ANSI_RESET;
        }
    }

    // --- Métodos de Movimento e Verificação ---

    /**
     * c) Método mover que recebe String.
     * @param movimento A direção do movimento ("up", "down", "right", "left").
     * @throws MovimentoInvalidoException Se o movimento resultar em coordenadas negativas.
     */
    public void mover(String movimento) throws MovimentoInvalidoException {
        if (explodiu) return;

        int novoX = x;
        int novoY = y;
        String movimentoLower = movimento.toLowerCase();

        switch (movimentoLower) {
            case "up":
                novoY++;
                break;
            case "down":
                novoY--;
                break;
            case "right":
                novoX++;
                break;
            case "left":
                novoX--;
                break;
            default:
                // Se for um comando desconhecido, tratamos como inválido (e ele não se move)
                movimentosInvalidos++;
                throw new MovimentoInvalidoException(movimento);
        }

        if (novoX < 0 || novoY < 0) {
            movimentosInvalidos++;
            throw new MovimentoInvalidoException(movimentoLower);
        }

        // Se chegou aqui, o movimento é válido
        x = novoX;
        y = novoY;
        movimentosValidos++;
        // System.out.println(getCorANSI() + "Robô " + cor + ANSI_RESET + " moveu para " + movimento + ". Nova Posição: (" + x + ", " + y + ")");
    }

    /**
     * d) Sobrecarga do método mover que recebe inteiro (1="up", 2="down", 3="right", 4="left").
     * @param direcao O código do movimento (1 a 4).
     * @throws MovimentoInvalidoException Se o movimento resultar em coordenadas negativas.
     */
    public void mover(int direcao) throws MovimentoInvalidoException {
        String movimento;
        switch (direcao) {
            case 1:
                movimento = "up";
                break;
            case 2:
                movimento = "down";
                break;
            case 3:
                movimento = "right";
                break;
            case 4:
                movimento = "left";
                break;
            default:
                // Trata inteiros fora do range como movimento inválido
                movimentosInvalidos++;
                throw new MovimentoInvalidoException(direcao);
        }
        // Reutiliza o método principal
        try {
            mover(movimento);
        } catch (MovimentoInvalidoException e) {
            // A contagem de movimentos inválidos já é feita em 'mover(String)'
            throw e;
        }
    }

    /**
     * e) Método que verifica se o robô encontrou o alimento.
     * @param alimentoX Coordenada X do alimento.
     * @param alimentoY Coordenada Y do alimento.
     * @return true se a posição do robô for igual à posição do alimento.
     */
    public boolean encontrouAlimento(int alimentoX, int alimentoY) {
        return x == alimentoX && y == alimentoY;
    }
}