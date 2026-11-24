package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.model.PlayerScore;

import java.util.List;

public interface ScoreRepository {
    void registerPlayer(String name);

    void addWin(String name);

    List<PlayerScore> findAll();
}