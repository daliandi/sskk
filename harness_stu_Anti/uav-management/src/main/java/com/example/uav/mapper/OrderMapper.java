package com.example.uav.mapper;

import com.example.uav.domain.entity.Order;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单数据访问层接口（MyBatis Mapper）。
 */
@Mapper
public interface OrderMapper {

    /**
     * 新增订单记录。
     *
     * @param order 订单实体
     * @return 影响行数
     */
    @Insert("INSERT INTO t_order (order_no, username, total_price, status, created_at, deleted) " +
            "VALUES (#{orderNo}, #{username}, #{totalPrice}, #{status}, #{createdAt}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    /**
     * 根据用户名查询订单列表。
     *
     * @param username 用户名
     * @return 订单列表
     */
    @Select("SELECT * FROM t_order WHERE username = #{username} AND deleted = 0 ORDER BY created_at DESC")
    List<Order> selectByUsername(String username);
}
