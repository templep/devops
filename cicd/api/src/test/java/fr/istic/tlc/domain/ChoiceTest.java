package fr.istic.tlc.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChoiceTest {

    @Test
    void defaultConstructor_shouldCreateChoice() {
        Choice c = new Choice();
        assertNotNull(c);
    }

    @Test
    void parameteredConstructor_shouldSetFields() {
        Date start = new Date(1000L);
        Date end = new Date(5000L);
        List<User> users = new ArrayList<>();
        Choice c = new Choice(start, end, users);

        assertEquals(start, c.getstartDate());
        assertEquals(end, c.getendDate());
        assertSame(users, c.getUsers());
    }

    @Test
    void setstartDate_shouldUpdate() {
        Choice c = new Choice();
        Date d = new Date();
        c.setstartDate(d);
        assertEquals(d, c.getstartDate());
    }

    @Test
    void setendDate_shouldUpdate() {
        Choice c = new Choice();
        Date d = new Date();
        c.setendDate(d);
        assertEquals(d, c.getendDate());
    }

    @Test
    void setUsers_shouldUpdateList() {
        Choice c = new Choice();
        List<User> users = new ArrayList<>();
        users.add(new User());
        c.setUsers(users);
        assertEquals(1, c.getUsers().size());
    }

    @Test
    void addUser_shouldAddToList() {
        List<User> users = new ArrayList<>();
        Choice c = new Choice(new Date(), new Date(), users);
        User u = new User();
        c.addUser(u);
        assertEquals(1, c.getUsers().size());
        assertTrue(c.getUsers().contains(u));
    }

    @Test
    void removeUser_shouldRemoveFromList() {
        User u = new User();
        List<User> users = new ArrayList<>();
        users.add(u);
        Choice c = new Choice(new Date(), new Date(), users);
        c.removeUser(u);
        assertTrue(c.getUsers().isEmpty());
    }

    @Test
    void setId_shouldUpdateId() {
        Choice c = new Choice();
        c.setId(42L);
        assertEquals(42L, c.getId());
    }

    @Test
    void toString_shouldContainStartDate() {
        Date start = new Date(0L);
        Choice c = new Choice(start, new Date(), new ArrayList<>());
        assertTrue(c.toString().contains("startDate"));
    }

    @Test
    void equals_sameId_shouldBeEqual() {
        Choice c1 = new Choice();
        c1.setId(1L);
        Choice c2 = new Choice();
        c2.setId(1L);
        assertEquals(c1, c2);
    }

    @Test
    void equals_differentId_shouldNotBeEqual() {
        Choice c1 = new Choice();
        c1.setId(1L);
        Choice c2 = new Choice();
        c2.setId(2L);
        assertNotEquals(c1, c2);
    }
}
