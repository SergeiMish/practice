package org.example;

import java.lang.reflect.Array;

public class Main {

    public static <T> T[] filter(T[] array, Filter<T> filter) {
        T[] result = (T[]) Array.newInstance(array.getClass().getComponentType(), array.length);
        for (int i = 0; i < array.length; i++) {
            result[i] = filter.apply(array[i]);
        }
        return result;
    }

    static void main(String[] args) {

        Integer[] array = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        Integer[] result = filter(array, (Integer item) -> item * 2);
        for (Integer item : result) {
            System.out.println(item);
        }
    }

    @FunctionalInterface
    interface Filter<T> {
        T apply(T item);
    }
}

