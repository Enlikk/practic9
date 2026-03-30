public class Main {

    // FACADE (ГОСТИНИЦА)


    static class RoomBookingSystem {
        void bookRoom(String name) { System.out.println("Номер забронирован для " + name); }
        void cancelRoom(String name) { System.out.println("Бронь номера отменена для " + name); }
    }

    static class RestaurantSystem {
        void bookTable(String name) { System.out.println("Стол забронирован для " + name); }
        void orderFood(String food) { System.out.println("Заказано: " + food); }
    }

    static class EventSystem {
        void bookHall(String event) { System.out.println("Зал забронирован для " + event); }
        void orderEquipment() { System.out.println("Оборудование заказано"); }
    }

    static class CleaningService {
        void scheduleCleaning(String room) { System.out.println("Уборка запланирована для " + room); }
    }

    static class TaxiService {
        void callTaxi(String name) { System.out.println("Такси вызвано для " + name); }
    }

    //  ФАСАД
    static class HotelFacade {
        RoomBookingSystem room = new RoomBookingSystem();
        RestaurantSystem restaurant = new RestaurantSystem();
        EventSystem event = new EventSystem();
        CleaningService cleaning = new CleaningService();
        TaxiService taxi = new TaxiService();

        //  Бронирование номера + еда + уборка
        void fullBooking(String name) {
            System.out.println("\n=== Полное бронирование ===");
            room.bookRoom(name);
            restaurant.orderFood("Ужин");
            cleaning.scheduleCleaning("номер " + name);
        }

        // Организация мероприятия
        void organizeEvent(String eventName, String guest) {
            System.out.println("\n=== Мероприятие ===");
            event.bookHall(eventName);
            event.orderEquipment();
            room.bookRoom(guest);
        }

        // Ресторан + такси
        void restaurantWithTaxi(String name) {
            System.out.println("\n=== Ресторан + Такси ===");
            restaurant.bookTable(name);
            taxi.callTaxi(name);
        }

        //  Отмена
        void cancelBooking(String name) {
            room.cancelRoom(name);
        }

        //  Уборка по запросу
        void requestCleaning(String roomName) {
            cleaning.scheduleCleaning(roomName);
        }
    }


    //  COMPOSITE (ОРГАНИЗАЦИЯ)


    static abstract class OrganizationComponent {
        String name;

        OrganizationComponent(String name) { this.name = name; }

        void add(OrganizationComponent c) {}
        void display(String indent) {}
        double getBudget() { return 0; }
        int getEmployeeCount() { return 0; }
    }

    // Сотрудник
    static class Employee extends OrganizationComponent {
        String position;
        double salary;

        Employee(String name, String position, double salary) {
            super(name);
            this.position = position;
            this.salary = salary;
        }

        void setSalary(double salary) { this.salary = salary; }

        @Override
        void display(String indent) {
            System.out.println(indent + name + " (" + position + ") $" + salary);
        }

        @Override
        double getBudget() { return salary; }

        @Override
        int getEmployeeCount() { return 1; }
    }

    // Контрактор (не входит в бюджет)
    static class Contractor extends Employee {
        Contractor(String name, String position, double salary) {
            super(name, position, salary);
        }

        @Override
        double getBudget() { return 0; } // не считаем
    }

    // Отдел
    static class Department extends OrganizationComponent {
        java.util.List<OrganizationComponent> list = new java.util.ArrayList<>();

        Department(String name) { super(name); }

        @Override
        void add(OrganizationComponent c) {
            if (!list.contains(c)) list.add(c);
        }

        @Override
        void display(String indent) {
            System.out.println(indent + "Department: " + name);
            for (OrganizationComponent c : list) {
                c.display(indent + "  ");
            }
        }

        @Override
        double getBudget() {
            double sum = 0;
            for (OrganizationComponent c : list) {
                sum += c.getBudget();
            }
            return sum;
        }

        @Override
        int getEmployeeCount() {
            int count = 0;
            for (OrganizationComponent c : list) {
                count += c.getEmployeeCount();
            }
            return count;
        }

        // Поиск сотрудника
        OrganizationComponent find(String name) {
            for (OrganizationComponent c : list) {
                if (c.name.equals(name)) return c;
                if (c instanceof Department) {
                    OrganizationComponent found = ((Department) c).find(name);
                    if (found != null) return found;
                }
            }
            return null;
        }
    }


    //  MAIN (КЛИЕНТ)


    public static void main(String[] args) {

        // ===== FACADE =====
        HotelFacade hotel = new HotelFacade();

        hotel.fullBooking("Aruzhan");
        hotel.organizeEvent("Конференция", "Ali");
        hotel.restaurantWithTaxi("Dana");
        hotel.requestCleaning("101");
        hotel.cancelBooking("Aruzhan");


        //  COMPOSITE
        System.out.println("\n=== ОРГАНИЗАЦИЯ ===");

        Department company = new Department("Компания");

        Department it = new Department("IT");
        Department hr = new Department("HR");

        Employee e1 = new Employee("Aruzhan", "Developer", 1000);
        Employee e2 = new Employee("Ali", "Manager", 1500);
        Contractor c1 = new Contractor("Temp", "Designer", 500);

        it.add(e1);
        it.add(c1);
        hr.add(e2);

        company.add(it);
        company.add(hr);

        company.display("");

        System.out.println("Бюджет: " + company.getBudget());
        System.out.println("Сотрудники: " + company.getEmployeeCount());

        //  поиск
        OrganizationComponent found = company.find("Ali");
        if (found != null) {
            System.out.println("Найден: " + found.name);
        }
    }
}