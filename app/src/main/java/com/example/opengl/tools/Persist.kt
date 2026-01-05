package com.example.opengl.tools

import android.os.Parcel
import android.os.Parcelable
import com.example.opengl.tools.Persist.Companion.kv
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.io.Serializable
import kotlin.reflect.KProperty

class Persist<T>(
    private val key: String,
    private val defaultValue: T,
) {
    companion object {
        val kv = MMKV.mmkvWithID("eGVaH8hMHBxP66Gx", MMKV.MULTI_PROCESS_MODE, "SSq3jRD54P8Hj3cn")
    }

    operator fun getValue(thisRef: Any?, property: KProperty<*>): T {
        if (!kv.containsKey(key)) {
            saveData(key, defaultValue)
            return defaultValue
        }
        val savedValue = when {
            defaultValue is Int -> kv.decodeInt(key, defaultValue)
            defaultValue is String -> kv.decodeString(key, defaultValue)
            defaultValue is Long -> kv.decodeLong(key, defaultValue)
            defaultValue is Float -> kv.decodeFloat(key, defaultValue)
            defaultValue is Boolean -> kv.decodeBool(key, defaultValue)
            defaultValue is Double -> kv.decodeDouble(key, defaultValue)
            defaultValue as? Set<String> != null -> kv.getStringSet(key, defaultValue)
            defaultValue is ByteArray -> kv.getBytes(key, defaultValue)
            defaultValue is Serializable -> kv.getBytes(key, defaultValue.serializeToBytes()).deserialization()
            defaultValue is Parcelable -> kv.getBytes(key, defaultValue.parcelableToBytes())
                .deparcelable(defaultValue::class.java)

            else -> defaultValue
        } as? T
        if (savedValue != null) {
            return savedValue
        }
        return defaultValue
    }

    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        saveData(key, value)
        CoroutineScope(Dispatchers.IO).launch {
            _flow.emit(value)
        }
    }

    var value by this

    private val _flow = MutableStateFlow(value)
    val flow = _flow as StateFlow<T>
}

fun <T> saveData(key: String, value: T) {
    if (value is Int) {
        kv.encode(key, value)
    } else if (value is String) {
        kv.encode(key, value)
    } else if (value is Long) {
        kv.encode(key, value)
    } else if (value is Float) {
        kv.encode(key, value)
    } else if (value is Boolean) {
        kv.encode(key, value)
    } else if (value is Double) {
        kv.encode(key, value)
    } else if (value as? Set<String> != null) {
        kv.putStringSet(key, value)
    } else if (value is ByteArray) {
        kv.putBytes(key, value as ByteArray)
    } else if (value is java.io.Serializable) {
        kv.putBytes(key, value.serializeToBytes())
    } else if (value is Parcelable) {
        kv.putBytes(key, value.parcelableToBytes())
    }
}

fun Any.serializeToBytes(): ByteArray = runCatching {
    ByteArrayOutputStream().use { bos ->
        ObjectOutputStream(bos).use { oos ->
            oos.writeObject(this)
            oos.flush()
            bos.toByteArray()
        }
    }
}.getOrDefault(ByteArray(0))

fun <T : Parcelable> T.parcelableToBytes(): ByteArray = runCatching {
    Parcel.obtain().let { parcel ->
        writeToParcel(parcel, 0)
        val result = parcel.marshall()
        parcel.recycle()
        result
    }
}.getOrDefault(ByteArray(0))

@Suppress("UNCHECKED_CAST")
fun <T> ByteArray.deserialization(): T? = runCatching {
    ByteArrayInputStream(this).use { bis ->
        ObjectInputStream(bis).use { ois ->
            ois.readObject() as? T
        }
    }
}.getOrNull()

@Suppress("UNCHECKED_CAST")
inline fun <reified T : Parcelable> ByteArray.deparcelable(clz: Class<*>): T? = runCatching {
    Parcel.obtain().let { parcel ->
        parcel.unmarshall(this, 0, size)
        parcel.setDataPosition(0)
        val result = (clz.getDeclaredField("CREATOR").get(null) as? Parcelable.Creator<T>)?.createFromParcel(parcel)
        parcel.recycle()
        result
    }
}.getOrNull()