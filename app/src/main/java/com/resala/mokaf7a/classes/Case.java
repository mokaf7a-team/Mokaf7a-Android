package com.resala.mokaf7a.classes;

import androidx.annotation.Nullable;

import com.google.firebase.database.Exclude;
import com.resala.mokaf7a.utils.Trail;

public class Case {
    public String location;
    public String name;
    public int meals;
    public int blankets;
    public int clothes;
    public String key;

    // who added it and when (2.1), see utils/Trail; read through created()
    public Object trail_created_by;
    public Object trail_created_at;

    public Case(String location, String name, int meals, int blankets, int clothes) {
        this.name = name;
        this.location = location;
        this.meals = meals;
        this.blankets = blankets;
        this.clothes = clothes;
    }

    public Case() {
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }


    /** "name · email · time" of who added the case, or null (cases before 2.1). */
    @Exclude
    @Nullable
    public String created() {
        return Trail.line(trail_created_by, trail_created_at);
    }
}
