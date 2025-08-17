package com.meuprojeto.taskboard.service;

import com.meuprojeto.taskboard.domain.BoardColumn;
import com.meuprojeto.taskboard.domain.Card;
import com.meuprojeto.taskboard.domain.enums.ColumnType;
import com.meuprojeto.taskboard.repo.BoardColumnRepository;
import com.meuprojeto.taskboard.repo.CardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CardService {

    private final CardRepository cardRepo;
    private final BoardColumnRepository colRepo;

    public CardService(CardRepository cardRepo, BoardColumnRepository colRepo) {
        this.cardRepo = cardRepo;
        this.colRepo = colRepo;
    }

    @Transactional
    public Card createCard(Long boardId, String title, String description) {
        BoardColumn initial = colRepo.findByBoardIdAndType(boardId, ColumnType.INICIAL)
                .orElseThrow(() -> new IllegalArgumentException("Coluna INICIAL não encontrada."));
        Card c = new Card(initial, title, description);
        return cardRepo.save(c);
    }

    @Transactional
    public Card moveToNext(Long cardId) {
        Card c = cardRepo.findById(cardId).orElseThrow(() -> new IllegalArgumentException("Card não encontrado"));
        if (c.isLocked()) throw new IllegalStateException("Card está bloqueado.");
        BoardColumn cur = c.getColumn();
        if (cur.getType()==ColumnType.FINAL || cur.getType()==ColumnType.CANCELAMENTO)
            throw new IllegalStateException("Não é possível mover a partir de FINAL/CANCELAMENTO.");

        BoardColumn next = colRepo.findByBoardIdAndOrderIndex(cur.getBoard().getId(), cur.getOrderIndex()+1)
                .orElseThrow(() -> new IllegalStateException("Próxima coluna inexistente."));

        c.setColumn(next);
        return cardRepo.save(c);
    }

    @Transactional
    public Card cancelCard(Long cardId) {
        Card c = cardRepo.findById(cardId).orElseThrow(() -> new IllegalArgumentException("Card não encontrado"));
        if (c.isLocked()) throw new IllegalStateException("Card está bloqueado.");
        if (c.getColumn().getType()==ColumnType.FINAL)
            throw new IllegalStateException("Card em FINAL não pode ser cancelado.");

        BoardColumn cancel = colRepo.findByBoardIdAndType(c.getColumn().getBoard().getId(), ColumnType.CANCELAMENTO)
                .orElseThrow(() -> new IllegalStateException("Coluna de CANCELAMENTO não encontrada."));

        c.setColumn(cancel);
        return cardRepo.save(c);
    }

    @Transactional
    public Card lock(Long cardId) {
        Card c = cardRepo.findById(cardId).orElseThrow(() -> new IllegalArgumentException("Card não encontrado"));
        if (c.isLocked()) throw new IllegalStateException("Card já está bloqueado.");
        c.setLocked(true);
        return cardRepo.save(c);
    }

    @Transactional
    public Card unlock(Long cardId) {
        Card c = cardRepo.findById(cardId).orElseThrow(() -> new IllegalArgumentException("Card não encontrado"));
        if (!c.isLocked()) throw new IllegalStateException("Card não está bloqueado.");
        c.setLocked(false);
        return cardRepo.save(c);
    }

    public List<Card> listByBoard(Long boardId) {
        return cardRepo.findByColumnBoardId(boardId);
    }
}