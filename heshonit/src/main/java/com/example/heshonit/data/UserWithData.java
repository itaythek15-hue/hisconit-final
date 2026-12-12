package com.example.heshonit.data;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

/** יחסים: משתמש אחד, הרבה הכנסות והוצאות, ויעד אחד. */
public class UserWithData {
    @Embedded
    public User user;

    @Relation(parentColumn = "uid", entityColumn = "uid")
    public List<Income> incomes;

    @Relation(parentColumn = "uid", entityColumn = "uid")
    public List<Outcome> outcomes;

    @Relation(parentColumn = "uid", entityColumn = "uid")
    public GoalEntity goal;
}
