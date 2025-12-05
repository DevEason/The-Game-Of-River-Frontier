package com.chess.Game.Model;

import com.chess.UI.component.otherComponents.PieceComponent;

import java.util.ArrayList;
import java.util.List;

/**
 *Part Role value Place PieceComponent
 * 每个棋子信息的大集合，可以随处访问该棋子
 *
 * @author Eason
 *
 */
public enum Piece {

    Black_Boss(Part.Black, "將", Role.Boss, Value.Boss, Place.of(4,0)),

    Black_Advisor1(Part.Black, "士", Role.Advisor, Value.Advisor, Place.of(3,0)),
    Black_Advisor2(Part.Black, "士", Role.Advisor, Value.Advisor, Place.of(5,0)),

    Black_Elephant1(Part.Black, "象", Role.Elephant, Value.Elephant, Place.of(2,0)),
    Black_Elephant2(Part.Black, "象", Role.Elephant, Value.Elephant, Place.of(6,0)),

    Black_Horse1(Part.Black, "馬", Role.Horse, Value.Horse, Place.of(1,0)),
    Black_Horse2(Part.Black, "馬", Role.Horse, Value.Horse, Place.of(7,0)),

    Black_Car1(Part.Black, "車", Role.Car, Value.Horse, Place.of(0,0)),
    Black_Car2(Part.Black, "車", Role.Car, Value.Horse, Place.of(8,0)),

    Black_Cannon1(Part.Black, "炮", Role.Cannon, Value.Cannon, Place.of(1,2)),
    Black_Cannon2(Part.Black, "炮", Role.Cannon, Value.Cannon, Place.of(7,2)),

    Black_Solider1(Part.Black, "卒", Role.Soldier, Value.Soldier, Place.of(0,3)),
    Black_Solider2(Part.Black, "卒", Role.Soldier, Value.Soldier, Place.of(2,3)),
    Black_Solider3(Part.Black, "卒", Role.Soldier, Value.Soldier, Place.of(4,3)),
    Black_Solider4(Part.Black, "卒", Role.Soldier, Value.Soldier, Place.of(6,3)),
    Black_Solider5(Part.Black, "卒", Role.Soldier, Value.Soldier, Place.of(8,3)),


    Red_Boss(Part.Red, "帥", Role.Boss, Value.Boss, Place.of(4,9)),

    Red_Advisor1(Part.Red, "仕", Role.Advisor, Value.Advisor, Place.of(3,9)),
    Red_Advisor2(Part.Red, "仕", Role.Advisor, Value.Advisor, Place.of(5,9)),

    Red_Elephant1(Part.Red, "相", Role.Elephant, Value.Elephant, Place.of(2,9)),
    Red_Elephant2(Part.Red, "相", Role.Elephant, Value.Elephant, Place.of(6,9)),

    Red_Horse1(Part.Red, "馬", Role.Horse, Value.Horse, Place.of(1,9)),
    Red_Horse2(Part.Red, "馬", Role.Horse, Value.Horse, Place.of(7,9)),

    Red_Car1(Part.Red, "車", Role.Car, Value.Horse, Place.of(0,9)),
    Red_Car2(Part.Red, "車", Role.Car, Value.Horse, Place.of(8,9)),

    Red_Cannon1(Part.Red, "砲", Role.Cannon, Value.Cannon, Place.of(1,7)),
    Red_Cannon2(Part.Red, "砲", Role.Cannon, Value.Cannon, Place.of(7,7)),

    Red_Solider1(Part.Red, "兵", Role.Soldier, Value.Soldier, Place.of(0,6)),
    Red_Solider2(Part.Red, "兵", Role.Soldier, Value.Soldier, Place.of(2,6)),
    Red_Solider3(Part.Red, "兵", Role.Soldier, Value.Soldier, Place.of(4,6)),
    Red_Solider4(Part.Red, "兵", Role.Soldier, Value.Soldier, Place.of(6,6)),
    Red_Solider5(Part.Red, "兵", Role.Soldier, Value.Soldier, Place.of(8,6)),

    Null_Piece(null,null,null,null,Place.NULL_PLACE);

    public final Part part;
    public final String name;
    public final Role role;
    public final Value value;
    public final Place defaultPlace;
    public Place currentPlace;
    public final PieceComponent pieceComponent;

    public static final List<Piece> pieceList;
    static {
        pieceList = List.of(Piece.values());
    }

    public static Piece[][] currentPieces;
    static{
        initPieces();
    }

    public static final Piece[][] Null_Pieces = new Piece[9][10];
    static{
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 10; j++) {
                Null_Pieces[i][j] = Null_Piece;
            }
        }
    }

    Piece(Part part, String name, Role role, Value value, Place defaultPlace){
        this.part = part;
        this.name = name;
        this.role = role;
        this.value = value;
        this.defaultPlace = defaultPlace;
        this.currentPlace = defaultPlace;
        this.pieceComponent = new PieceComponent(this);
    }

    public static void updateCurrentPieces(){
        currentPieces = new Piece[9][10];
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 10; j++) {
                currentPieces[i][j] = Null_Piece;
            }
        }
        for(Piece piece : pieceList){
            if(piece != Null_Piece & piece.isAlive()){
                currentPieces[piece.currentPlace.x][piece.currentPlace.y] = piece;
            }
        }
    }

    public static void initPieces(){
        currentPieces = new Piece[9][10];
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 10; j++) {
                currentPieces[i][j] = Null_Piece;
            }
        }
        for(Piece piece : pieceList){
            if(piece != Null_Piece){
                currentPieces[piece.defaultPlace.x][piece.defaultPlace.y] = piece;
                piece.currentPlace = piece.defaultPlace;
            }
        }
    }

    public static Piece[][] copyCurrentPieces() {
        return copyPieces(currentPieces);
    }

    public static Piece[][] copyPieces(Piece[][] pieces){
        Piece[][] copy = new Piece[9][10];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(pieces[i], 0, copy[i], 0, 10);
        }
        return copy;
    }

    public boolean isAlive(){
        return currentPlace != Place.NULL_PLACE;
    }

    public String toString(){
        return part.toString()+name;
    }
}