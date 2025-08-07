package ui.custom.screen;

import model.GameStatusEnum;
import model.Space;
import ui.custom.button.CheckGameStatusButton;
import ui.custom.button.FinishGameButton;
import ui.custom.button.ResetButton;
import ui.custom.input.NumberText;
import ui.custom.panel.MainPanel;
import ui.custom.panel.SudokuSector;
import javax.swing.*;
import Service.NotifierService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static Service.EventEnum.CLEAR_SPACE;
import static javax.swing.JOptionPane.*;

public class MainScreen {
    private static final Dimension SCREEN_DIMENSION = new Dimension(600, 600);
    private static final int SUDOKU_SIZE = 9;
    private static final int SECTOR_SIZE = 3;
    private final BoardService boardService;
    private final NotifierService notifierService;
    private JButton checkGameStatusButton;
    private JButton finishGameButton;
    private JButton resetButton;


    public MainScreen(BoardService boardService, NotifierService notifierService) {
        this.boardService = boardService;
        this.notifierService = notifierService;
    }

    public void buildMainScreen() {
        JPanel mainPanel = new MainPanel(SCREEN_DIMENSION);
        mainPanel.setLayout(new BorderLayout());
        JFrame mainFrame = new JFrame();
        buildSudokuGrid(mainPanel);
        addControlButtons(mainPanel);
        mainFrame.add(mainPanel);
        mainFrame.setSize(SCREEN_DIMENSION);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setVisible(true);
    }

    private void buildSudokuGrid(JPanel mainPanel) {
        JPanel sudokuPanel = new JPanel();
        sudokuPanel.setLayout(new java.awt.GridLayout(3, 3));
        for (int r = 0; r < SUDOKU_SIZE; r += SECTOR_SIZE) {
            for (int c = 0; c < SUDOKU_SIZE; c += SECTOR_SIZE) {
                var spaces = getSpacesFromSector(
                        boardService.getSpaces(), c, c + SECTOR_SIZE - 1, r, r + SECTOR_SIZE - 1);
                JPanel sector = generateSection(spaces);
                sudokuPanel.add(sector);
            }
        }
        mainPanel.add(sudokuPanel, BorderLayout.CENTER);
    }

    private List<Space> getSpacesFromSector(final List<List<Space>> spaces, final int initCol, final int endCol, final int initRow, final int endRow) {
        List<Space> spaceSector = new ArrayList<>();
        for (int r = initRow; r <= endRow; r++) {
            for (int c = initCol; c <= endCol; c++) {
                spaceSector.add(spaces.get(c).get(r));
            }
        }
        return spaceSector;
    }

    @SuppressWarnings({"unchecked"})
    private JPanel generateSection(final Object spaces) {
        List<NumberText> fields = ((Collection<Space>) spaces).stream()
                .map(NumberText::new)
                .peek(t -> notifierService.subscribe(CLEAR_SPACE, t))
                .toList();
        return new SudokuSector(fields);
    }

    private void addControlButtons(JPanel mainPanel) {
        JPanel buttonsPanel = new JPanel();
        addResetButton(buttonsPanel);
        addCheckGameStatusButton(buttonsPanel);
        addFinishGameButton(buttonsPanel);
        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void addFinishGameButton(final JPanel mainPanel) {
        finishGameButton = new FinishGameButton(_ -> {
            if (boardService.gameIsFinished()) {
                showMessageDialog(null, "Parabéns! Você concluiu o jogo!");
                disableAllButtons();
            } else {
                showMessageDialog(null, "Seu jogo tem inconsistências. Ajuste e tente novamente.");
            }
        });
        mainPanel.add(finishGameButton);
    }

    private void addCheckGameStatusButton(final JPanel mainPanel) {
        checkGameStatusButton = new CheckGameStatusButton(_ -> {
            boolean hasErrors = false;
            Object hasErrorsObj = boardService.hasErrors();
            if (hasErrorsObj instanceof Boolean) {
                hasErrors = (Boolean) hasErrorsObj;
            }
            GameStatusEnum gameStatus = GameStatusEnum.NON_STARTED; // valor default
            Object statusObj = boardService.getStatus();
            if (statusObj instanceof GameStatusEnum) {
                gameStatus = (GameStatusEnum) statusObj;
            }
            String message = buildStatusMessage(gameStatus, hasErrors);
            JOptionPane.showMessageDialog(null, message);
        });
        mainPanel.add(checkGameStatusButton);
    }

    private String buildStatusMessage(GameStatusEnum gameStatus, boolean hasErrors) {
    String statusMessage = switch (gameStatus) {
        case NON_STARTED -> "O jogo não foi iniciado";
        case INCOMPLETE -> "O jogo está incompleto";
        case COMPLETE -> "O jogo está completo";
    };
    return statusMessage + (hasErrors ? " e contém erros" : " e não contém erros");
}

private void addResetButton(final JPanel mainPanel) {
    resetButton = new ResetButton(_ -> {
        int dialogResult = showConfirmDialog(
                null, "Deseja realmente reiniciar o jogo?", "Limpar o jogo", YES_NO_OPTION, QUESTION_MESSAGE);
        if (dialogResult == YES_OPTION) {
            boardService.reset();
            notifierService.notify(CLEAR_SPACE);
            enableAllButtons();
        }
    });
    mainPanel.add(resetButton);
}

private void disableAllButtons() {
    resetButton.setEnabled(false);
    checkGameStatusButton.setEnabled(false);
    finishGameButton.setEnabled(false);
}

private void enableAllButtons() {
    resetButton.setEnabled(true);
    checkGameStatusButton.setEnabled(true);
    finishGameButton.setEnabled(true);
}
}