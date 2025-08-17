package com.meuprojeto.taskboard;

import com.meuprojeto.taskboard.domain.Board;
import com.meuprojeto.taskboard.domain.BoardColumn;
import com.meuprojeto.taskboard.domain.enums.ColumnType;
import com.meuprojeto.taskboard.service.BoardService;
import com.meuprojeto.taskboard.service.CardService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SeedRunner implements CommandLineRunner {

    private final BoardService boardService;
    private final CardService cardService;

    public SeedRunner(BoardService boardService, CardService cardService) {
        this.boardService = boardService;
        this.cardService = cardService;
    }

    @Override
    public void run(String... args) {
        if (!boardService.listBoards().isEmpty()) {
            System.out.println("[seed] Já existe board. Pulando seed...");
            return;
        }

        
        List<BoardColumn> cols = new ArrayList<>();
        BoardColumn ini = new BoardColumn(null, "Entrada", ColumnType.INICIAL, 0);
        BoardColumn pen = new BoardColumn(null, "Em Progresso", ColumnType.PENDENTE, 1);
        BoardColumn fin = new BoardColumn(null, "Concluído", ColumnType.FINAL, 2);
        BoardColumn can = new BoardColumn(null, "Cancelados", ColumnType.CANCELAMENTO, 3);
        cols.add(ini); cols.add(pen); cols.add(fin); cols.add(can);

        
        Board board = boardService.createBoard("Board de Teste", cols);
        Long boardId = board.getId();
        System.out.println("[seed] Board criado: " + board.getName() + " (id=" + boardId + ")");

        
        var c1 = cardService.createCard(boardId, "Configurar projeto", "Gerar projeto no Initializr");
        var c2 = cardService.createCard(boardId, "Modelar domínio", "Entidades e relacionamentos");
        System.out.println("[seed] Cards criados: #" + c1.getId() + ", #" + c2.getId());

        
        c1 = cardService.moveToNext(c1.getId());
        System.out.println("[seed] Card #" + c1.getId() + " movido para: " + c1.getColumn().getName());

        
        c1 = cardService.lock(c1.getId());
        System.out.println("[seed] Card #" + c1.getId() + " bloqueado.");
        c1 = cardService.unlock(c1.getId());
        System.out.println("[seed] Card #" + c1.getId() + " desbloqueado.");

        
        c2 = cardService.cancelCard(c2.getId());
        System.out.println("[seed] Card #" + c2.getId() + " cancelado em: " + c2.getColumn().getName());

        
        System.out.println("[seed] Listagem final de cards no board:");
        cardService.listByBoard(boardId).forEach(c ->
            System.out.println(" - #" + c.getId() + " [" + c.getTitle() + "] | coluna=" +
                               c.getColumn().getName() + " | bloqueado=" + c.isLocked())
        );
    }
}