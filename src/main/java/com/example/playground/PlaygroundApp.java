package com.example.playground;

import com.example.playground.questions.EasyQuestions;
import com.example.playground.questions.MediumQuestions;
import com.example.playground.questions.HardQuestions;

public class PlaygroundApp {
    public static void main(String[] args) {
        System.out.println("=== EASY QUESTIONS ===");
        EasyQuestions.run();

        System.out.println("\n=== MEDIUM QUESTIONS ===");
        MediumQuestions.run();

        System.out.println("\n=== HARD QUESTIONS ===");
        HardQuestions.run();
    }
}
