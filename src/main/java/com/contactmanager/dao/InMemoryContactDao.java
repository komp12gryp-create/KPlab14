package com.contactmanager.dao;

import com.contactmanager.model.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryContactDao implements ContactDao {

    private final List<Contact> contacts = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    @Override
    public void add(Contact contact) {
        contacts.add(contact);
    }

    @Override
    public List<Contact> getAll() {
        return new ArrayList<>(contacts);
    }

    @Override
    public void update(Contact contact) {
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getId() == contact.getId()) {
                contacts.set(i, contact);
                return;
            }
        }
    }

    @Override
    public void delete(int id) {
        contacts.removeIf(c -> c.getId() == id);
    }

    @Override
    public int getNextId() {
        return idCounter.getAndIncrement();
    }

    @Override
    public List<Contact> filterExact(String field, String value) {
        return new ArrayList<>();
    }

    @Override
    public List<Contact> filterLike(String field, String value) {
        return new ArrayList<>();
    }
}
