package com.flygame.mapper;

import com.flygame.domain.UserAccount;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserAccountMapper {
    @Select("SELECT id, username, display_name, password_hash, created_at, last_login_at " +
            "FROM users WHERE username = #{username}")
    UserAccount findByUsername(@Param("username") String username);

    @Select("SELECT id, username, display_name, password_hash, created_at, last_login_at " +
            "FROM users WHERE id = #{id}")
    UserAccount findById(@Param("id") Long id);

    @Insert("INSERT INTO users (username, display_name, password_hash) " +
            "VALUES (#{username}, #{displayName}, #{passwordHash})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAccount account);

    @Update("UPDATE users SET last_login_at = NOW() WHERE id = #{id}")
    int updateLastLoginAt(@Param("id") Long id);
}
