package guat.lxy.smartshop.mapper;

import guat.lxy.smartshop.entity.Product;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

@Mapper
public interface ProductMapper {

    // 根据ID查询商品
    @Select("SELECT p.*, c.name AS category_name " +
            "FROM product p " +
            "LEFT JOIN category c ON p.cat_id = c.id " +
            "WHERE p.id = #{id}")
    Product findById(Integer id);

    // 动态SQL：多条件组合查询
    @SelectProvider(type = ProductSqlProvider.class, method = "findByCondition")
    List<Product> findByCondition(
            @Param("name") String name,
            @Param("catId") Integer catId,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice
    );

    // 新增商品
    @Insert("INSERT INTO product(name, photo_url, price, descp, release_date, cat_id) " +
            "VALUES(#{name}, #{photoUrl}, #{price}, #{descp}, #{releaseDate}, #{catId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int add(Product product);

    // 修改商品
    @Update("UPDATE product SET name=#{name}, photo_url=#{photoUrl}, price=#{price}, " +
            "descp=#{descp}, release_date=#{releaseDate}, cat_id=#{catId} WHERE id=#{id}")
    int update(Product product);

    // 删除商品
    @Delete("DELETE FROM product WHERE id=#{id}")
    int delete(Integer id);

    // 内部类：动态SQL构建
    class ProductSqlProvider {
        public String findByCondition(String name, Integer catId, Double minPrice, Double maxPrice) {
            return new SQL() {{
                SELECT("p.*, c.name AS category_name");
                FROM("product p");
                LEFT_OUTER_JOIN("category c ON p.cat_id = c.id");

                if (name != null && !name.isEmpty()) {
                    WHERE("p.name LIKE CONCAT('%', #{name}, '%')");
                }
                if (catId != null) {
                    WHERE("p.cat_id = #{catId}");
                }
                if (minPrice != null) {
                    WHERE("p.price >= #{minPrice}");
                }
                if (maxPrice != null) {
                    WHERE("p.price <= #{maxPrice}");
                }

                ORDER_BY("p.id ASC");
            }}.toString();
        }
    }
}