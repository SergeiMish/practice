package org.example;

import java.io.Console;

public class Main {
    public static void main(String[] args) {

        CustomStringBuilder cs = new CustomStringBuilder();
        cs.append("Hello").append("World").append("!!!");
        cs.undo();
        System.out.println(cs);
    }
}
