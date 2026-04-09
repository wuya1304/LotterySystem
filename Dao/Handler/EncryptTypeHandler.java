package com.springboot.lotterysystem.Dao.Handler;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import com.springboot.lotterysystem.Dao.DataObject.Encrypt;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数据库操作自动加密和解密
 */
//被处理的Java类型
@MappedTypes(Encrypt.class)
//转换为数据库的varchar类型
@MappedJdbcTypes(JdbcType.VARCHAR)
public class EncryptTypeHandler extends BaseTypeHandler<Encrypt> {
    //加密密钥
    private final byte[] KEY = "1DX5Z9C1S2D2FC4Y".getBytes(StandardCharsets.UTF_8);
    /**
     * 设置参数
     * @param ps SQL 预编译对象
     * @param i 需要赋值的索引位置
     * @param parameter 原本位置i需要赋的值
     * @param jdbcType jdbc类型
     * @throws SQLException
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Encrypt parameter, JdbcType jdbcType) throws SQLException {
        if (parameter == null || parameter.getValue() == null){
            //参数为空,将所需位置设置为空
            ps.setString(i,null);
        }
        //加密
        AES aes = SecureUtil.aes(KEY);
        String str = aes.encryptHex(parameter.getValue());
        //设置加密后的数据
        ps.setString(i, str);
    }

    /**
     * 获取值
     * @param rs 结果集
     * @param columnName 索引名
     * @return
     * @throws SQLException
     */
    @Override
    public Encrypt getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return decrypt(rs.getString(columnName));
    }

    /**
     * 获取值
     * @param rs 结果集
     * @param columnIndex 索引
     * @return
     * @throws SQLException
     */
    @Override
    public Encrypt getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return decrypt(rs.getString(columnIndex));
    }

    /**
     * 针对存储过程获取值
     * @param cs 结果集
     * @param columnIndex 索引
     * @return
     * @throws SQLException
     */
    @Override
    public Encrypt getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return decrypt(cs.getString(columnIndex));
    }

    /**
     * 解密函数
     * @param str 要解密的对象
     * @return 解密后的结果
     */
    private Encrypt decrypt(String str){
        if (!StringUtils.hasText(str)){
            //str为空
            return null;
        }
        AES aes = SecureUtil.aes(KEY);
        String s = aes.decryptStr(str);
        return new Encrypt(s);
    }
}
