package com.cameronesposito.attentify.models;

import java.util.ArrayList;
import java.util.List;

public class Preset {
    public String name;
    public List<String> packages = new ArrayList<>();

    public int durationMinutes;


    public Preset() { }

    public Preset(String name, List<String> pkgs) {
        this.name = name;
        this.packages = pkgs;
        this.durationMinutes = 15;
    }
    public Preset(String name, List<String> pkgs, int durationMinutes) {
        this.name = name;
        this.packages = pkgs;
        this.durationMinutes = durationMinutes;
    }
}