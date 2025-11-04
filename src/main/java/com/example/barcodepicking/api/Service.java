package com.example.barcodepicking.api;

import com.example.barcodepicking.models.sp_GetZone_Result;
import com.example.barcodepicking.models.sp_ScanKanban_Result;
import com.example.barcodepicking.models.sp_ScanLabel_Result;
import com.example.barcodepicking.models.sp_UserLogin_Result;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface Service {

    public static Api getClient(){
        return Client.getClient().create(Api.class);
    }

    public interface Api {

        //Login
        @GET("api/Login")
        Call<List<sp_UserLogin_Result>> Login(@Query("User")String User);

        //GetZone
        @GET("api/Zone")
        Call<List<sp_GetZone_Result>> GetZone(@Query("ZoneCode")String ZoneCode);

        //ScanLabel
        @GET("api/ScanLabel")
        Call<List<sp_ScanLabel_Result>> ScanLabel(@Query("ZoneCode")String ZoneCode, @Query("Label")String Label, @Query("UserUpdate")String UserUpdate);

        //ScanKanban
        @GET("api/ScanKanban")
        Call<List<sp_ScanKanban_Result>> ScanKanban(@Query("ZoneCode")String ZoneCode, @Query("Label")String Label, @Query("LabelKanban")String LabelKanban, @Query("UserUpdate")String UserUpdate);

        //UsersLock
        @GET("api/UsersLock")
        Call<String> UsersLock(@Query("User")String User, @Query("UserUnlock")String UserUnlock, @Query("Label")String Label);

        //UsersLockSkip => stem IsSkip
        @GET("api/UsersLockSkip")
        Call<String> UsersLockSkip(@Query("User")String User, @Query("UserUnlock")String UserUnlock, @Query("Label")String Label);

        //Skip
        @GET("api/Skip")
        Call<String> Skip(@Query("Action")String Action, @Query("PackLine")String PackLine, @Query("PackSeq")int PackSeq, @Query("ZoneCode")String ZoneCode, @Query("PlanPickingDate")String PlanPickingDate, @Query("IsSkip")String IsSkip, @Query("UserUpdate")String UserUpdate);
    }

}