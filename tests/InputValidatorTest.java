import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import console.InputValidator;
import java.util.*;

public class InputValidatorTest {

    @Test
    void positiveNumber() {
        InputValidator validator = new InputValidator(new Scanner("abc\n0\n-2\n1\n"));
        assertEquals(1, validator.readPositiveInt("Count:"));
    }

    @Test
    void contactNumber() {
        InputValidator validator = new InputValidator(new Scanner("123\n0770000000\n"));
        assertEquals("0770000000", validator.readContactNumber());
    }

    @Test
    void requiredText() {
        InputValidator validator = new InputValidator(new Scanner("   \nColombo\n"));
        assertEquals("Colombo", validator.readRequiredText("Location:"));
    }

}
