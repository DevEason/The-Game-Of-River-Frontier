package edu.sustech.xiangqi.model;

/**
 * 马
 */
public class HorsePiece extends AbstractPiece {

    public HorsePiece(String name, int row, int col, boolean isRed) {
        super(name, row, col, isRed);
    }

    @Override
    public boolean canMoveTo(int targetRow, int targetCol, ChessBoardModel model) {
        if(model.getPieceAt(targetRow,targetCol)!=null)return false;
        int rowMove = targetRow - getRow();
        int colMove = targetCol - getCol();
        if(Math.abs(rowMove * colMove) != 2)return false;
        int rowTmp=0, colTmp=0;
        switch (rowMove){
            case -2: rowTmp = -1;break;
            case 2: rowTmp = 1;break;
            default:break;
        }
        switch (colMove){
            case -2: colTmp = -1;break;
            case 2: colTmp = 1;break;
            default:break;
        }
        int legRow = getRow() + rowTmp;
        int legCol = getCol() + colTmp;
        if(model.getPieceAt(legRow,legCol)!=null)return false;
        return true;
    }
}
