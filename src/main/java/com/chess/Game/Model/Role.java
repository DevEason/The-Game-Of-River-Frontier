package com.chess.Game.Model;

import java.util.List;

/**
 * @author LWAN
 */
public enum Role {
    Boss(new Rule() {

        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to) {
            return false;
        }

        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }

        @Override
        public List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }
    }),
    Advisor(new Rule() {

        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to) {
            return false;
        }

        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }

        @Override
        public List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }
    }),
    Elephant(new Rule() {

        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to) {
            return false;
        }

        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }

        @Override
        public List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }
    }),
    Horse(new Rule() {

        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to) {
            return false;
        }

        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }

        @Override
        public List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }
    }),
    Car(new Rule() {

        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to) {
            return false;
        }

        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }

        @Override
        public List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }
    }),
    Cannon(new Rule() {

        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to) {
            return false;
        }

        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }

        @Override
        public List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }
    }),
    Soldier(new Rule() {

        @Override
        public boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to) {
            return false;
        }

        @Override
        public List<Place> rangeCollect(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }

        @Override
        public List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place place) {
            return List.of();
        }
    });


    public final Rule rule;

    Role(Rule rule) {
        this.rule = rule;
    }

}
