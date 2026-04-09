package com.dleschev.repository.entity;

public abstract class Entity<T> {

    private T id;

    protected Entity() {}

    public T getId() {
        return id;
    }

    public void setId(T id) {
        this.id = id;
    }

}
