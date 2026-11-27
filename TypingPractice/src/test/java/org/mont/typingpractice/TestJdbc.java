package org.mont.typingpractice;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestJdbc {
    public static void main(String[] args) {
        String url = "jdbc:mysql://127.0.0.1:3306/typing_login?useUnicode=true&characterEncoding=utf8&useSSL=false";
        String user = "root";
        String password = "1234567a";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("✅ 数据库连接成功！");
        } catch (Exception e) {
            System.out.println("❌ 连接失败：");
            e.printStackTrace();
        }
    }
}