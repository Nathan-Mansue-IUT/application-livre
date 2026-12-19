package fr.but.bibliotheque.domain.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TextsTest {

    @Test
    public void isBlank_detectsMissingText() {
        assertTrue(Texts.isBlank(null));
        assertTrue(Texts.isBlank(" \t"));
        assertFalse(Texts.isBlank("a"));
    }

    @Test
    public void searchKey_removesCaseAccentsAndExtraSpaces() {
        assertEquals("eric et l'ecole", Texts.searchKey("  Éric   et L'École "));
    }

    @Test
    public void caseInsensitiveKey_keepsAccents() {
        assertEquals("école", Texts.caseInsensitiveKey("ÉCOLE"));
    }
}
