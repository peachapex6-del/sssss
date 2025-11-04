package com.example.barcodepicking.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class sp_UserLogin_Result {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "user_name")
    public String UserName;

    @ColumnInfo(name = "name_last_name")
    public String Name_LastName;

    @ColumnInfo(name = "users_lock")
    public String UsersLock;

//part now
    @ColumnInfo(name = "pack_line")
    public String PackLine;

    @ColumnInfo(name = "pack_seq")
    public int PackSeq;

    @ColumnInfo(name = "zone_code")
    public String ZoneCode;

    @ColumnInfo(name = "plan_picking_date")
    public String PlanPickingDate;

}
