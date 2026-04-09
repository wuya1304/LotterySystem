package com.springboot.lotterysystem.Dao.DataObject;
import lombok.Data;

@Data
public class Encrypt {
    private String value;

    public Encrypt(String value) {
        this.value = value;
    }

    public Encrypt() {
    }
}
