import model.Board;
import model.Space;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static util.BoardTemplate.BOARD_TEMPLATE;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public class Main {

    private final static Scanner scanner = new Scanner(System.in);

    private static Board board;

    private final static int BOARD_LIMIT = 9;

    public static void main(String[] args) {
        final var positions = new HashMap<String, String>();

        if (args.length == 0) {
            System.out.println("Nenhum argumento foi passado. Gerando tabuleiro vazio...");
            for (int i = 0; i < BOARD_LIMIT; i++) {
                for (int j = 0; j < BOARD_LIMIT; j++) {
                    positions.put(i + "," + j, "0,false");
                }
            }
        } else {
            for (String arg : args) {
                String[] parts = arg.split(";");
                if (parts.length == 2) {
                    positions.put(parts[0], parts[1]);
                } else {
                    System.out.println("Argumento inválido: " + arg);
                }
            }
        }

        var option = -1;
        while (true){
            System.out.println("\n--- MENU ---");
            System.out.println("1 - Iniciar um novo Jogo");
            System.out.println("2 - Colocar um novo número");
            System.out.println("3 - Remover um número");
            System.out.println("4 - Visualizar jogo atual");
            System.out.println("5 - Verificar status do jogo");
            System.out.println("6 - Limpar jogo");
            System.out.println("7 - Finalizar jogo");
            System.out.println("8 - Sair");

            option = scanner.nextInt();

            switch (option){
                case 1 -> startGame(positions);
                case 2 -> inputNumber();
                case 3 -> removeNumber();
                case 4 -> showCurrentGame();
                case 5 -> showGameStatus();
                case 6 -> clearGame();
                case 7 -> finishGame();
                case 8 -> System.exit(0);
                default -> System.out.println("Opção inválida, selecione uma das opções do menu");
            }
        }
    }

    private static void startGame(final Map<String, String> positions) {
        if (nonNull(board)){
            System.out.println("O jogo já foi iniciado");
            return;
        }

        List<List<Space>> spaces = new ArrayList<>();
        for (int i = 0; i < BOARD_LIMIT; i++) {
            spaces.add(new ArrayList<>());
            for (int j = 0; j < BOARD_LIMIT; j++) {
                String key = "%s,%s".formatted(i, j);
                String positionConfig = positions.get(key);

                if (positionConfig == null) {
                    System.out.printf("Posição %s não encontrada nos argumentos. Preenchendo como 0,false.\n", key);
                    positionConfig = "0,false";
                }

                String[] values = positionConfig.split(",");
                int expected = Integer.parseInt(values[0]);
                boolean fixed = Boolean.parseBoolean(values[1]);

                var currentSpace = new Space(expected, fixed);
                spaces.get(i).add(currentSpace);
            }
        }

        System.out.println("Iniciando o jogo com as posições informadas:");
        for (var space: spaces){
            for (var s: space){
                System.out.printf("[%s,%s] - %s\n", spaces.indexOf(space), space.indexOf(s), s);
            }
        }

        board = new Board(spaces);
        System.out.println("O jogo está pronto para começar");
    }

    private static void inputNumber() {
        if (isNull(board)){
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        System.out.println("Informe a coluna (0-8):");
        var col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha (0-8):");
        var row = runUntilGetValidNumber(0, 8);
        System.out.printf("Informe o número (1-9) para [%s,%s]:\n", col, row);
        var value = runUntilGetValidNumber(1, 9);
        if (!board.changeValue(col, row, value)){
            System.out.printf("A posição [%s,%s] tem um valor fixo\n", col, row);
        }
    }

    private static void removeNumber() {
        if (isNull(board)){
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        System.out.println("Informe a coluna (0-8):");
        var col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha (0-8):");
        var row = runUntilGetValidNumber(0, 8);
        if (!board.clearValue(col, row)){
            System.out.printf("A posição [%s,%s] tem um valor fixo\n", col, row);
        }
    }

    private static void showCurrentGame() {
        if (isNull(board)){
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        var args = new Object[81];
        var argPos = 0;
        for (var row : board.getSpaces()) {
            for (var space : row) {
                args[argPos++] = " " + (isNull(space.getActual()) ? " " : space.getActual());
            }
        }

        System.out.println("Seu jogo se encontra da seguinte forma:");
        System.out.printf((BOARD_TEMPLATE) + "\n", args);
    }

    private static void showGameStatus() {
        if (isNull(board)){
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        System.out.printf("Status do jogo: %s\n", board.getStatus().getLabel());
        System.out.println(board.hasErrors() ? "O jogo contém erros" : "O jogo não contém erros");
    }

    private static void clearGame() {
        if (isNull(board)){
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        System.out.println("Tem certeza que deseja limpar seu jogo e perder todo seu progresso? (sim/não)");
        var confirm = scanner.next();
        while (!confirm.equalsIgnoreCase("sim") && !confirm.equalsIgnoreCase("não")){
            System.out.println("Informe 'sim' ou 'não'");
            confirm = scanner.next();
        }

        if(confirm.equalsIgnoreCase("sim")){
            board.reset();
        }
    }

    private static void finishGame() {
        if (isNull(board)){
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        if (board.gameIsFinished()){
            System.out.println("Parabéns! Você concluiu o jogo.");
            showCurrentGame();
            board = null;
        } else if (board.hasErrors()) {
            System.out.println("Seu jogo contém erros. Verifique o tabuleiro e ajuste.");
        } else {
            System.out.println("O jogo ainda não está completo. Preencha os espaços restantes.");
        }
    }

    private static int runUntilGetValidNumber(final int min, final int max){
        var current = scanner.nextInt();
        while (current < min || current > max){
            System.out.printf("Informe um número entre %s e %s:\n", min, max);
            current = scanner.nextInt();
        }
        return current;
    }
}