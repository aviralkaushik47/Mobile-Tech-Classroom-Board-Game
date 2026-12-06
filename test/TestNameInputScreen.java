import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TestNameInputScreen {

    @Test
    public void validName(){
        String name = "Jason";
        assertNull(NameInputScreen.validateName(name, null));
    }

    @Test
    public void invalidShortName(){
        String name = "a";
        assertEquals(NameInputScreen.validateName(name, null), "Name is too short");
    }

    @Test
    public void invalidLongName(){
        String name = "JasonMatthewAndrewElenaJessEwan";
        assertEquals(NameInputScreen.validateName(name, null), "Name is too long");
    }

    @Test
    public void nullName(){
        assertEquals(NameInputScreen.validateName(null, null), "Name is too short");
    }

    @Test
    public void invalidNameWithNonLetters(){
        String name = "C&lum1";
        assertEquals(NameInputScreen.validateName(name, null), "Name must only contain letters");
    }

    @Test
    public void duplicateName(){
        String name = "Jason";
        List<String> names = new ArrayList<>();
        names.add("Jason");
        assertEquals(NameInputScreen.validateName(name, names), "Name is already taken");
    }

}
