package com.biegi.dao;

import java.util.ArrayList;
import java.util.List;

import com.biegi.model.Zawodnik;

public class Dao {

    private static final List<Zawodnik> bazaDanych = new ArrayList<>();

    public void zapiszZgloszenie(int idWydarzenia, Zawodnik z) {
        System.out.println("DAO: Zapisuje " + z.getImie());
        bazaDanych.add(z);
    }

    public void wyczyscBaze() {
        bazaDanych.clear();
    }
}