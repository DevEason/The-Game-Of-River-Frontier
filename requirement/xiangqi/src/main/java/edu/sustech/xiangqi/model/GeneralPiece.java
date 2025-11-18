package edu.sustech.xiangqi.model;

/**
 * 帅/将
 */
public class GeneralPiece extends AbstractPiece {

    public GeneralPiece(String name, int row, int col, boolean isRed) {
        super(name, row, col, isRed);
    }

    @Override
    public boolean canMoveTo(int targetRow, int targetCol, ChessBoardModel model) {
        if(model.getPieceAt(targetRow,targetCol)!=null)return false;
        if(targetCol != 3 && targetCol != 4 && targetCol != 5)return false;
        if(isRed()){
            if(targetRow!=7 && targetRow!=8 && targetRow != 9)return false;
        }
        else{
            if(targetRow!=0 && targetRow!=1 && targetRow != 2)return false;
        }
        if(Math.abs(targetCol - this.getCol())>=2 || Math.abs(targetRow - this.getRow())>=2)return false;
        if(Math.abs(targetCol - this.getCol())==1 && Math.abs(targetRow - this.getRow())==1)return false;
//        int rowPointer = getRow(), colPointer = getCol();
//        if(isRed()){
//            while(rowPointer>=0){
//                if(!model.getPieceAt(rowPointer,colPointer).getName().equals("將")
//                        && model.getPieceAt(rowPointer,colPointer)!=null) return false;
//                rowPointer--;
//            }
//        }else{
//                while(rowPointer<=9){
//                    if(!model.getPieceAt(rowPointer,colPointer).getName().equals("將")
//                            && model.getPieceAt(rowPointer,colPointer)!=null) return false;
//                    rowPointer++;
//                }
//        }
        return true;
    }
}
