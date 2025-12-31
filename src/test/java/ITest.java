import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@RunWith(MockitoJUnitRunner.class)
public class ITest {
    
    @Mock
    private I mockI;
    
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    
    // 1. Vérification de la valeur par défaut pour une méthode mockée retournant un int
    // Vérifiez (par une assertion) que l'appel de methodeInt retourne 0.
    @Test
    public void testMethodeInt_DefaultValue_ReturnsZero() throws Exception {
        int result = mockI.methodeInt();
        assertEquals("La valeur par défaut d'une méthode mockée retournant int doit être 0", 0, result);
    }
    
    // 2. Mocker une méthode retournant un résultat, utilisation de verify
    // Faites retourner au mock successivement les valeurs 1, 2, 3 et 4 lors de l'appel à la méthode methodeInt.
    // Puis appelez 4 fois methodeInt. Vérifiez (verify) que la méthode methodeInt a bien été appelée 4 fois.
    // Vérifier ensuite la valeur retournée par le mock lors des appels suivants à methodeInt.
    @Test
    public void testMethodeInt_StubbingWithMultipleReturns_ReturnsCorrectValues() throws Exception {
        when(mockI.methodeInt())
            .thenReturn(1)
            .thenReturn(2)
            .thenReturn(3)
            .thenReturn(4);
        
        // Appeler 4 fois methodeInt
        int result1 = mockI.methodeInt();
        int result2 = mockI.methodeInt();
        int result3 = mockI.methodeInt();
        int result4 = mockI.methodeInt();
        
        // Vérifier que la méthode a été appelée 4 fois
        verify(mockI, times(4)).methodeInt();
        
        // Vérifier les valeurs retournées
        assertEquals(1, result1);
        assertEquals(2, result2);
        assertEquals(3, result3);
        assertEquals(4, result4);
        
        // Vérifier la valeur retournée lors des appels suivants (doit retourner 4)
        int result5 = mockI.methodeInt();
        assertEquals(4, result5);
    }
    
    // 3. Mocker une méthode avec type de retour qui retourne une exception
    // Mockez MethodeInt de manière à ce qu'elle jette systématiquement une exception.
    // Appelez la méthode methodInt et assurez-vous que l'exception est lancée
    // (utilisez le expected=Exception.class de l'annotation Test de Junit).
    @Test(expected = Exception.class)
    public void testMethodeInt_ThrowsException_ExceptionIsThrown() throws Exception {
        when(mockI.methodeInt()).thenThrow(new Exception("Exception testée"));
        mockI.methodeInt();
    }
    
    // 4. Mocker une méthode void qui retourne une exception
    // Mockez methodeVoid de manière à ce qu'elle jette une exception.
    // Appelez la méthode methodVoid et assurez-vous que l'exception est lancée.
    @Test(expected = Exception.class)
    public void testMethodeVoid_ThrowsException_ExceptionIsThrown() throws Exception {
        doThrow(new Exception("Exception void testée")).when(mockI).methodeVoid();
        mockI.methodeVoid();
    }
    
    // 5. Utilisation de paramètres dans les mocks
    // Mockez la méthode methodeParam de manière à ce que si on l'appelle avec 3, elle retourne 3
    // et que si on l'appelle avec 5 elle retourne 10.
    // Appelez methodeParam successivement avec pour paramètres 1, 3 et 5
    // et assurez-vous que vous obtenez bien 0, 3 puis 10.
    @Test
    public void testMethodeParam_WithSpecificParameters_ReturnsCorrectValues() {
        when(mockI.methodeParam(3)).thenReturn(3);
        when(mockI.methodeParam(5)).thenReturn(10);
        // Par défaut, si on appelle avec d'autres valeurs, ça retourne 0
        
        int result1 = mockI.methodeParam(1);
        int result3 = mockI.methodeParam(3);
        int result5 = mockI.methodeParam(5);
        
        assertEquals(0, result1);
        assertEquals(3, result3);
        assertEquals(10, result5);
    }
    
    // 6. Utilisation de matchers sur les entiers
    // Mockez la méthode methodeParam de manière à ce que si on l'appelle avec
    // n'importe quel entier strictement plus grand que 10, elle retourne 42, sinon elle retourne 0.
    // On utilisera pour cela les additional matchers gt et leq (greater than et lower or equal to).
    @Test
    public void testMethodeParam_WithMatchers_ReturnsCorrectValues() {
        // Utilisation de doAnswer avec argThat pour gérer la logique conditionnelle
        doAnswer(invocation -> {
            Integer arg = invocation.getArgument(0);
            return arg > 10 ? 42 : 0;
        }).when(mockI).methodeParam(anyInt());
        
        assertEquals(0, mockI.methodeParam(5));
        assertEquals(0, mockI.methodeParam(10));
        assertEquals(42, mockI.methodeParam(11));
        assertEquals(42, mockI.methodeParam(100));
    }
    
    // 7. Utilisation de matchers sur les listes
    // Mockez la méthode methodeParamArrayList de manière à ce qu'elle retourne 42
    // si sa liste en paramètre contient la chaîne "42" ou est de taille 1 (et 0 sinon).
    // On utilisera un argument That et un ArgumentMatcher personnalisé, avec une lambda
    @Test
    public void testMethodeParamArrayList_WithCustomMatcher_ReturnsCorrectValues() {
        // Mock avec ArgumentMatcher personnalisé
        when(mockI.methodeParamArrayList(argThat(list -> {
            if (list == null) return false;
            return list.contains("42") || list.size() == 1;
        }))).thenReturn(42);
        
        when(mockI.methodeParamArrayList(argThat(list -> {
            if (list == null) return true;
            return !list.contains("42") && list.size() != 1;
        }))).thenReturn(0);
        
        // Test avec liste contenant "42"
        ArrayList<String> listWith42 = new ArrayList<>();
        listWith42.add("42");
        listWith42.add("other");
        assertEquals(42, mockI.methodeParamArrayList(listWith42));
        
        // Test avec liste de taille 1
        ArrayList<String> listSize1 = new ArrayList<>();
        listSize1.add("test");
        assertEquals(42, mockI.methodeParamArrayList(listSize1));
        
        // Test avec liste ne contenant pas "42" et taille != 1
        ArrayList<String> listOther = new ArrayList<>();
        listOther.add("a");
        listOther.add("b");
        assertEquals(0, mockI.methodeParamArrayList(listOther));
    }
}

