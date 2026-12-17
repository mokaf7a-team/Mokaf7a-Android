package com.resala.mokaf7a.classes;

import androidx.annotation.Nullable;

import com.google.firebase.database.Exclude;
import com.resala.mokaf7a.utils.Trail;

public class Report {
    public String address;
    public String app;
    public String area;
    public Object blankets;
    public String branch;
    public Object case_num;
    public Object clothes_num;
    public String date;
    public String feed_back;
    public String feed_back_type;
    public String feed_back_details;
    public String first_feedback;
    public String gender;
    public String help_date;
    public Object id;
    public Object meals;
    public String name;
    public String notes;
    public String phoneNo;
    public String pushid;
    public String second_feedback; // not shown since 2.1; old values kept
    public String seen;
    public String state;
    public String case_name;

    // who/when (2.1), see utils/Trail. Object, not String/Long: missing or unexpected values
    // (old data, web edits) must never break loading; read them through the methods below.
    public Object trail_contact_created_by;
    public Object trail_contact_created_at;
    public Object trail_contact_updated_by;
    public Object trail_contact_updated_at;
    public Object trail_feedback_created_by;
    public Object trail_feedback_created_at;
    public Object trail_feedback_updated_by;
    public Object trail_feedback_updated_at;
    public Object trail_transferred_from;
    public Object trail_transferred_by;
    public Object trail_transferred_at;

    //for new report
    public Report(String address,
                  String area,
                  String branch,
                  String date,
                  String gender,
                  String name,
                  String notes,
                  String phoneNo,
                  String pushid,
                  String seen,
                  String state) {
        this.address = address;
        this.app = "Android";
        this.area = area;
        this.blankets = "";
        this.branch = branch;
        this.case_num = "";
        this.clothes_num = "";
        this.case_name = "";
        this.date = date;
        this.feed_back = "";
        this.feed_back_type = "";
        this.gender = gender;
        this.help_date = "";
        this.id = "";
        this.meals = "";
        this.name = name;
        this.notes = notes;
        this.phoneNo = phoneNo;
        this.pushid = pushid;
        this.seen = seen;
        this.state = state;
        this.first_feedback = "";
        this.second_feedback = "";
        this.feed_back_details = "";

    }

    public Report() {

    }

    public void setId(Object id) {
        this.id = id;
    }


    /* ****** who/when as text, null when not recorded ****** */

    @Exclude
    @Nullable
    public String contactCreated() {
        return Trail.line(trail_contact_created_by, trail_contact_created_at);
    }

    @Exclude
    @Nullable
    public String contactUpdated() {
        return Trail.line(trail_contact_updated_by, trail_contact_updated_at);
    }

    @Exclude
    @Nullable
    public String feedbackCreated() {
        return Trail.line(trail_feedback_created_by, trail_feedback_created_at);
    }

    @Exclude
    @Nullable
    public String feedbackUpdated() {
        return Trail.line(trail_feedback_updated_by, trail_feedback_updated_at);
    }

    /** Branch it was last moved from, or null if never moved. */
    @Exclude
    @Nullable
    public String transferredFrom() {
        return Trail.text(trail_transferred_from);
    }

    @Exclude
    @Nullable
    public String transferred() {
        return Trail.line(trail_transferred_by, trail_transferred_at);
    }
}
