
package com.scoopsmart.service;

import com.scoopsmart.model.Flavour;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FlavourServiceTest {

    private FlavourService service;

    @BeforeEach
    void setUp() {
        service = new FlavourService();
    }

    @Test
    void shouldReturnAllMenuFlavours() {
        List<Flavour> flavours = service.findAll();

        assertNotNull(flavours);
        assertEquals(22, flavours.size());
    }

    @Test
    void shouldFindVanillaFlavour() {
        Optional<Flavour> result = service.findByName("Vanilla");

        assertTrue(result.isPresent());
        assertEquals("Vanilla", result.get().name());
        assertEquals(90, result.get().price());
    }

    @Test
    void shouldFindChocolateGelato() {
        Optional<Flavour> result = service.findByName("Chocolate Gelato");

        assertTrue(result.isPresent());
        assertEquals(120, result.get().price());
        assertEquals("classic", result.get().category());
    }

    @Test
    void shouldReturnEmptyForUnknownFlavour() {
        assertTrue(service.findByName("Unknown Flavour").isEmpty());
    }

    @Test
    void shouldReturnEmptyForNullFlavourName() {
        assertTrue(service.findByName(null).isEmpty());
    }

    @Test
    void shouldKeepMenuUnmodifiable() {
        List<Flavour> flavours = service.findAll();

        assertThrows(
                UnsupportedOperationException.class,
                () -> flavours.clear()
        );
    }
}
