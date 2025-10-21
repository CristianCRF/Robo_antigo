import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * 4) Crie uma classe Main que instancie um robô normal e outro inteligente,
 * peça ao usuário para entrar com a posição do alimento e inserir algumas
 * bombas e rochas no tabuleiro, e faça os dois robôs se moverem randomicamente,
 * um de cada vez, até que um deles encontre o alimento ou ambos explodam.
 * Ao final, mostre o número de movimentos que cada robô fez para encontrar
 * o alimento ou até explodir.
 */
public class Cenario4 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random rand = new Random();

        // 1. Instanciar Tabuleiro e Robôs
        Tabuleiro tabuleiro = new Tabuleiro();
        Robo roboNormal = new Robo("Vermelho");
        RoboInteligente roboInteligente = new RoboInteligente("Azul");
        List<Robo> robos = new ArrayList<>(Arrays.asList(roboNormal, roboInteligente));
        
        System.out.println("--- Cenário 4: Obstáculos (Bomba e Rocha) ---");
        
        // 2. Determinar a posição do alimento
        int alimentoX = Tabuleiro.obterCoordenadaValida(scanner, "Digite a coordenada X do alimento");
        int alimentoY = Tabuleiro.obterCoordenadaValida(scanner, "Digite a coordenada Y do alimento");
        tabuleiro.setAlimento(alimentoX, alimentoY);
        
        // 3. Inserir Obstáculos (Interativo)
        inserirObstaculos(scanner, tabuleiro, alimentoX, alimentoY);

        System.out.println("\nIniciando simulação. Pressione Enter para continuar...");
        scanner.nextLine(); // Limpa buffer
        scanner.nextLine();

        // 4. Loop de Movimentação Aleatória
        Robo vencedor = null;
        int turno = 0;
        
        while (vencedor == null && (!roboNormal.isExplodiu() || !roboInteligente.isExplodiu())) {
            turno++;
            
            // Alterna entre os robôs (0, 1, 0, 1...)
            Robo roboAtual = robos.get(turno % 2); 
            
            // Só move se não explodiu e ainda não encontrou
            if (!roboAtual.isExplodiu() && !roboAtual.encontrouAlimento(alimentoX, alimentoY)) {
                
                int oldX = roboAtual.getX();
                int oldY = roboAtual.getY();
                int direcao = rand.nextInt(4) + 1; // 1 a 4
                
                // Movimentação
                if (roboAtual instanceof RoboInteligente) {
                    ((RoboInteligente) roboAtual).mover(direcao); // Trata o movimento inválido internamente
                } else {
                    try {
                        roboAtual.mover(direcao);
                    } catch (MovimentoInvalidoException e) {
                        // System.out.println(Robo.ANSI_RED + "Robô Normal: " + e.getMessage() + Robo.ANSI_RESET);
                        // Ignora, a contagem de inválidos já é feita
                    }
                }
                
                // Verifica a colisão APÓS a tentativa de movimento
                tabuleiro.verificarColisao(roboAtual, oldX, oldY);

                // Imprime
                tabuleiro.imprimir(robos);

                // Verifica se encontrou o alimento APÓS a colisão (pois a colisão pode ter revertido o movimento)
                if (roboAtual.encontrouAlimento(alimentoX, alimentoY)) {
                    vencedor = roboAtual;
                }
            }

            // Pausa (diminuída para compensar o tempo do Robô Inteligente)
            Tabuleiro.pausar(150); 
        }

        // 5. Resultado
        System.out.println("\n--- Fim do Cenário 4 ---");
        
        if (vencedor != null) {
            System.out.println(vencedor.getCorANSI() + "O Robô VENCEDOR é o " + vencedor.getCor() + "!" + Robo.ANSI_RESET);
            System.out.println("Ele encontrou o alimento em (" + vencedor.getX() + ", " + vencedor.getY() + ").");
        } else {
            System.out.println(Robo.ANSI_RED + "Nenhum robô encontrou o alimento. Ambos explodiram! Fim do jogo." + Robo.ANSI_RESET);
        }
        System.out.println("------------------------------------");
        
        for (Robo r : robos) {
            int totalTentativas = r.getMovimentosValidos() + r.getMovimentosInvalidos();
            System.out.println(r.getCorANSI() + "Robô " + r.getCor() + Robo.ANSI_RESET + ":");
            System.out.println("   -> Encerrou " + (r.isExplodiu() ? Robo.ANSI_RED + "EXPLODIDO" + Robo.ANSI_RESET : "ao encontrar o alimento."));
            System.out.println("   -> Total de Tentativas (V+I): " + totalTentativas);
        }

        scanner.close();
    }
    
    /**
     * Auxiliar para a inserção interativa de obstáculos.
     */
    private static void inserirObstaculos(Scanner scanner, Tabuleiro tabuleiro, int alimentoX, int alimentoY) {
        System.out.println("\n--- Inserção de Obstáculos ---");
        String continuar = "S";
        scanner.nextLine(); // Limpa buffer

        while (continuar.equalsIgnoreCase("S")) {
            System.out.println("\nEscolha o tipo de obstáculo: 1) Bomba, 2) Rocha, 3) Parar");
            System.out.print("Opção: ");
            String tipo = scanner.nextLine().trim();
            
            if (tipo.equals("3")) {
                continuar = "N";
                break;
            } else if (tipo.equals("1") || tipo.equals("2")) {
                int obsX = -1, obsY = -1;
                boolean posicaoValida = false;
                
                while (!posicaoValida) {
                    try {
                        System.out.print("Digite a coordenada X do obstáculo (0 a " + (Tabuleiro.AREA_LADO - 1) + "): ");
                        obsX = scanner.nextInt();
                        System.out.print("Digite a coordenada Y do obstáculo (0 a " + (Tabuleiro.AREA_LADO - 1) + "): ");
                        obsY = scanner.nextInt();
                        scanner.nextLine(); // Limpa buffer
                        
                        // Garante que não está na posição (0,0) (inicial) ou alimento
                        if ((obsX == 0 && obsY == 0) || (obsX == alimentoX && obsY == alimentoY)) {
                            System.out.println(Robo.ANSI_RED + "Obstáculo não pode estar na posição inicial (0,0) ou na posição do alimento." + Robo.ANSI_RESET);
                            continue;
                        }
                        
                        Obstaculo novoObs = null;
                        if (tipo.equals("1")) {
                            novoObs = new Bomba(tabuleiro.getProximoIdObstaculo(), obsX, obsY);
                        } else {
                            novoObs = new Rocha(tabuleiro.getProximoIdObstaculo(), obsX, obsY);
                        }
                        
                        if (tabuleiro.adicionarObstaculo(novoObs)) {
                            posicaoValida = true;
                        } else {
                            // Se a adição falhou (posição inválida/ocupada), repete a leitura de coordenadas
                        }
                        
                    } catch (java.util.InputMismatchException e) {
                        System.out.println(Robo.ANSI_RED + "Entrada inválida. Tente novamente." + Robo.ANSI_RESET);
                        scanner.nextLine(); // Limpa buffer
                    }
                }
            } else {
                System.out.println(Robo.ANSI_RED + "Opção inválida. Digite 1, 2 ou 3." + Robo.ANSI_RESET);
            }
        }
    }
}