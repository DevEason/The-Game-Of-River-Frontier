package com.chess.Data.GameData.AllGames;

import com.chess.Data.GameData.EachGame.GameEntity;

import java.util.ArrayList;
import java.util.List;

public class GameList {
    private static final List<GameEntity> gameList = new ArrayList<>();

    public void addGameList(GameEntity gameEntity){
        gameList.add(gameEntity);
    }

    public void deleteGameList(GameEntity gameEntity){
        gameList.remove(gameEntity);
    }

    public List<GameEntity> getGameList(){
        return gameList;
    }
}
