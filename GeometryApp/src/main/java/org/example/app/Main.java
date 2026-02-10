package org.example.app;

import org.example.geometry.Circle;
import org.example.shape3d.Sphere;

public class Main {
    public static void main(String[] args) {
        Circle circle = new Circle(5);
        Sphere sphere = new Sphere(3);

        System.out.println(circle);
        System.out.println(sphere);
    }
}