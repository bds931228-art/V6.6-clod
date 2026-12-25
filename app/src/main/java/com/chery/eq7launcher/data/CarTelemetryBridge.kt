package com.chery.eq7launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import com.chery.eq7launcher.model.VehicleData
import kotlin.math.roundToInt

class CarTelemetryBridge(private val context: Context) {
    private var carInstance: Any? = null
    private var propertyManager: Any? = null
    private var serviceConnection: ServiceConnection? = null

    private companion object {
        const val TAG = "CarTelemetry"
        const val PROP_SPEED = 0x11600207          // PERF_VEHICLE_SPEED (Float)
        const val PROP_EV_BATTERY = 0x11400309     // EV_BATTERY_LEVEL (Int32)
        const val PROP_RANGE = 0x11600308          // RANGE_REMAINING (Float)
        const val PROP_BATTERY_RANGE = 0x2160030d  // BATTERY_RANGE_REMAINING (Float)
    }

    fun connect() {
        try {
            val carClass = Class.forName("android.car.Car")
            Log.d(TAG, "Loaded android.car.Car successfully")

            // 1. محاولة الطريقة الحديثة (Android 10+)
            val modernConnected = try {
                val createCar = carClass.getMethod("createCar", Context::class.java)
                carInstance = createCar.invoke(null, context.applicationContext)
                val getManager = carClass.getMethod("getCarManager", String::class.java)
                propertyManager = getManager.invoke(carInstance, "property")
                Log.d(TAG, "Connected via createCar(Context), mgr=$propertyManager")
                propertyManager != null
            } catch (e: Exception) {
                Log.w(TAG, "createCar(Context) failed, falling back to ServiceConnection: ${e.message}")
                false
            }

            if (modernConnected) return

            // 2. الطريقة الكلاسيكية (Android 9 / API 28)
            val conn = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                    Log.d(TAG, "onServiceConnected: $name")
                    try {
                        val getManager = carClass.getMethod("getCarManager", String::class.java)
                        propertyManager = getManager.invoke(carInstance, "property")
                        Log.d(TAG, "PropertyManager ready: $propertyManager")
                    } catch (e: Exception) {
                        Log.e(TAG, "getCarManager failed in onServiceConnected", e)
                    }
                }

                override fun onServiceDisconnected(name: ComponentName?) {
                    Log.w(TAG, "onServiceDisconnected: $name")
                    propertyManager = null
                }
            }
            serviceConnection = conn

            val createCarLegacy = carClass.getMethod(
                "createCar",
                Context::class.java,
                ServiceConnection::class.java
            )
            carInstance = createCarLegacy.invoke(null, context.applicationContext, conn)
            val connectMethod = carClass.getMethod("connect")
            connectMethod.invoke(carInstance)
            Log.d(TAG, "Called legacy car.connect()")
        } catch (e: Exception) {
            Log.e(TAG, "CarTelemetry connect() failed completely", e)
        }
    }

    fun readInto(current: VehicleData): VehicleData {
        val mgr = propertyManager ?: return current
        val speedMs = readFloat(mgr, PROP_SPEED)
        val battery = readInt(mgr, PROP_EV_BATTERY)
        val rangeRaw = readFloat(mgr, PROP_RANGE) ?: readFloat(mgr, PROP_BATTERY_RANGE)

        Log.d(TAG, "Read -> speedMs=$speedMs, battery=$battery, rangeRaw=$rangeRaw")

        val newSpeedKmh = if (speedMs != null) (speedMs * 3.6f).coerceAtLeast(0f) else current.speedKmh
        val newBattery = battery?.coerceIn(0, 100) ?: current.batteryPercent
        val newRangeKm = if (rangeRaw != null && rangeRaw >= 0f) {
            val km = if (rangeRaw > 1500f) rangeRaw / 1000f else rangeRaw
            km.roundToInt()
        } else current.baseRangeCltcKm

        return current.copy(
            speedKmh = newSpeedKmh,
            batteryPercent = newBattery,
            baseRangeCltcKm = newRangeKm
        )
    }

    private fun readFloat(mgr: Any, propId: Int): Float? = try {
        val valueObj = mgr.javaClass
            .getMethod("getFloatProperty", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            .invoke(mgr, propId, 0) as? Float
        valueObj ?: readPropertyValue(mgr, propId)?.let { (it as? Number)?.toFloat() }
    } catch (e: Exception) {
        Log.e(TAG, "readFloat(0x${propId.toString(16)}) failed: ${e.cause?.message ?: e.message}")
        null
    }

    private fun readInt(mgr: Any, propId: Int): Int? = try {
        val valueObj = mgr.javaClass
            .getMethod("getIntProperty", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            .invoke(mgr, propId, 0) as? Int
        valueObj ?: readPropertyValue(mgr, propId)?.let { (it as? Number)?.toInt() }
    } catch (e: Exception) {
        Log.e(TAG, "readInt(0x${propId.toString(16)}) failed: ${e.cause?.message ?: e.message}")
        null
    }

    private fun readPropertyValue(mgr: Any, propId: Int): Any? = try {
        val propValue = mgr.javaClass
            .getMethod("getProperty", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            .invoke(mgr, propId, 0) ?: return null
        propValue.javaClass.getMethod("getValue").invoke(propValue)
    } catch (e: Exception) {
        Log.e(TAG, "readPropertyValue(0x${propId.toString(16)}) failed: ${e.cause?.message ?: e.message}")
        null
    }

    fun disconnect() {
        try {
            carInstance?.javaClass?.getMethod("disconnect")?.invoke(carInstance)
        } catch (e: Exception) {
            Log.w(TAG, "disconnect failed: ${e.message}")
        }
        propertyManager = null
        carInstance = null
        serviceConnection = null
    }
}
