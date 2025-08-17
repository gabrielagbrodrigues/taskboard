package com.meuprojeto.taskboard.domain;

import com.meuprojeto.taskboard.domain.enums.ColumnType;
import jakarta.persistence.*;

@Entity
public class BoardColumn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Board board;  

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ColumnType type;

    @Column(nullable = false)
    private int orderIndex; 

    
    public BoardColumn() {}
    public BoardColumn(Board board, String name, ColumnType type, int orderIndex) {
        this.board = board;
        this.name = name;
        this.type = type;
        this.orderIndex = orderIndex;
    }

    
    public Long getId() { return id; }
    public Board getBoard() { return board; }
    public void setBoard(Board board) { this.board = board; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ColumnType getType() { return type; }
    public void setType(ColumnType type) { this.type = type; }
    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
}