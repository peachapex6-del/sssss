package com.example.barcodepicking.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class sp_ScanLabel_Result {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "label")
    public String Label;

    @ColumnInfo(name = "pack_line")
    public String PackLine;

    @ColumnInfo(name = "pack_seq")
    public int PackSeq;

    @ColumnInfo(name = "zone_code")
    public String ZoneCode;

    @ColumnInfo(name = "plan_picking_date")
    public String PlanPickingDate;

    @ColumnInfo(name = "part_no")
    public String PartNo;

    @ColumnInfo(name = "address")
    public String Address;

    @ColumnInfo(name = "label_status")
    public String LabelStatus;

    @ColumnInfo(name = "count_label")
    public int CountLabel;

    @ColumnInfo(name = "count_label_total")
    public int CountLabelTotal;

}
