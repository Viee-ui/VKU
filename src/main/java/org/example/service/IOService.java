package org.example.service;

import org.example.model.Pet;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class IOService {

    private static final String FILE_NAME = "pets.txt";

    public void savePets(List<Pet> pets) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            oos.writeObject(pets);
            System.out.println("Saved pets to file successfully!");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Pet> getPets() {
        List<Pet> pets = new ArrayList<>();

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(FILE_NAME))) {

            pets = (List<Pet>) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        return pets;
    }
}