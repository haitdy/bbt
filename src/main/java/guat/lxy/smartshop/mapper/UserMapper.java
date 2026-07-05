package guat.lxy.smartshop.mapper;

import guat.lxy.smartshop.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {

    // 根据用户名查询用户
    @Select("SELECT * FROM t_user WHERE username = #{username} AND active = 1")
    User findByUsername(String username);

    // 根据用户ID查询角色
    @Select("SELECT r.role FROM t_role r " +
            "INNER JOIN t_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<String> findRolesByUserId(Integer userId);
}
