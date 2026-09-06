package pl.inz.zamowieniabackend.entities;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ClientEntityTests {

    private Client buildClientSample() {
        Client c = new Client();
        c.setId(1L);
        c.setCompanyName("Acme");
        c.setEmail("acme@example.com");
        c.setPhone("123");
        c.setStreet("Main");
        c.setBuildingNumber("1A");
        c.setCity("City");
        c.setZipCode("00-000");
        c.setNip("1234567890");
        c.setOrderRecordList(new ArrayList<>());
        c.setActive(true);
        return c;
    }

    @Test
    void equalsAndHashCode_shouldBeConsistentForEqualObjects() {
        Client a = buildClientSample();
        Client b = buildClientSample();

        assertEquals(a, b, "Clients with the same field values should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal clients must have equal hashCode");
        assertEquals(a, a, "equals should be reflexive");
    }

    @Test
    void equals_shouldBeSymmetricAndHandleInequality() {
        Client a = buildClientSample();
        Client b = buildClientSample();
        Client c = buildClientSample();

        // change one field
        c.setEmail("other@example.com");

        assertTrue(a.equals(b) && b.equals(a), "equals should be symmetric for equal objects");
        assertNotEquals(a, c, "Different field values should break equality");
        assertNotEquals(a, null, "Client should not be equal to null");
        assertNotEquals(a, "string", "Client should not be equal to different type");
    }

    @Test
    void toString_shouldNotContainOrderRecordList() {
        Client a = buildClientSample();
        String s = a.toString();
        assertFalse(s.contains("orderRecordList"), "toString should exclude orderRecordList to avoid recursion");
        assertTrue(s.contains("companyName") || s.contains("Acme"), "toString should contain basic fields");
    }
}
