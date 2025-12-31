import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ATest {
    
    @Spy
    private A spyA;
    
    @Before
    public void setUp() {
        spyA = spy(new A());
    }
    
    // Invocation des méthodes m1 et m2 et vérification que le comportement du spy est celui de A.
    // Vérification (verify) que les méthodes ont bien été appelées.
    @Test
    public void testSpy_RealBehavior_WorksCorrectly() {
        // Test m1
        int result1 = spyA.m1();
        assertEquals(42, result1);
        verify(spyA).m1();
        
        // Test m2
        int result2 = spyA.m2(5);
        assertEquals(25, result2); // 5 * 5 = 25
        verify(spyA).m2(5);
        
        // Test m2 avec une autre valeur
        int result3 = spyA.m2(10);
        assertEquals(100, result3); // 10 * 10 = 100
        verify(spyA).m2(10);
    }
    
    // Mock de la méthode m2 de manière à ce qu'elle retourne 0 si i=42.
    // Appel de m2 successivement avec plusieurs paramètres (dont 42) et assertions sur le résultat.
    @Test
    public void testSpy_MockM2_ReturnsZeroWhenIEquals42() {
        // Mock m2 pour retourner 0 si i = 42, sinon comportement réel
        when(spyA.m2(42)).thenReturn(0);
        
        // Test avec différentes valeurs
        int result1 = spyA.m2(5);
        assertEquals(25, result1); // Comportement réel: 5 * 5 = 25
        
        int result2 = spyA.m2(10);
        assertEquals(100, result2); // Comportement réel: 10 * 10 = 100
        
        int result3 = spyA.m2(42);
        assertEquals(0, result3); // Comportement mocké: retourne 0
        
        int result4 = spyA.m2(7);
        assertEquals(49, result4); // Comportement réel: 7 * 7 = 49
        
        // Vérifier que m2 a été appelée plusieurs fois
        verify(spyA, atLeast(4)).m2(anyInt());
        verify(spyA).m2(42);
    }
}

