package com.meuprojeto.taskboard.service;

import com.meuprojeto.taskboard.domain.Board;
import com.meuprojeto.taskboard.domain.BoardColumn;
import com.meuprojeto.taskboard.domain.enums.ColumnType;
import com.meuprojeto.taskboard.repo.BoardColumnRepository;
import com.meuprojeto.taskboard.repo.BoardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class BoardService {

    private final BoardRepository boardRepo;
    private final BoardColumnRepository colRepo;

    public BoardService(BoardRepository boardRepo, BoardColumnRepository colRepo) {
        this.boardRepo = boardRepo;
        this.colRepo = colRepo;
    }

    public List<Board> listBoards() { return boardRepo.findAll(); }

    @Transactional
    public Board createBoard(String name, List<BoardColumn> columns) {
        if (columns == null || columns.size() < 3)
            throw new IllegalArgumentException("Board precisa de pelo menos 3 colunas.");

        long ini = columns.stream().filter(c -> c.getType()== ColumnType.INICIAL).count();
        long fin = columns.stream().filter(c -> c.getType()== ColumnType.FINAL).count();
        long can = columns.stream().filter(c -> c.getType()== ColumnType.CANCELAMENTO).count();
        if (ini!=1 || fin!=1 || can!=1)
            throw new IllegalArgumentException("Board deve ter 1 INICIAL, 1 FINAL e 1 CANCELAMENTO.");

        columns.sort(Comparator.comparingInt(BoardColumn::getOrderIndex));
        if (columns.get(0).getType()!=ColumnType.INICIAL)
            throw new IllegalArgumentException("INICIAL deve ser a primeira coluna.");
        if (columns.get(columns.size()-2).getType()!=ColumnType.FINAL)
            throw new IllegalArgumentException("FINAL deve ser a penúltima coluna.");
        if (columns.get(columns.size()-1).getType()!=ColumnType.CANCELAMENTO)
            throw new IllegalArgumentException("CANCELAMENTO deve ser a última coluna.");

        Board board = new Board(name);
        columns.forEach(board::addColumn);
        return boardRepo.save(board);
    }

    @Transactional
    public void deleteBoard(Long id) { boardRepo.deleteById(id); }

    public List<BoardColumn> listColumns(Long boardId) {
        return colRepo.findByBoardIdOrderByOrderIndex(boardId);
    }

    public Board getOrThrow(Long id) {
        return boardRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Board não encontrado"));
    }
}