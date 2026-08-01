package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Resource resource1 = Resource.getInstance();
        System.out.println(resource1);
        Resource resource2 = Resource.getInstance();
        System.out.println(resource2);
    }
}