package console;

import enums.AnimalType;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InputValidator {

    private final Scanner scanner;

    // Allowed values
    private static final List<String> DISTRICTS = List.of(
            "Ampara", "Anuradhapura", "Badulla",
            "Batticaloa", "Colombo", "Galle",
            "Gampaha", "Hambantota", "Jaffna",
            "Kalutara", "Kandy", "Kegalle",
            "Kilinochchi", "Kurunegala", "Mannar",
            "Matale", "Matara", "Monaragala",
            "Mullaitivu", "Nuwara Eliya", "Polonnaruwa",
            "Puttalam", "Ratnapura", "Trincomalee",
            "Vavuniya"
    );

    private static final List<String> REQUIREMENTS = List.of(
            "Animal Carrier",
            "Climbing Equipment",
            "Water Rescue Equipment",
            "Protective Gloves",
            "Rescue Net",
            "First Aid Kit"
    );

    private static final List<String> SKILLS = List.of(
            "Animal First Aid",
            "Animal Extraction",
            "Animal Handling",
            "Animal Care",
            "Climbing",
            "Swimming"
    );

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    // validation methods

    public static int validatePositiveInt(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException(
                    "Please enter a number greater than zero."
            );
        }

        return number;
    }

    public static String validateRequiredText(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException(
                    "This field cannot be empty."
            );
        }

        return input.trim();
    }

    public static <T extends Enum<T>> T validateEnum(
            String input, Class<T> type) {

        try {
            return Enum.valueOf(
                    type, validateRequiredText(input).toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid option.");
        }
    }

    public static boolean validateBoolean(String input) {
        input = validateRequiredText(input);

        if (input.equalsIgnoreCase("true")) {
            return true;
        }

        if (input.equalsIgnoreCase("false")) {
            return false;
        }

        throw new IllegalArgumentException(
                "Please enter true or false."
        );
    }

    public static String validateContactNumber(String contact) {
        contact = validateRequiredText(contact);

        if (!contact.matches("07[0-9]{8}")) {
            throw new IllegalArgumentException(
                    "Enter a 10-digit mobile number starting with 07."
            );
        }

        return contact;
    }

    public static String validateTeamId(String teamId) {
        teamId = validateRequiredText(teamId).toUpperCase();

        if (!teamId.matches("TEAM[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid team ID. Use the format TEAM001."
            );
        }

        return teamId;
    }

    public static String validateDistrict(String location) {
        try {
            return validateOption(location, DISTRICTS);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid district: '" + location + "'."
            );
        }
    }

    // Validate and return the standard spelling of an allowed value.
    private static String validateOption(
            String input, List<String> allowedValues) {

        input = validateRequiredText(input);

        for (String allowed : allowedValues) {
            if (allowed.equalsIgnoreCase(input)) {
                return allowed;
            }
        }

        throw new IllegalArgumentException(
                "Invalid value. Choose from: " + allowedValues
        );
    }

    // Shared validation for lists of skills and equipment.
    private static List<String> validateOptions(
            List<String> values,
            List<String> allowedValues,
            boolean allowEmpty) {

        if (values == null || (!allowEmpty && values.isEmpty())) {
            throw new IllegalArgumentException(
                    "Enter at least one value."
            );
        }

        List<String> result = new ArrayList<>();

        for (String value : values) {
            String validated = validateOption(value, allowedValues);

            if (!result.contains(validated)) {
                result.add(validated);
            }
        }

        return result;
    }

    public static List<String> validateRequirements(
            List<String> requirements) {

        return validateOptions(requirements, REQUIREMENTS, true);
    }

    public static List<String> validateSkills(List<String> skills) {
        return validateOptions(skills, SKILLS, false);
    }

    public static List<AnimalType> validateAnimalCategories(
            List<AnimalType> categories) {

        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException(
                    "Enter at least one animal category."
            );
        }

        List<AnimalType> result = new ArrayList<>();

        for (AnimalType category : categories) {
            if (category == null) {
                throw new IllegalArgumentException(
                        "Invalid animal category."
                );
            }

            if (!result.contains(category)) {
                result.add(category);
            }
        }

        return result;
    }

    public static List<String> validateTeamMembers( List<String> members) {

        if (members == null || members.isEmpty()) {
            throw new IllegalArgumentException(
                    "Enter at least one team member."
            );
        }

        List<String> result = new ArrayList<>();

        for (String member : members) {
            result.add(validateRequiredText(member));
        }

        return result;
    }

    // Console Input Methods

    public int readPositiveInt(String message) {
        while (true) {
            System.out.print(message);

            try {
                int number = Integer.parseInt(
                        scanner.nextLine().trim()
                );

                return validatePositiveInt(number);

            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public <T extends Enum<T>> T readEnum(String message, Class<T> type) {

        while (true) {
            System.out.print(message);

            try {
                return validateEnum(scanner.nextLine(), type);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public boolean readBoolean(String message) {
        while (true) {
            System.out.print(message);

            try {
                return validateBoolean(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public String readRequiredText(String message) {
        while (true) {
            System.out.print(message);

            try {
                return validateRequiredText(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public String readContactNumber() {
        while (true) {
            System.out.print("Reporter Contact: ");

            try {
                return validateContactNumber(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public String readDistrict(String message) {
        while (true) {
            System.out.print(message);

            try {
                return validateDistrict(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public String readTeamId(String message) {
        while (true) {
            System.out.print(message);

            try {
                return validateTeamId(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public List<String> readRequirements(String message) {

        System.out.println("Available Rescue Equipment:");

        for (String requirement : REQUIREMENTS) {
            System.out.println("- " + requirement);
        }

        while (true) {
            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {
                if (input.isEmpty() || input.equalsIgnoreCase("NONE")) {
                    return validateRequirements(new ArrayList<>());
                }

                return validateRequirements(
                        List.of(input.split(",", -1))
                );

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public List<String> readSkills() {

        System.out.println("Available Rescue Skills:");

        for (String skill : SKILLS) {
            System.out.println("- " + skill);
        }

        while (true) {
            System.out.print("Rescue Skills (comma-separated): ");

            try {
                return validateSkills(
                        List.of(scanner.nextLine().split(",", -1))
                );
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public List<AnimalType> readAnimalCategories() {
        while (true) {
            System.out.print(
                    "Animal Categories (BIRD/MAMMAL/REPTILE, comma-separated): "
            );

            try {
                List<AnimalType> categories = new ArrayList<>();

                for (String item : scanner.nextLine().split(",", -1)) {
                    categories.add(validateEnum(item, AnimalType.class));
                }

                return validateAnimalCategories(categories);

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public List<String> readTeamMembers() {
        while (true) {
            System.out.print("Team Members (comma-separated): ");

            try {
                return validateTeamMembers(
                        List.of(scanner.nextLine().split(",", -1))
                );
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
    public static <T> T validateNotNull(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }

        return value;
    }
}