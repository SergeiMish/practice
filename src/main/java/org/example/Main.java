package org.example;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static <T> Map<T, Integer> countElements(T[] array) {
        Map<T, Integer> map = new HashMap<>();

        for (T element : array) {
            int currentCount = map.getOrDefault(element, 0);
            map.put(element, currentCount + 1);
        }

        return map;
    }

    public static void main(String[] args) {

        String[] words = {"a", "b", "a", "c", "b", "a"};
        Map<String, Integer> result = countElements(words);

        System.out.println(result);
    }
}