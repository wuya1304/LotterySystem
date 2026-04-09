package com.springboot.lotterysystem.Controller;

import com.springboot.lotterysystem.Common.ErrorCode.ControllerErrorCode;
import com.springboot.lotterysystem.Common.Exception.ControllerException;
import com.springboot.lotterysystem.Common.Utils.JacksonUtil;
import com.springboot.lotterysystem.Common.pojo.CommonResult;
import com.springboot.lotterysystem.Controller.Param.UserLoginParam;
import com.springboot.lotterysystem.Controller.Param.UserRegisterParam;
import com.springboot.lotterysystem.Controller.Result.UserListResult;
import com.springboot.lotterysystem.Controller.Result.UserLoginResult;
import com.springboot.lotterysystem.Controller.Result.UserRegisterResult;
import com.springboot.lotterysystem.Dao.DataObject.UserDo;
import com.springboot.lotterysystem.Service.DTO.UserListDTO;
import com.springboot.lotterysystem.Service.DTO.UserLoginDTO;
import com.springboot.lotterysystem.Service.DTO.UserRegisterDTO;
import com.springboot.lotterysystem.Service.Enum.UserIdentityEnum;
import com.springboot.lotterysystem.Service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
public class UserController {

    private final Logger logger = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserService userService;
    /**
     * 注册
     * 前端传递JSON格式的信息
     */
    @RequestMapping("/register")
    public CommonResult<UserRegisterResult> userRegister(@Validated @RequestBody UserRegisterParam param){
        logger.info("用户注册:UserController userRegister param:{}", param);
        UserRegisterDTO userRegisterDTO = userService.userRegister(param);
        return CommonResult.success(convertToUserRegisterResult(userRegisterDTO));
    }

    @RequestMapping("/login")
    public CommonResult<UserLoginResult> userLogin(@Validated @RequestBody UserLoginParam param){
        logger.info("用户登录:UserController userLogin param:{}", JacksonUtil.writeValueAsString(param));
        UserLoginDTO userLoginDTO = userService.login(param);
        return CommonResult.success(convertToUserLoginResult(userLoginDTO));
    }

    @RequestMapping("/getUserList")
    public CommonResult<List<UserListResult>> getUserList(String identity) {
        logger.info("获取用户列表:UserController getUserList identity:{}", identity);
        List<UserListDTO> userListDTO = userService.getUserList(UserIdentityEnum.forName(identity));
        return CommonResult.success(convertToUserListResult(userListDTO));
    }

    private List<UserListResult> convertToUserListResult(List<UserListDTO> userListDTO) {
        if (userListDTO == null || userListDTO.isEmpty()){
            return Arrays.asList();
        }
        List<UserListResult> result = new ArrayList<>();
        for (UserListDTO user : userListDTO) {
            UserListResult userListResult = new UserListResult();
            userListResult.setUserName(user.getUserName());
            userListResult.setIdentity(user.getIdentity());
            userListResult.setUserId(user.getId());
            result.add(userListResult);
        }
        return result;
    }

    //转换信息
    private UserLoginResult convertToUserLoginResult(UserLoginDTO userLoginDTO) {
        if (userLoginDTO == null) {
            throw new ControllerException(ControllerErrorCode.LOGIN_ERROR);
        }
        UserLoginResult userLoginResult = new UserLoginResult();
        userLoginResult.setToken(userLoginDTO.getToken());
        userLoginResult.setIdentity(userLoginDTO.getIdentity().name());
        return userLoginResult;
    }

    //转换信息
    private UserRegisterResult convertToUserRegisterResult(UserRegisterDTO userRegisterDTO) {
        if (userRegisterDTO == null) {
            throw new ControllerException(ControllerErrorCode.REGISTER_ERROR);
        }
        UserRegisterResult result = new UserRegisterResult();
        result.setUserId(userRegisterDTO.getUserId());
        return result;
    }
}
