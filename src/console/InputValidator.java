
package console;

import enums.AnimalType;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InputValidator {
    private final Scanner scanner;
    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readPositiveInt(String message) {
        while (true) {
            System.out.println(message);
            try {
                int number = Integer.parseInt(scanner.nextLine().trim());
                if (number > 0) {
                    return number;
                }
                System.out.println("Please enter a number greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }
    public <T extends Enum<T>> T readEnum(String message, Class<T> type) {
        while (true) {
            System.out.print(message);

            try {
                return Enum.valueOf(type, scanner.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid option. Please try again.");
            }
        }
    }

    public boolean readBoolean(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("true")) {
                return true;
            }

            if (input.equalsIgnoreCase("false")) {
                return false;
            }

            System.out.println("Invalid input. Please enter true or false.");
        }
    }
    public String readRequiredText(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    public String readContactNumber() {
        while (true) {
            System.out.print("Reporter Contact: ");
            String contact = scanner.nextLine().trim();

            if (contact.matches("07[0-9]{8}")) {
                return contact;
            }

            System.out.println("Invalid contact number. Enter a 10-digit mobile number starting with 07.");
        }
    }

    public List<String> readRequirements(String message) {
        List<String> validRequirements = List.of(
                "Animal Carrier",
                "Climbing Equipment",
                "Water Rescue Equipment",
                "Protective Gloves",
                "Rescue Net",
                "First Aid Kit"
        );

        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();

            List<String> requirements = new ArrayList<>();
            boolean valid = true;

            if (input.isEmpty() || input.equalsIgnoreCase("NONE")) {
                return requirements;
            }
            for (String item : input.split(",")) {
                String requirement = item.trim();
                boolean found = false;
                for (String allowed : validRequirements) {
                    if (allowed.equalsIgnoreCase(requirement)) {
                        requirements.add(allowed);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    valid = false;
                    break;
                }
            }
            if (valid) {
                return requirements;
            }
            System.out.println("Invalid requirement. Choose from: " + validRequirements);
        }
    }

    public List<String> readSkills() {
        List<String> validSkills = List.of(
                "Animal First Aid",
                "Animal Extraction",
                "Animal Handling",
                "Animal Care",
                "Climbing",
                "Swimming"
        );

        while (true) {
            System.out.print("Rescue Skills (comma-separated): ");
            String input = scanner.nextLine();

            List<String> skills = new ArrayList<>();
            boolean valid = true;

            for (String item : input.split(",")) {
                boolean found = false;

                for (String allowed : validSkills) {
                    if (allowed.equalsIgnoreCase(item.trim())) {
                        if (!skills.contains(allowed)) {
                            skills.add(allowed);
                        }
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    valid = false;
                    break;
                }
            }

            if (valid && !skills.isEmpty()) {
                return skills;
            }

            System.out.println("Invalid skills. Choose from: " + validSkills);
        }
    }

    public List<AnimalType> readAnimalCategories() {
        while (true) {
            System.out.print("Animal Categories (BIRD/MAMMAL/REPTILE, comma-separated): ");
            String input = scanner.nextLine();
            List<AnimalType> categories = new ArrayList<>();
            try {
                for (String item : input.split(",")) {
                    AnimalType animal = AnimalType.valueOf(
                            item.trim().toUpperCase());
                    if (!categories.contains(animal)) {
                        categories.add(animal);
                    }
                }
                if (!categories.isEmpty()) {
                    return categories;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid category. Use BIRD, MAMMAL or REPTILE.");
                continue;
            }
            System.out.println("Enter at least one animal category.");
        }
    }
    public List<String> readTeamMembers() {
        while (true) {
            String input = readRequiredText("Team Members (comma-separated): ");
            List<String> members = new ArrayList<>();

            for (String name : input.split(",")) {
                if (!name.isBlank()) {
                    members.add(name.trim());
                }
            }

            if (!members.isEmpty()) {
                return members;
            }

            System.out.println("Enter at least one team member.");
        }
    }





}
