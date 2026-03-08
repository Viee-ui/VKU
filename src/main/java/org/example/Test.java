package org.example;

import org.example.model.Pet;
import org.example.service.IOService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.ArrayList;
import java.util.List;

public class Test {

    private IOService ioService;

    // Setter injection
    public void setIoService(IOService ioService) {
        this.ioService = ioService;
    }

    public static void main(String[] args) {

        ApplicationContext context = new ClassPathXmlApplicationContext("applicationContext.xml");

        Test test = context.getBean("testBean", Test.class);

        List<Pet> pets = new ArrayList<>();
        pets.add(new Pet("Mowzer", "cat", 2));
        pets.add(new Pet("Buddy", "dog", 3));
        pets.add(new Pet("Sunny", "chicken", 1));
        // Lưu file
        test.ioService.savePets(pets);

        // Read from file.txt
        List<Pet> savedPets = test.ioService.getPets();

        // Call makeNoise
        for (Pet pet : savedPets) {
            pet.makeNoise();
        }
    }
}