package org.example.springboot.common;

import org.example.springboot.common.DeviceIdGenerator;

public class Result<T> {
    private String code;
    private String msg;
    private T data;
    private String deviceId;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Result() {
    }

    public Result(T data) {
        this.data = data;
    }

    public static Result success() {
        Result result = new Result<>();
        result.setCode("0");
        result.setMsg("成功");
        result.setDeviceId(DeviceIdGenerator.getWindowsDeviceId());
        return result;
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>(data);
        result.setCode("0");
        result.setMsg("成功");
        result.setDeviceId(DeviceIdGenerator.getWindowsDeviceId());
        return result;
    }

    public static <T> Result<T> error(String code, String msg,T data) {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(data);
        result.setDeviceId(DeviceIdGenerator.getWindowsDeviceId());
        return result;
    }
    public static <T> Result<T> error(String code, String msg) {
        return error(code, msg, null);
    }

}
