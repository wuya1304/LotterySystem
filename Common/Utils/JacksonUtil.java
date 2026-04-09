package com.springboot.lotterysystem.Common.Utils;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.json.JsonParseException;

import java.util.List;
import java.util.concurrent.Callable;

//封装Jackson 方便后续使用
public class JacksonUtil {
    //不允许创建实例
    private JacksonUtil() {
    }

    private final static ObjectMapper mapper;
    //单例操作
    static {
        mapper = new ObjectMapper();
    }

    private static ObjectMapper getObjectMapper() {
        return mapper;
    }

    private static <T> T tryParse(Callable<T> parser){
        return tryParse(parser, JacksonException.class);
    }

    private static <T> T tryParse(Callable<T> parser, Class<? extends Exception> check) {
        try {
            return parser.call();
        } catch (Exception var4) {
            if (check.isAssignableFrom(var4.getClass())) {
                throw new JsonParseException(var4);
            }
            throw new IllegalStateException(var4);
        }
    }

    //序列化方法
    public static String writeValueAsString(Object object){
        return JacksonUtil.tryParse(() ->{
            return JacksonUtil.getObjectMapper().writeValueAsString(object);
        });
    }

    /**
     * 反序列化
     * @param json      要反序列化的字符串
     * @param valueType 要反序列化的Java类型
     * @return
     * @param <T>
     */
    public static <T> T readValue(String json, Class<T> valueType){
        return JacksonUtil.tryParse(() -> {
            return JacksonUtil.getObjectMapper().readValue(json, valueType);
        });
    }

    /**
     * 反序列化List
     * @param json          要反序列化的字符串
     * @param parameterType List中的泛型参数
     * @return  List<parameterType>
     * @param <T>
     */
    public static <T> T readListValue(String json, Class<?> parameterType){
        JavaType javaType = JacksonUtil.getObjectMapper().getTypeFactory()
                .constructParametricType(List.class, parameterType);
        return JacksonUtil.tryParse(() -> {
            return JacksonUtil.getObjectMapper().readValue(json, javaType);
        });
    }
}
