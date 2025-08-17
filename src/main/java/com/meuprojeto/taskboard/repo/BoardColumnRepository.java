package com.meuprojeto.taskboard.repo;

import com.meuprojeto.taskboard.domain.BoardColumn;
import com.meuprojeto.taskboard.domain.enums.ColumnType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoardColumnRepository extends JpaRepository<BoardColumn, Long> {
    List<BoardColumn> findByBoardIdOrderByOrderIndex(Long boardId);
    Optional<BoardColumn> findByBoardIdAndType(Long boardId, ColumnType type);
    Optional<BoardColumn> findByBoardIdAndOrderIndex(Long boardId, int orderIndex);
}