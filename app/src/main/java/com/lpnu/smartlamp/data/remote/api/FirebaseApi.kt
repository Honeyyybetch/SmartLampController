package com.lpnu.smartlamp.data.remote.api

import com.lpnu.smartlamp.data.remote.dto.ControlDto
import com.lpnu.smartlamp.data.remote.dto.DeviceStatusDto
import com.lpnu.smartlamp.data.remote.dto.PushResponseDto
import com.lpnu.smartlamp.data.remote.dto.SensorRecordDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT

/** Retrofit-інтерфейс до Firebase Realtime Database (REST): вузол бази = <адреса>/<шлях>.json. */
interface FirebaseApi {

    @POST("sensorData.json")
    suspend fun pushSensorData(@Body data: SensorRecordDto): PushResponseDto

    @GET("control.json")
    suspend fun getControl(): Response<ControlDto>

    @PUT("control.json")
    suspend fun putControl(@Body control: ControlDto): ControlDto

    @PATCH("device_status.json")
    suspend fun patchDeviceStatus(@Body status: DeviceStatusDto): DeviceStatusDto
}
