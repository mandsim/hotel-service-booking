package com.hotelbooking.config;

import com.hotelbooking.model.*;
import com.hotelbooking.repository.*;
import com.hotelbooking.repository.CityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Инициализатор тестовых данных при запуске приложения
 */
@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final OwnerRepository ownerRepository;
    private final CustomerRepository customerRepository;
    private final AvailabilityRepository availabilityRepository;
    private final CityRepository cityRepository;

    @Autowired
    public DataInitializer(PropertyRepository propertyRepository, 
                          RoomRepository roomRepository,
                          OwnerRepository ownerRepository,
                          CustomerRepository customerRepository,
                          AvailabilityRepository availabilityRepository,
                          CityRepository cityRepository) {
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
        this.ownerRepository = ownerRepository;
        this.customerRepository = customerRepository;
        this.availabilityRepository = availabilityRepository;
        this.cityRepository = cityRepository;
    }

    @Override
    public void run(String... args) {
        if (propertyRepository.count() == 0) {
            initializeTestData();
        }
    }

    private void initializeTestData() {
        Owner owner1 = new Owner("Иван Петров", "owner1@example.com", "password123");
        Owner owner2 = new Owner("Мария Сидорова", "owner2@example.com", "password123");
        Owner owner3 = new Owner("Алексей Иванов", "owner3@example.com", "password123");
        
        owner1 = ownerRepository.save(owner1);
        owner2 = ownerRepository.save(owner2);
        owner3 = ownerRepository.save(owner3);

        Customer customer1 = new Customer("Анна Смирнова", "customer1@example.com", "password123", "+79991234567");
        Customer customer2 = new Customer("Дмитрий Козлов", "customer2@example.com", "password123", "+79997654321");
        
        customerRepository.save(customer1);
        customerRepository.save(customer2);

        City moscow = cityRepository.findByName("Москва").orElseGet(() -> {
            City city = new City("Москва");
            return cityRepository.save(city);
        });
        City sochi = cityRepository.findByName("Сочи").orElseGet(() -> {
            City city = new City("Сочи");
            return cityRepository.save(city);
        });
        City spb = cityRepository.findByName("Санкт-Петербург").orElseGet(() -> {
            City city = new City("Санкт-Петербург");
            return cityRepository.save(city);
        });

        Property property1 = new Property("Гранд Отель", moscow, "Ленина", "10", "Роскошный отель в центре Москвы", owner1);
        Property property2 = new Property("Морской Бриз", sochi, "Набережная", "25", "Отель у моря с видом на пляж", owner2);
        Property property3 = new Property("Северное Сияние", spb, "Мира", "5", "Уютный отель в историческом центре", owner3);

        property1 = propertyRepository.save(property1);
        property2 = propertyRepository.save(property2);
        property3 = propertyRepository.save(property3);

        Room room1 = new Room(property1, "101", 1, 2500.0);
        Room room2 = new Room(property1, "102", 2, 3500.0);
        Room room3 = new Room(property1, "201", 4, 5500.0);
        
        Room room4 = new Room(property2, "101", 2, 4000.0);
        Room room5 = new Room(property2, "102", 4, 6000.0);
        
        Room room6 = new Room(property3, "101", 1, 3000.0);
        Room room7 = new Room(property3, "201", 2, 5000.0);

        room1 = roomRepository.save(room1);
        room2 = roomRepository.save(room2);
        room3 = roomRepository.save(room3);
        room4 = roomRepository.save(room4);
        room5 = roomRepository.save(room5);
        room6 = roomRepository.save(room6);
        room7 = roomRepository.save(room7);

        LocalDate now = LocalDate.now();
        LocalDate future = now.plusMonths(6);
        
        Availability av1 = new Availability(room1, now, future, true);
        Availability av2 = new Availability(room2, now, future, true);
        Availability av3 = new Availability(room3, now, future, true);
        Availability av4 = new Availability(room4, now, future, true);
        Availability av5 = new Availability(room5, now, future, true);
        Availability av6 = new Availability(room6, now, future, true);
        Availability av7 = new Availability(room7, now, future, true);
        
        availabilityRepository.save(av1);
        availabilityRepository.save(av2);
        availabilityRepository.save(av3);
        availabilityRepository.save(av4);
        availabilityRepository.save(av5);
        availabilityRepository.save(av6);
        availabilityRepository.save(av7);

        System.out.println("Тестовые данные успешно инициализированы!");
    }
}
