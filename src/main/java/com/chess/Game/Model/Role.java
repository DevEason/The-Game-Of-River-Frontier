package com.chess.Game.Model;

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
