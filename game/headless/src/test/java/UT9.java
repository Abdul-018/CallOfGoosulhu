import io.github.goldengoose.goose.Goose;
import io.github.goldengoose.world.PatienceSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UT9 {

    private PatienceSystem patience;
    private Goose stubGoose;

    @BeforeEach
    void setUp() {
        patience = new PatienceSystem();
        stubGoose = mock(Goose.class);
        when(stubGoose.hasLineOfSight()).thenReturn(true);
    }

    @Test
    void patienceFallsWhenGooseIsNear() {
        when(stubGoose.isSwarming()).thenReturn(true);

        patience.update(5f, List.of(stubGoose), false, 1f);

        assertEquals(0.735f, patience.getPatience(), 0.001f);
    }

    @Test
    void patienceRefillsWhenGooseIsFar() {
        when(stubGoose.isSwarming()).thenReturn(true);
        patience.update(5f, List.of(stubGoose), false, 1f);

        when(stubGoose.isSwarming()).thenReturn(false);
        patience.update(1f, List.of(stubGoose), false, 1f);

        assertEquals(0.835f, patience.getPatience(), 0.001f);
    }
}
