package com.springboot.lotterysystem.Dao.DataObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=true)
public class UserDo extends BaseDO{
    private String userName;
    private String email;
    private String password;
    private String identity;
    private Encrypt phoneNumber;
}
