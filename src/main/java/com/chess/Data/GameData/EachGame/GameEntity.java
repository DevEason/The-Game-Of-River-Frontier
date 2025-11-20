package com.chess.Data.GameData.EachGame;

import com.chess.Data.GameData.EachGame.Players.Players;
import com.chess.Data.GameData.EachGame.SingleGameSetting.SingleGameSetting;
import com.chess.Data.GameData.EachGame.Time.GameTime;

public record GameEntity(GameTime gameTime, Players players, SingleGameSetting setting){

}
