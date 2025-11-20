package com.chess;

import com.chess.Data.DataMover;
import com.chess.UI.window.EntryWindow;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class Main {
    static void main() throws Exception {
        DataMover.loadData();
        getEntryWindow().openWindow();
    }
}
