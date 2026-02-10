package org.example.shape3d;

public class Sphere {
    private double radius;

    public Sphere(double radius) {
        this.radius = radius;
    }

    public double getVolume() {
        return (4.0 / 3.0) * Math.PI * Math.pow(radius, 3);
    }

    public double getSurfaceArea() {
        return 4 * Math.PI * radius * radius;
    }

    @Override
    public String toString() {
        return String.format("Sphere[radius=%.2f, volume=%.2f, surface=%.2f]",
                             radius, getVolume(), getSurfaceArea());
    }
}
