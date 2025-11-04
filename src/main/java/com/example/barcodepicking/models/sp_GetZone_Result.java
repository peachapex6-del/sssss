package com.example.barcodepicking.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class sp_GetZone_Result {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "zone_code")
    public String ZoneCode;

    @ColumnInfo(name = "zone_name")
    public String ZoneName;

    public sp_GetZone_Result(String ZoneCode, String ZoneName) {
        this.ZoneCode = ZoneCode;
        this.ZoneName = ZoneName;
    }

    //strCode
    public String getStrCode() {
        return ZoneCode;
    }

    public void setStrCode(String strCode) {
        this.ZoneCode = ZoneCode;
    }

    //strDesc
    public String getStrDesc() {
        return ZoneName;
    }

    public void setStrDesc(String strDesc) {
        this.ZoneName = ZoneName;
    }

    // add this line
    @Override
    public String toString() {
        return getStrDesc();
    }
}
