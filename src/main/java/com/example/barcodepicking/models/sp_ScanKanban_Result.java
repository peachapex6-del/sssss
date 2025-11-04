package com.example.barcodepicking.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class sp_ScanKanban_Result {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "label")
    public String Label;

    @ColumnInfo(name = "label_kanban")
    public String LabelKanban;

    @ColumnInfo(name = "renban_code")
    public String RenbanCode;

    @ColumnInfo(name = "kanban_status")
    public String KanbanStatus;

    @ColumnInfo(name = "count_label")
    public int CountLabel;

    @ColumnInfo(name = "count_label_total")
    public int CountLabelTotal;

}
