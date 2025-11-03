package com.example.tp_m2_web.domain;

public class Object {
    public final String name;
    
    public Object(String name){
        if ( name == null || name.isBlank() ) throw new IllegalArgumentException();
        this.name = name;
    }
}
