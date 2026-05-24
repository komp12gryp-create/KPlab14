package com.contactmanager.dao;

import com.contactmanager.model.Contact;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JdbcContactDaoTest {

    private JdbcContactDao dao;

    @BeforeEach
    void setUp() {
        dao = new JdbcContactDao();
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
        // Arrange
        Contact contact = new Contact(0, "JUnit Test", "1234567890", "junit@test.com");

        // Act
        dao.add(contact);

        // Assert
        List<Contact> contacts = dao.getAll();
        boolean found = contacts.stream().anyMatch(c -> c.getName().equals("JUnit Test"));
        assertTrue(found);
    }

    @Test
    void testGetAll() {
        // Arrange & Act
        List<Contact> contacts = dao.getAll();

        // Assert
        assertNotNull(contacts);
    }

    @Test
    void testUpdateContact() {
        // Arrange
        Contact contact = new Contact(0, "Old Name", "1111111111", "old@test.com");
        dao.add(contact);
        List<Contact> contacts = dao.getAll();
        Contact last = contacts.get(contacts.size() - 1);

        // Act
        last.setName("Updated Name");
        dao.update(last);

        // Assert
        List<Contact> updatedContacts = dao.getAll();
        boolean updated = updatedContacts.stream().anyMatch(c -> c.getName().equals("Updated Name"));
        assertTrue(updated);
    }

    @Test
    void testDeleteContact() {
        // Arrange
        Contact contact = new Contact(0, "To Delete", "2222222222", "delete@test.com");
        dao.add(contact);
        List<Contact> contacts = dao.getAll();
        Contact last = contacts.get(contacts.size() - 1);

        // Act
        dao.delete(last.getId());

        // Assert
        List<Contact> afterDelete = dao.getAll();
        boolean exists = afterDelete.stream().anyMatch(c -> c.getId() == last.getId());
        assertFalse(exists);
    }

    @Test
    void testFilterExact() {
        // Arrange
        Contact contact = new Contact(0, "ExactTest", "3333333333", "exact@test.com");
        dao.add(contact);

        // Act
        List<Contact> result = dao.filterExact("name", "ExactTest");

        // Assert
        assertFalse(result.isEmpty());
    }

    @Test
    void testFilterLike() {
        // Arrange
        Contact contact = new Contact(0, "LikeTest123", "4444444444", "like@test.com");
        dao.add(contact);

        // Act
        List<Contact> result = dao.filterLike("name", "LikeTest");

        // Assert
        assertFalse(result.isEmpty());
    }
}
