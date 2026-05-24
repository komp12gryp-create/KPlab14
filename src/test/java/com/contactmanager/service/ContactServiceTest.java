package com.contactmanager.service;

import com.contactmanager.dao.DBUtil;
import com.contactmanager.dao.JdbcContactDao;
import com.contactmanager.model.Contact;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ContactServiceTest {

    private ContactService service;

    @BeforeEach
    void setUp() {
        service = new ContactService(new JdbcContactDao());
    }

    @AfterEach
    void tearDown() {
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM contacts")) {
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Test
    void testAddContact() {
        // Arrange & Act
        service.addContact("Service Test", "7777777777", "service@test.com");

        // Assert
        List<Contact> contacts = service.getAllContacts();
        boolean found = contacts.stream().anyMatch(c -> c.getName().equals("Service Test"));
        assertTrue(found);
    }

    @Test
    void testGetAllContacts() {
        // Arrange & Act
        List<Contact> contacts = service.getAllContacts();

        // Assert
        assertNotNull(contacts);
    }

    @Test
    void testUpdateContact() {
        // Arrange
        service.addContact("Initial", "5555555555", "initial@test.com");
        List<Contact> contacts = service.getAllContacts();
        Contact last = contacts.get(contacts.size() - 1);

        // Act
        service.updateContact(last.getId(), "Updated via Service", "5555555555", "updated@test.com");

        // Assert
        List<Contact> updated = service.getAllContacts();
        boolean found = updated.stream().anyMatch(c -> c.getName().equals("Updated via Service"));
        assertTrue(found);
    }

    @Test
    void testDeleteContact() {
        // Arrange
        service.addContact("Delete Service", "6666666666", "delete@test.com");
        List<Contact> contacts = service.getAllContacts();
        Contact last = contacts.get(contacts.size() - 1);

        // Act
        service.deleteContact(last.getId());

        // Assert
        List<Contact> afterDelete = service.getAllContacts();
        boolean exists = afterDelete.stream().anyMatch(c -> c.getId() == last.getId());
        assertFalse(exists);
    }

    @Test
    void testFilterExactService() {
        // Arrange
        service.addContact("ExactService", "8888888888", "exactsvc@test.com");

        // Act
        List<Contact> result = service.filterExact("name", "ExactService");

        // Assert
        assertFalse(result.isEmpty());
    }

    @Test
    void testFilterLikeService() {
        // Arrange
        service.addContact("LikeService123", "9999999999", "likesvc@test.com");

        // Act
        List<Contact> result = service.filterLike("name", "LikeService");

        // Assert
        assertFalse(result.isEmpty());
    }

    @Test
    void testAddContactWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.addContact(null, "1234567890", "test@test.com");
        });
    }

    @Test
    void testAddContactWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.addContact("", "1234567890", "test@test.com");
        });
    }

    @Test
    void testAddContactWithInvalidPhone() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.addContact("Test", "abc", "test@test.com");
        });
    }

    @Test
    void testAddContactWithInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.addContact("Test", "1234567890", "invalid-email");
        });
    }
}
