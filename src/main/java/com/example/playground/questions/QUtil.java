package com.example.playground.questions;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class QUtil {
    static <T> void print(String title, T value) {
        System.out.println(title + ": " + value);
    }
    static <T> void printList(String title, List<T> list) {
        System.out.println(title + ": " + list);
    }
    static <K,V> void printMap(String title, Map<K,V> map) {
        System.out.println(title + ": " + map);
    }
}
