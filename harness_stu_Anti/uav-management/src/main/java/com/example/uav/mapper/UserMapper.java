package com.example.uav.mapper;

import com.example.uav.domain.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问层接口（MyBatis Mapper）。
 */
@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户。
     *
     * @param username 用户名
     * @return 用户实体，不存在则返回 null
     */
    @Select("SELECT * FROM t_user WHERE username = #{username} AND deleted = 0")
    User findByUsername(String username);

    /**
     * 新增用户记录。
     *
     * @param user 用户实体
     * @return 影响行数
     */
    @Insert("INSERT INTO t_user (username, password, nickname, role, created_at, deleted) " +
            "VALUES (#{username}, #{password}, #{nickname}, #{role}, #{createdAt}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
}
