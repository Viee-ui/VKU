package org.example.model;

import java.io.Serializable;

public class Pet implements Serializable {

    private String name;
    private String type;
    private int age;

    public Pet(String name, String type, int age) {
        this.name = name;
        this.type = type;
        this.age = age;
    }

    public void makeNoise() {
        switch (type.toLowerCase()) {
            case "cat":
                System.out.println(name + " cat says meow");
                break;
            case "dog":
                System.out.println(name + " dog says woof");
                break;
            case "chicken":
            System.out.println(name + " chicken says cục tác cục cục cục tác");
            default:
                System.out.println(name + " " + type + " makes a noise");
        }
    }

    @Override
    public String toString() {
        return "Pet [type=" + type + ", name=" + name + ", age=" + age + "]";
    }
}