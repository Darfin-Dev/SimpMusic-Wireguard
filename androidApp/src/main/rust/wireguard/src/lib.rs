// WireGuard transport adapted from Mangayomi Glitch v0.9.513.
// Original implementation: rust/src/wireguard_glitch.rs
// Keep the upstream GPL-3.0 license and attribution when redistributing.
mod wireguard_glitch;

use jni::objects::{JObject, JString};
use jni::sys::{jboolean, jlong, jlongArray, jstring, JNI_FALSE, JNI_TRUE};
use jni::JNIEnv;
use std::ffi::{CStr, CString};
use std::mem::MaybeUninit;
use std::ptr;

fn java_string(env: &mut JNIEnv, value: JString) -> Result<String, String> {
    env.get_string(&value)
        .map(|value| value.into())
        .map_err(|error| error.to_string())
}

#[no_mangle]
pub extern "system" fn Java_com_maxrave_simpmusic_wireguard_WireGuardNative_check(
    mut env: JNIEnv,
    _this: JObject,
    config: JString,
) -> jstring {
    let text = match java_string(&mut env, config) {
        Ok(text) => text,
        Err(error) => {
            let _ = env.throw_new("java/lang/IllegalArgumentException", error);
            return ptr::null_mut();
        }
    };
    let config = match CString::new(text) {
        Ok(config) => config,
        Err(_) => {
            let _ = env.throw_new("java/lang/IllegalArgumentException", "Config contains NUL byte");
            return ptr::null_mut();
        }
    };
    let error = unsafe { wireguard_glitch::glitch_wireguard_check(config.as_ptr()) };
    if error.is_null() {
        ptr::null_mut()
    } else {
        let message = unsafe { CStr::from_ptr(error) }.to_string_lossy().into_owned();
        unsafe { wireguard_glitch::glitch_wireguard_free(error) };
        env.new_string(message).map_or(ptr::null_mut(), |value| value.into_raw())
    }
}

#[no_mangle]
pub extern "system" fn Java_com_maxrave_simpmusic_wireguard_WireGuardNative_start(
    mut env: JNIEnv,
    _this: JObject,
    config: JString,
) -> jlongArray {
    let text = match java_string(&mut env, config) {
        Ok(text) => text,
        Err(error) => {
            let _ = env.throw_new("java/lang/IllegalArgumentException", error);
            return ptr::null_mut();
        }
    };
    let config = match CString::new(text) {
        Ok(config) => config,
        Err(_) => {
            let _ = env.throw_new("java/lang/IllegalArgumentException", "Config contains NUL byte");
            return ptr::null_mut();
        }
    };
    let mut port = 0u16;
    let mut error = ptr::null_mut();
    let handle = unsafe {
        wireguard_glitch::glitch_wireguard_start(config.as_ptr(), &mut port, &mut error)
    };
    if handle == 0 {
        let message = if error.is_null() {
            "WireGuard tunnel could not start".to_string()
        } else {
            let message = unsafe { CStr::from_ptr(error) }.to_string_lossy().into_owned();
            unsafe { wireguard_glitch::glitch_wireguard_free(error) };
            message
        };
        let _ = env.throw_new("java/lang/IllegalStateException", message);
        return ptr::null_mut();
    }
    let values = [handle as jlong, port as jlong];
    let array = match env.new_long_array(2) {
        Ok(array) => array,
        Err(error) => {
            let _ = wireguard_glitch::glitch_wireguard_stop(handle);
            let _ = env.throw_new("java/lang/IllegalStateException", error.to_string());
            return ptr::null_mut();
        }
    };
    if let Err(error) = env.set_long_array_region(&array, 0, &values) {
        let _ = wireguard_glitch::glitch_wireguard_stop(handle);
        let _ = env.throw_new("java/lang/IllegalStateException", error.to_string());
        return ptr::null_mut();
    }
    array.into_raw()
}

#[no_mangle]
pub extern "system" fn Java_com_maxrave_simpmusic_wireguard_WireGuardNative_stop(
    _env: JNIEnv,
    _this: JObject,
    handle: jlong,
) -> jboolean {
    if wireguard_glitch::glitch_wireguard_stop(handle as i64) == 1 { JNI_TRUE } else { JNI_FALSE }
}

#[no_mangle]
pub extern "system" fn Java_com_maxrave_simpmusic_wireguard_WireGuardNative_status(
    mut env: JNIEnv,
    _this: JObject,
    handle: jlong,
) -> jstring {
    let mut status = MaybeUninit::<wireguard_glitch::GlitchWireguardStatus>::uninit();
    let ok = unsafe { wireguard_glitch::glitch_wireguard_status(handle as i64, status.as_mut_ptr()) };
    if ok == 0 {
        let _ = env.throw_new("java/lang/IllegalStateException", "Unknown WireGuard tunnel handle");
        return ptr::null_mut();
    }
    let status = unsafe { status.assume_init() };
    let error = if status.error.is_null() {
        String::new()
    } else {
        let message = unsafe { CStr::from_ptr(status.error) }.to_string_lossy().into_owned();
        unsafe { wireguard_glitch::glitch_wireguard_free(status.error) };
        message
    };
    let value = format!(
        "handshakeAgeMs={};packetAgeMs={};rxBytes={};txBytes={};error={}",
        status.handshake_age_ms, status.packet_age_ms, status.rx_bytes, status.tx_bytes, error
    );
    env.new_string(value).map_or(ptr::null_mut(), |value| value.into_raw())
}
