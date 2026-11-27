package org.mont.typingpractice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理员修改用户请求")
public class AdminUpdateUserDTO {
    @Schema(description = "新昵称，传 null 表示不修改", example = "新昵称")
    private String nickname;

    @Schema(description = "新角色，传 null 表示不修改", example = "ADMIN", allowableValues = {"USER", "ADMIN"})
    private String role;
}