package com.chess.Game.Model;

import com.chess.UI.component.otherComponents.PieceComponent;

import java.util.List;

/**
 *Part Role value
 * 每个棋子信息的大集合，可以随处访问该棋子
 *
 * @author Eason
 *
 */
public enum Piece {
    Red_Boss(Part.Red, Role.Boss, Value.Boss, Place.of(4,0),new PieceComponent("帥")),

    Red_Advisor1(Part.Red, Role.Advisor, Value.Advisor, Place.of(3,0),new PieceComponent("仕")),
    Red_Advisor2(Part.Red, Role.Advisor, Value.Advisor, Place.of(5,0),new PieceComponent("仕")),

    Red_Elephant1(Part.Red, Role.Elephant, Value.Elephant, Place.of(2,0),new PieceComponent("相")),
    Red_Elephant2(Part.Red, Role.Elephant, Value.Elephant, Place.of(6,0),new PieceComponent("相")),

    Red_Horse1(Part.Red, Role.Horse, Value.Horse, Place.of(1,0),new PieceComponent("馬")),
    Red_Horse2(Part.Red, Role.Horse, Value.Horse, Place.of(7,0),new PieceComponent("馬")),

    Red_Car1(Part.Red, Role.Car, Value.Horse, Place.of(0,0),new PieceComponent("車")),
    Red_Car2(Part.Red, Role.Car, Value.Horse, Place.of(8,0),new PieceComponent("車")),

    Red_Cannon1(Part.Red, Role.Cannon, Value.Cannon, Place.of(1,2),new PieceComponent("砲")),
    Red_Cannon2(Part.Red, Role.Cannon, Value.Cannon, Place.of(7,2),new PieceComponent("砲")),

    Red_Solider1(Part.Red, Role.Soldier, Value.Soldier, Place.of(0,3),new PieceComponent("兵")),
    Red_Solider2(Part.Red, Role.Soldier, Value.Soldier, Place.of(2,3),new PieceComponent("兵")),
    Red_Solider3(Part.Red, Role.Soldier, Value.Soldier, Place.of(4,3),new PieceComponent("兵")),
    Red_Solider4(Part.Red, Role.Soldier, Value.Soldier, Place.of(6,3),new PieceComponent("兵")),
    Red_Solider5(Part.Red, Role.Soldier, Value.Soldier, Place.of(8,3),new PieceComponent("兵")),


    Black_Boss(Part.Black, Role.Boss, Value.Boss, Place.of(4,9),new PieceComponent("將")),

    Black_Advisor1(Part.Black, Role.Advisor, Value.Advisor, Place.of(3,9),new PieceComponent("士")),
    Black_Advisor2(Part.Black, Role.Advisor, Value.Advisor, Place.of(5,9),new PieceComponent("士")),

    Black_Elephant1(Part.Black, Role.Elephant, Value.Elephant, Place.of(2,9),new PieceComponent("象")),
    Black_Elephant2(Part.Black, Role.Elephant, Value.Elephant, Place.of(6,9),new PieceComponent("象")),

    Black_Horse1(Part.Black, Role.Horse, Value.Horse, Place.of(1,9),new PieceComponent("馬")),
    Black_Horse2(Part.Black, Role.Horse, Value.Horse, Place.of(7,9),new PieceComponent("馬")),

    Black_Car1(Part.Black, Role.Car, Value.Horse, Place.of(0,9),new PieceComponent("車")),
    Black_Car2(Part.Black, Role.Car, Value.Horse, Place.of(8,9),new PieceComponent("車")),

    Black_Cannon1(Part.Black, Role.Cannon, Value.Cannon, Place.of(1,7),new PieceComponent("炮")),
    Black_Cannon2(Part.Black, Role.Cannon, Value.Cannon, Place.of(7,7),new PieceComponent("炮")),

    Black_Solider1(Part.Black, Role.Soldier, Value.Soldier, Place.of(0,6),new PieceComponent("卒")),
    Black_Solider2(Part.Black, Role.Soldier, Value.Soldier, Place.of(2,6),new PieceComponent("卒")),
    Black_Solider3(Part.Black, Role.Soldier, Value.Soldier, Place.of(4,6),new PieceComponent("卒")),
    Black_Solider4(Part.Black, Role.Soldier, Value.Soldier, Place.of(6,6),new PieceComponent("卒")),
    Black_Solider5(Part.Black, Role.Soldier, Value.Soldier, Place.of(8,6),new PieceComponent("卒"));


    public final Part part;
    public final Role role;
    public final Value value;
    public final Place defaultPlace;
    public final PieceComponent pieceComponent;

    public static final List<Piece> pieceList;
    static {
        pieceList = List.of(Piece.values());
    }
    Piece(Part part, Role role, Value value, Place defaultPlace, PieceComponent pieceComponent){
        this.part = part;
        this.role = role;
        this.value = value;
        this.defaultPlace = defaultPlace;
        this.pieceComponent = pieceComponent;
    }
}
