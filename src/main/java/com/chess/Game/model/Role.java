package com.chess.Game.model;

import java.util.List;

/**
 * @author LWAN
 */
public enum Role {
    Boss(new Rule() {

    }),
    Advisor(new Rule() {

    }),
    Elephant(new Rule() {

    }),
    Horse(new Rule() {

    }),
    Car(new Rule() {

    }),
    Cannon(new Rule() {

    }),
    Soldier(new Rule() {

    });


    public final Rule rule;

    Role(Rule rule) {
        this.rule = rule;
    }

}
