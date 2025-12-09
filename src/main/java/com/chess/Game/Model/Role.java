package com.chess.Game.Model;

import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.abs;

/**
 * @author LWAN
 */
public enum Role
{
    //将帅：
    Boss(1, new Rule() {

        //将帅走子：只能走一格且只能横竖走
        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to)
        {
            Piece[][] nextPieces = Move.getNextPieces(pieces,new Move(pieces, from, to));
            if (willCauseBossFaceBoss(pieces, part, from, to))
            {
                return false;
            }
            if (basicPreCheck(pieces, part, from, to))
            {
                if (abs(from.x - to.x) == 1 && (from.y - to.y) == 0)
                {
                    return State.isSafe(nextPieces, Part.getOpposite(part), to);
                }
                if (abs(from.y - to.y) == 1 && (from.x - to.x) == 0)
                {
                    return State.isSafe(nextPieces, Part.getOpposite(part), to);
                }
            }
            return false;
        }

        //将帅走子范围：宫内
        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place)
        {
            List<Place> result = new ArrayList<>();
            if (part == Part.Red)
            {
                for (int x = 3; x <= 5; x++)
                {
                    for (int y = 7; y <= 9; y++)
                    {
                        result.add(Place.of(x, y));
                    }
                }
                return result;
            }
            if (part == Part.Black)
            {
                for (int x = 3; x <= 5; x++)
                {
                    for (int y = 0; y <= 2; y++)
                    {
                        result.add(Place.of(x, y));
                    }
                }
                return result;
            }
            return List.of();
        }

//        @Override
//        public boolean willCauseBossFaceBoss(Piece[][] pieces, Part part, Place from, Place to)
//        {
//            Place enemyBossPlace = getBossPlace(pieces, getOpposite(part));
//            return to.x == enemyBossPlace.x &&
//                    !hasBlock(pieces, to, enemyBossPlace);
//        }
    }),

    //士：
    Advisor(2, new Rule() {

        //士走子：只能走一格且只能斜着走
        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to)
        {
            Piece[][] nextPieces = Move.getNextPieces(pieces,new Move(pieces, from, to));
            if (willCauseBossFaceBoss(pieces, part, from, to))
            {
                return false;
            }
            if (basicPreCheck(pieces, part, from, to))
            {
                if (abs(from.x - to.x) == 1 && abs(from.y - to.y) == 1)
                {
                    return State.isSafe(nextPieces, Part.getOpposite(part), State.getBossPlace(pieces, part));
                }
            }
            return false;
        }

        //士走子范围：宫内
        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place)
        {
            List<Place> result = new ArrayList<>();
            if (part == Part.Red)
            {
                for (int x = 3; x <= 5; x++)
                {
                    for (int y = 7; y <= 9; y++)
                    {
                        result.add(Place.of(x, y));
                    }
                }
                return result;
            }
            if (part == Part.Black)
            {
                for (int x = 3; x <= 5; x++)
                {
                    for (int y = 0; y <= 2; y++)
                    {
                        result.add(Place.of(x, y));
                    }
                }
                return result;
            }
            return List.of();
        }

//        @Override
//        public boolean willCauseBossFaceBoss(Piece[][] pieces, Part part, Place from, Place to)
//        {
//            Place myBossPlace = getBossPlace(pieces, part);
//            Place enemyBossPlace = getBossPlace(pieces, getOpposite(part));
//            return !hasBlock(pieces, from, myBossPlace)
//                    &&
//                    !hasBlock(pieces, from, enemyBossPlace);
//        }
    }),

    //象：
    Elephant(3, new Rule() {

        //象走子：只能走田字且不能被堵象眼
        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to)
        {
            Piece[][] nextPieces = Move.getNextPieces(pieces,new Move(pieces, from, to));
            if (willCauseBossFaceBoss(pieces, part, from, to))
            {
                return false;
            }
            if (basicPreCheck(pieces, part, from, to))
            {
                Place eyePlace = Place.of((from.x + to.x)/2, (from.y + to.y)/2);
                int legNature = getPlaceNature(pieces, part, eyePlace);
                if (abs(from.x - to.x) == 2 && abs(from.y - to.y) == 2
                    &&
                    legNature == 0)
                {
                    return State.isSafe(nextPieces, Part.getOpposite(part), State.getBossPlace(pieces, part));
                }
            }
            return false;
        }

        //象走子范围：营内
        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place)
        {
            List<Place> result = new ArrayList<>();
            //红方：
            if (part == Part.Red)
            {
                for (int x = 0; x <= 8; x++)
                {
                    for (int y = 5; y <= 9; y++)
                    {
                        result.add(Place.of(x, y));
                    }
                }
            }
            //黑方：
            if (part == Part.Black)
            {
                for (int x = 0; x <= 8; x++)
                {
                    for (int y = 0; y <= 4; y++)
                    {
                        result.add(Place.of(x, y));
                    }
                }
            }
            return result;
        }

//        @Override
//        public boolean willCauseBossFaceBoss(Piece[][] pieces, Part part, Place from, Place to)
//        {
//            Place myBossPlace = getBossPlace(pieces, part);
//            Place enemyBossPlace = getBossPlace(pieces, getOpposite(part));
//            return !hasBlock(pieces, from, myBossPlace)
//                    &&
//                    !hasBlock(pieces, from, enemyBossPlace);
//        }
    }),

    //马：
    Horse(4, new Rule() {

        //马走子：只能日字且不能蹩马脚
        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to)
        {
            Piece[][] nextPieces = Move.getNextPieces(pieces,new Move(pieces, from, to));
            if (willCauseBossFaceBoss(pieces, part, from, to))
            {
                return false;
            }
            if (basicPreCheck(pieces, part, from, to))
            {
                Place eyePlace = Place.of(from.x + (int) ((to.x - from.x)/2), from.y + (int) ((to.y - from.y)/2));
                int eyeNature = getPlaceNature(pieces, part, eyePlace);
                if (((abs(from.x - to.x) ==2 && abs(from.y - to.y) == 1)
                    ||
                    (abs(from.x - to.x) == 1 && abs(from.y - to.y) == 2))
                    &&
                    eyeNature == 0)
                {
                    return State.isSafe(nextPieces, Part.getOpposite(part), State.getBossPlace(pieces, part));
                }
                return false;
            }
            return false;
        }

        //马走子范围：所有位置
        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place)
        {
            List<Place> result = new ArrayList<>();
            for (int x = 0; x < pieces.length; x++)
            {
                for (int y = 0; y < pieces[x].length; y++)
                {
                    result.add(Place.of(x, y));
                }
            }
            return result;
        }

//        @Override
//        public boolean willCauseBossFaceBoss(Piece[][] pieces, Part part, Place from, Place to)
//        {
//            Place myBossPlace = getBossPlace(pieces, part);
//            Place enemyBossPlace = getBossPlace(pieces, getOpposite(part));
//            return !hasBlock(pieces, from, myBossPlace)
//                    &&
//                    !hasBlock(pieces, from, enemyBossPlace);
//        }
    }),

    //车：
    Car(5, new Rule() {

        //车走子：走直线且不能有阻挡
        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to)
        {
            Piece[][] nextPieces = Move.getNextPieces(pieces,new Move(pieces, from, to));
            if (willCauseBossFaceBoss(pieces, part, from, to))
            {
                return false;
            }
            if (basicPreCheck(pieces, part, from, to))
            {
                if (!hasBlock(pieces, from, to))
                {
                    return State.isSafe(nextPieces, Part.getOpposite(part), State.getBossPlace(pieces, part));
                }
            }
            return false;
        }

        //车走子范围：以所在位置为中心的十字
        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place)
        {
            List<Place> result = new ArrayList<>();
            //横
            for (int x = 0; x < pieces.length; x++)
            {
                result.add(Place.of(x, place.y));
            }
            //竖
            for (int y = 0; y < pieces[place.x].length; y++)
            {
                result.add(Place.of(place.x, y));
            }
            return result;
        }

    }),

    //炮：
    Cannon(6, new Rule() {

        //炮走子：走直线且不能有阻挡除非是隔一个子可以吃
        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to)
        {
            Piece[][] nextPieces = Move.getNextPieces(pieces,new Move(pieces, from, to));
            Place bossPlace = State.getBossPlace(pieces, part);
            if (willCauseBossFaceBoss(pieces, part, from, to))
            {
                return false;
            }
            if (basicPreCheck(pieces, part, from, to))
            {
                if (!hasBlock(pieces, from, to) && getPlaceNature(pieces, part, to) == 0)
                {
                    return State.isSafe(nextPieces, Part.getOpposite(part), bossPlace);
                }
                if (getPlaceNature(pieces, part, to) == -1
                    &&
                    hasOneBlock(pieces, from, to))
                {
                    return State.isSafe(nextPieces, Part.getOpposite(part), bossPlace);
                }
            }
            return false;
        }

        //炮走子范围：所在位置为中心的十字
        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place)
        {
            List<Place> result = new ArrayList<>();
            //横
            for (int x = 0; x < pieces.length; x++)
            {
                result.add(Place.of(x, place.y));
            }
            //竖
            for (int y = 0; y < pieces[place.x].length; y++)
            {
                result.add(Place.of(place.x, y));
            }
            return result;
        }

//        @Override
//        public boolean willCauseBossFaceBoss(Piece[][] pieces, Part part, Place from, Place to)
//        {
//            Place myBossPlace = getBossPlace(pieces, part);
//            Place enemyBossPlace = getBossPlace(pieces, Part.getOpposite(part));
//            return myBossPlace.x == enemyBossPlace.x;
//        }

        /**
         * 判断两位置间是否只有一个棋子
         * @param pieces 棋盘情况
         * @param first 第一个位置
         * @param second 第二个位置
         * return 是否只有一个棋子
         */
        public boolean hasOneBlock(Piece[][] pieces, Place first, Place second)
        {
            //同一位置
            if (first.x == second.x && first.y == second.y)
            {
                return false;
            }
            //同一列
            if (first.x == second.x && first.y != second.y)
            {
                int blockNumber = 0;
                for (int y = Math.min(first.y, second.y) + 1; y < Math.max(first.y, second.y); y++)
                {
                    if (pieces[first.x][y] != Piece.Null_Piece)
                    {
                        blockNumber++;
                    }
                }
                if (blockNumber == 1)
                {
                    return true;
                } else
                {
                    return false;
                }
            }
            //同一行
            if (first.x != second.x && first.y == second.y)
            {
                int blockNumber = 0;
                for (int x = Math.min(first.x, second.x) + 1; x < Math.max(first.x, second.x); x++)
                {
                    if (pieces[x][first.y] != Piece.Null_Piece)
                    {
                        blockNumber++;
                    }
                }
                if (blockNumber == 1)
                {
                    return true;
                } else
                {
                    return false;
                }
            }
            //不是同一行也不是同一列
            return false;
        }
    }),

    //兵、卒：
    Soldier(7, new Rule()
    {
        //兵走子：只能向前一步，过河后可以左右走
        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to)
        {
            Piece[][] nextPieces = Move.getNextPieces(pieces,new Move(pieces, from, to));
            Place bossPlace = State.getBossPlace(pieces, part);
            if (willCauseBossFaceBoss(pieces, part, from, to))
            {
                return false;
            }
            if (basicPreCheck(pieces, part, from, to))
            {
                //红兵
                if (part == Part.Red)
                {
                    //未过河
                    if (from.y >= 5)
                    {
                        if (from.y - to.y == 1 && from.x == to.x)
                        {
                            return State.isSafe(nextPieces, Part.getOpposite(part), bossPlace);
                        } else
                        {
                            return false;
                        }
                    }
                    //已过河
                    if (from.y <= 4 && from.y >= 0)
                    {
                        if (from.y - to.y == 1 && from.x == to.x)
                        {
                            return State.isSafe(nextPieces, Part.getOpposite(part), bossPlace);
                        } else if (abs(from.x - to.x) == 1 && from.y == to.y)
                        {
                            return State.isSafe(nextPieces, Part.getOpposite(part), bossPlace);
                        } else
                        {
                            return false;
                        }
                    }
                }
                //黑兵
                if (part == Part.Black)
                {
                    //未过河
                    if (from.y <= 4)
                    {
                        if (from.y - to.y == -1 && from.x == to.x)
                        {
                            return State.isSafe(nextPieces, Part.getOpposite(part), bossPlace);
                        } else
                        {
                            return false;
                        }
                    }
                    //已过河
                    if (from.y <= 9 && from.y >= 5)
                    {
                        if (from.y - to.y == -1 && from.x == to.x)
                        {
                            return State.isSafe(nextPieces, Part.getOpposite(part), bossPlace);
                        } else if (abs(from.x - to.x) == 1 && from.y == to.y)
                        {
                            return State.isSafe(nextPieces, Part.getOpposite(part), bossPlace);
                        } else
                        {
                            return false;
                        }
                    }
                }
            }
            return false;
        }

        //兵走子范围：只能向前
        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place)
        {
            List<Place> result = new ArrayList<>();
            //红兵
            if (part == Part.Red)
            {
                for (int x = 0; x < pieces.length; x++)
                {
                    for (int y = 5; y >= 0; y--)
                    {
                        result.add(Place.of(x, y));
                    }
                }
            }
            //黑兵
            else
            {
                for (int x = 0; x < pieces.length; x++)
                {
                    for (int y = 4; y <= 9; y++)
                    {
                        result.add(Place.of(x, y));
                    }
                }
            }
            return result;
        }

//        @Override
//        public boolean willCauseBossFaceBoss(Piece[][] pieces, Part part, Place from, Place to)
//        {
//            Place myBossPlace = getBossPlace(pieces, part);
//            Place enemyBossPlace = getBossPlace(pieces, Part.getOpposite(part));
//            if (myBossPlace.x != enemyBossPlace.x) {
//                return false;
//            }
//            //红方兵
//            if (part == Part.Red)
//            {
//                //未过河
//                if (from.y >= 5 && from.y <= 9)
//                {
//                    return false;
//                }
//                //已过河
//                else if (from.y >= 0 && from.y <= 4)
//                {
//                    if ((!hasBlock(pieces, from, myBossPlace))
//                            &&
//                            (!hasBlock(pieces, from, enemyBossPlace))
//                            &&
//                            (from.x - to.x != 0)) {
//                        return true;
//                    }
//                }
//            }
//            //黑方兵
//            if (part == Part.Black)
//            {
//                //未过河
//                if (from.y >= 0 && from.y <= 4)
//                {
//                    return false;
//                }
//                //已过河
//                else if (from.y >= 5 && from.y <= 9)
//                {
//                    return (!hasBlock(pieces, from, myBossPlace))
//                            &&
//                            (!hasBlock(pieces, from, enemyBossPlace))
//                            &&
//                            (from.x - to.x != 0);
//                }
//            }
//            return false;
//        }
    });

    public static final int original = 0;
    public final Rule rule;

    //构造方法：
    Role(int original, Rule rule)
    {
        this.rule = rule;
    }
}
