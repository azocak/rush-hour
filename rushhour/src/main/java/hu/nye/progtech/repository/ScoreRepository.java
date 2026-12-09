package hu.nye.progtech.repository;

import hu.nye.progtech.model.PlayerScore;

import java.util.List;


public interface ScoreRepository {

    void recordWin(String playerName);

    List<PlayerScore> findAllOrderByWinsDesc();
}
