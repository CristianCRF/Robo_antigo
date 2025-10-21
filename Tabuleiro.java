import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/**
 * Gerencia a área de locomoção, o alimento, e a interação dos robôs com o ambiente (obstáculos).
 * Implementa a visualização na matriz.
 * Área fixa: quadrado com 4 unidades de lado (coordenadas de 0 a 3).
 */
public class Tabuleiro {
    public static final int AREA_LADO = 4; // 4 unidades de lado: 0, 1, 2, 3

    private int alimentoX;
    private int alimentoY;
    private final List<Obstaculo> obstaculos;
    private int proximoIdObstaculo = 1;

    public Tabuleiro() {
        this.obstaculos = new ArrayList<>();
    }

    /**
     * Define a posição do alimento.
     * @param x Coordenada X.
     * @param y Coordenada Y.
     */
    public void setAlimento(int x, int y) {
        this.alimentoX = x;
        this.alimentoY = y;
    }

    /**
     * Adiciona um obstáculo na lista, verificando se a posição é válida e livre.
     * @param obstaculo O objeto Bomba ou Rocha.
     * @return true se adicionado, false se a posição já estiver ocupada ou inválida.
     */
    public boolean adicionarObstaculo(Obstaculo obstaculo) {
        if (obstaculo.getX() < 0 || obstaculo.getX() >= AREA_LADO || obstaculo.getY() < 0 || obstaculo.getY() >= AREA_LADO) {
            System.err.println("Erro: Obstáculo fora da área de jogo (0-" + (AREA_LADO - 1) + ").");
            return false;
        }
        if (obstaculo.getX() == alimentoX && obstaculo.getY() == alimentoY) {
            System.err.println("Erro: Obstáculo não pode estar na posição do alimento.");
            return false;
        }
        for (Obstaculo o : obstaculos) {
            if (o.getX() == obstaculo.getX() && o.getY() == obstaculo.getY()) {
                System.err.println("Erro: Já existe um obstáculo na posição (" + obstaculo.getX() + ", " + obstaculo.getY() + ").");
                return false;
            }
        }
        this.obstaculos.add(obstaculo);
        proximoIdObstaculo++;
        return true;
    }
    
    // Método auxiliar para criar obstáculos
    public int getProximoIdObstaculo() {
        return proximoIdObstaculo;
    }

    /**
     * Remove um obstáculo (usado pela Bomba após a explosão).
     * @param obstaculo O obstáculo a ser removido.
     */
    public void removerObstaculo(Obstaculo obstaculo) {
        this.obstaculos.remove(obstaculo);
    }

    /**
     * Verifica e trata a colisão do robô com obstáculos em sua posição ATUAL.
     * Deve ser chamado APÓS a movimentação do robô.
     * @param robo O robô que se moveu.
     * @param oldX A posição X anterior (para a Rocha).
     * @param oldY A posição Y anterior (para a Rocha).
     */
    public void verificarColisao(Robo robo, int oldX, int oldY) {
        if (robo.isExplodiu()) return;

        // Itera sobre uma cópia para evitar ConcurrentModificationException caso a Bomba se remova
        for (int i = 0; i < obstaculos.size(); i++) {
            Obstaculo obs = obstaculos.get(i);
            if (robo.getX() == obs.getX() && robo.getY() == obs.getY()) {
                obs.bater(robo, this, oldX, oldY);
                // Se o robô não explodiu, ele pode ter recuado (Rocha), então para a verificação.
                if (robo.isExplodiu() || (robo.getX() == oldX && robo.getY() == oldY)) {
                    return;
                }
            }
        }
    }

    /**
     * Imprime a representação do tabuleiro no console.
     * @param robos Lista de robôs a serem exibidos.
     */
    public void imprimir(List<Robo> robos) {
        // Limpar tela (não universal, mas ajuda)
        try {
            // Comando para limpar o console (funciona em alguns sistemas/terminais)
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } catch (Exception e) {
            // Ignora se não conseguir limpar
        }

        System.out.println("------------------------------------");
        System.out.println("    TABULEIRO (" + (AREA_LADO - 1) + "x" + (AREA_LADO - 1) + ") - ALIMENTO em (" + alimentoX + ", " + alimentoY + ")");
        System.out.println("------------------------------------");

        // Desenha a grade
        // O eixo Y cresce para cima (como no cartesiano), então itera de 'AREA_LADO - 1' até 0
        for (int y = AREA_LADO - 1; y >= 0; y--) {
            System.out.print(" " + y + " |"); // Eixo Y
            for (int x = 0; x < AREA_LADO; x++) {
                String simbolo = "   "; // Padrão: espaço vazio

                // 1. Verificar Alimento
                if (x == alimentoX && y == alimentoY) {
                    simbolo = Robo.ANSI_GREEN + " F " + Robo.ANSI_RESET; // F = Food
                }

                // 2. Verificar Obstáculos (tem prioridade sobre o alimento para a visualização, se for o caso)
                Obstaculo obsNaPosicao = null;
                for (Obstaculo obs : obstaculos) {
                    if (obs.getX() == x && obs.getY() == y) {
                        obsNaPosicao = obs;
                        break;
                    }
                }
                if (obsNaPosicao != null) {
                    String corObstaculo = obsNaPosicao instanceof Bomba ? Robo.ANSI_RED : Robo.ANSI_YELLOW;
                    simbolo = corObstaculo + " " + obsNaPosicao.getSimbolo() + " " + Robo.ANSI_RESET;
                }

                // 3. Verificar Robôs
                Robo roboNaPosicao = null;
                for (Robo r : robos) {
                    if (r.getX() == x && r.getY() == y) {
                        if (r.isExplodiu()) {
                            simbolo = " X "; // Robô explodido
                        } else {
                            if (roboNaPosicao != null) {
                                // Se há mais de um robô na mesma célula
                                simbolo = Robo.ANSI_YELLOW + " @ " + Robo.ANSI_RESET;
                            } else {
                                // Se só há um robô
                                simbolo = r.getCorANSI() + " R " + Robo.ANSI_RESET;
                            }
                        }
                        roboNaPosicao = r;
                    }
                }

                System.out.print(simbolo);
            }
            System.out.println("|");
        }

        // Desenhar eixo X
        System.out.print("   ");
        for (int i = 0; i < AREA_LADO; i++) {
            System.out.print("----");
        }
        System.out.println("-");
        System.out.print("   ");
        for (int i = 0; i < AREA_LADO; i++) {
            System.out.print(" " + i + "  ");
        }
        System.out.println("\n");
        
        // Exibir legenda
        System.out.println("Legenda:");
        System.out.print(Robo.ANSI_GREEN + " F " + Robo.ANSI_RESET + " = Alimento |");
        System.out.print(Robo.ANSI_RED + " B " + Robo.ANSI_RESET + " = Bomba |");
        System.out.print(Robo.ANSI_YELLOW + " R " + Robo.ANSI_RESET + " = Rocha |");
        System.out.print(" X " + " = Robô Explodido |");
        System.out.print(Robo.ANSI_YELLOW + " @ " + Robo.ANSI_RESET + " = Robôs Colididos |");
        System.out.println(" R = Robô (Cor Varia)\n");

        for (Robo r : robos) {
            System.out.println(r.getCorANSI() + "Robô " + r.getCor() + Robo.ANSI_RESET + ": Posição (" + r.getX() + ", " + r.getY() + ") " + (r.isExplodiu() ? "(EXPLODIDO)" : "") + " | Válidos: " + r.getMovimentosValidos() + ", Inválidos: " + r.getMovimentosInvalidos());
        }
        System.out.println("------------------------------------\n");
    }

    /**
     * Método utilitário para retardar a execução (Sugestão do enunciado).
     */
    public static void pausar(int milisegundos) {
        try {
            TimeUnit.MILLISECONDS.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Método utilitário para obter coordenadas válidas do usuário.
     * @param scanner Scanner de entrada.
     * @param mensagem Mensagem de prompt.
     * @return A coordenada válida.
     */
    public static int obterCoordenadaValida(Scanner scanner, String mensagem) {
        int coord = -1;
        while (coord < 0 || coord >= AREA_LADO) {
            System.out.print(mensagem + " (0 a " + (AREA_LADO - 1) + "): ");
            if (scanner.hasNextInt()) {
                coord = scanner.nextInt();
                if (coord < 0 || coord >= AREA_LADO) {
                    System.out.println(Robo.ANSI_RED + "Erro: Coordenada fora do limite. Tente novamente." + Robo.ANSI_RESET);
                }
            } else {
                System.out.println(Robo.ANSI_RED + "Erro: Entrada inválida. Tente novamente." + Robo.ANSI_RESET);
                scanner.next(); // Limpa o buffer de entrada
            }
        }
        return coord;
    }
}