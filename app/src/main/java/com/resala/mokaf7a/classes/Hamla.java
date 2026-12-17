package com.resala.mokaf7a.classes;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.database.Exclude;

import com.resala.mokaf7a.utils.Dates;
import com.resala.mokaf7a.utils.Trail;

public class Hamla implements Comparable {
    public String branch;
    public int boys_count;
    public int girls_count;
    public String road;
    public String date;
    public String key;

    public int allMeals = 0;
    public int allClothes = 0;
    public int allBlankets = 0;
    public int allCases = 0;

    // bus times in ms (2.1), entered from the edit screen, possibly by different people
    public Object bus_arrived_at;
    public Object started_at;   // when the bus actually moved
    public Object finished_at;

    // who/when (2.1), see utils/Trail. Object: missing or unexpected values must never break
    // loading; read them through the methods below.
    public Object trail_created_by;
    public Object trail_created_at;
    public Object trail_updated_by;
    public Object trail_updated_at;
    public Object trail_bus_arrived_by;
    public Object trail_bus_arrived_at;
    public Object trail_started_by;
    public Object trail_started_at;
    public Object trail_finished_by;
    public Object trail_finished_at;

    public Hamla(String branch, int boys_count, int girls_count, String road, String date) {
        this.branch = branch;
        this.boys_count = boys_count;
        this.girls_count = girls_count;
        this.road = road;
        this.date = date;
    }

    public Hamla() {
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setAllMeals(int allMeals) {
        this.allMeals = allMeals;
    }

    public void setAllClothes(int allClothes) {
        this.allClothes = allClothes;
    }

    public void setAllBlankets(int allBlankets) {
        this.allBlankets = allBlankets;
    }

    public void setAllCases(int allCases) {
        this.allCases = allCases;
    }

    /* ****** bus times in ms, null when not entered ****** */

    @Exclude
    @Nullable
    public Long busArrivedAt() {
        return Trail.millis(bus_arrived_at);
    }

    @Exclude
    @Nullable
    public Long startedAt() {
        return Trail.millis(started_at);
    }

    @Exclude
    @Nullable
    public Long finishedAt() {
        return Trail.millis(finished_at);
    }

    /* ****** who/when as text, null when not recorded ****** */

    @Exclude
    @Nullable
    public String created() {
        return Trail.line(trail_created_by, trail_created_at);
    }

    @Exclude
    @Nullable
    public String updated() {
        return Trail.line(trail_updated_by, trail_updated_at);
    }

    @Exclude
    @Nullable
    public String busArrivedEntered() {
        return Trail.line(trail_bus_arrived_by, trail_bus_arrived_at);
    }

    @Exclude
    @Nullable
    public String startedEntered() {
        return Trail.line(trail_started_by, trail_started_at);
    }

    @Exclude
    @Nullable
    public String finishedEntered() {
        return Trail.line(trail_finished_by, trail_finished_at);
    }

    @Override
    public int compareTo(@NonNull Object o) {
        /* For Ascending order*/
        //        return this.count-compared;

        /* For Descending order do like this */
        //    return compared.compareTo(this.mosharkaType);

        // newest first; old "d-M-yyyy" and new "YYYY-MM-DD" dates both compare correctly
        return Dates.toIso(((Hamla) o).date).compareTo(Dates.toIso(this.date));
    }
}
