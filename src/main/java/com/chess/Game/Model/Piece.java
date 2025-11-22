package com.chess.Game.Model;

import com.chess.UI.component.otherComponents.PieceComponent;

/**
 *Part Role value
 * 每个棋子信息的大集合，可以随处访问该棋子
 *
 * @author Eason
 *
 */
public enum Piece {
    Red_Boss(Part.Red, Role.Boss, Value.Boss, new PieceComponent("帥")),

    Red_Advisor(Part.Red, Role.Advisor, Value.Advisor, new PieceComponent("仕")),

    Red_Elephant1(Part.Red, Role.Elephant, Value.Elephant, new PieceComponent("相")),
    Red_Elephant2(Part.Red, Role.Elephant, Value.Elephant, new PieceComponent("相")),

    Red_Horse1(Part.Red, Role.Horse, Value.Horse, new PieceComponent("馬")),
    Red_Horse2(Part.Red, Role.Horse, Value.Horse, new PieceComponent("馬")),

    Red_Car1(Part.Red, Role.Car, Value.Horse, new PieceComponent("車")),
    Red_Car2(Part.Red, Role.Car, Value.Horse, new PieceComponent("車")),

    Red_Cannon1(Part.Red, Role.Cannon, Value.Cannon, new PieceComponent("砲")),
    Red_Cannon2(Part.Red, Role.Cannon, Value.Cannon, new PieceComponent("砲")),

    Red_Solider1(Part.Red, Role.Soldier, Value.Soldier, new PieceComponent("兵")),
    Red_Solider2(Part.Red, Role.Soldier, Value.Soldier, new PieceComponent("兵")),
    Red_Solider3(Part.Red, Role.Soldier, Value.Soldier, new PieceComponent("兵")),
    Red_Solider4(Part.Red, Role.Soldier, Value.Soldier, new PieceComponent("兵")),
    Red_Solider5(Part.Red, Role.Soldier, Value.Soldier, new PieceComponent("兵")),


    Black_Boss(Part.Black, Role.Boss, Value.Boss, new PieceComponent("將")),

    Black_Advisor(Part.Black, Role.Advisor, Value.Advisor, new PieceComponent("士")),

    Black_Elephant1(Part.Black, Role.Elephant, Value.Elephant, new PieceComponent("象")),
    Black_Elephant2(Part.Black, Role.Elephant, Value.Elephant, new PieceComponent("象")),

    Black_Horse1(Part.Black, Role.Horse, Value.Horse, new PieceComponent("馬")),
    Black_Horse2(Part.Black, Role.Horse, Value.Horse, new PieceComponent("馬")),

    Black_Car1(Part.Black, Role.Car, Value.Horse, new PieceComponent("車")),
    Black_Car2(Part.Black, Role.Car, Value.Horse, new PieceComponent("車")),

    Black_Cannon1(Part.Black, Role.Cannon, Value.Cannon, new PieceComponent("炮")),
    Black_Cannon2(Part.Black, Role.Cannon, Value.Cannon, new PieceComponent("炮")),

    Black_Solider1(Part.Black, Role.Soldier, Value.Soldier, new PieceComponent("卒")),
    Black_Solider2(Part.Black, Role.Soldier, Value.Soldier, new PieceComponent("卒")),
    Black_Solider3(Part.Black, Role.Soldier, Value.Soldier, new PieceComponent("卒")),
    Black_Solider4(Part.Black, Role.Soldier, Value.Soldier, new PieceComponent("卒")),
    Black_Solider5(Part.Black, Role.Soldier, Value.Soldier, new PieceComponent("卒"));


    public final Part part;
    public final Role role;
    public final Value value;
    public final PieceComponent pieceComponent;

    Piece(Part part, Role role, Value value, PieceComponent pieceComponent){
        this.part = part;
        this.role = role;
        this.value = value;
        this.pieceComponent = pieceComponent;
    }
}
