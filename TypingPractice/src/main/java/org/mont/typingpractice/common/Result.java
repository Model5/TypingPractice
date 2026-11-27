package org.mont.typingpractice.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "统一响应体")
public class Result<T> {
    @Schema(description = "业务码：200 成功，其他失败", example = "200")
    private Integer code;

    @Schema(description = "提示信息", example = "success")
    private String msg;

    @Schema(description = "业务数据，可能为 null")
    private T data;

    public static <T> Result<T> ok () {
        return build(200, "succuss", null);
    }

    public static <T> Result<T> ok (T data) {
        return build(200, "succuss", data);
    }

    public static <T> Result<T> ok (String msg) {
        return build(200, msg, null);
    }

    public static <T> Result<T> ok (String msg, T data) {
        return build(200, msg , data);
    }

    public static <T> Result<T> fail (String msg) {
        return build(500 , msg , null);
    }

    private static <T> Result<T> build(int code , String msg , T data) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }
}