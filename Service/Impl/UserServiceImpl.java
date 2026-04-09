package com.springboot.lotterysystem.Service.Impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.springboot.lotterysystem.Common.ErrorCode.ServiceErrorCode;
import com.springboot.lotterysystem.Common.Exception.ServiceException;
import com.springboot.lotterysystem.Common.Utils.JWTUtil;
import com.springboot.lotterysystem.Common.Utils.RegexUtil;
import com.springboot.lotterysystem.Controller.Param.UserLoginParam;
import com.springboot.lotterysystem.Controller.Param.UserRegisterParam;
import com.springboot.lotterysystem.Dao.DataObject.Encrypt;
import com.springboot.lotterysystem.Dao.DataObject.UserDo;
import com.springboot.lotterysystem.Dao.Mapper.UserMapper;
import com.springboot.lotterysystem.Service.DTO.UserListDTO;
import com.springboot.lotterysystem.Service.DTO.UserLoginDTO;
import com.springboot.lotterysystem.Service.DTO.UserRegisterDTO;
import com.springboot.lotterysystem.Service.Enum.UserIdentityEnum;
import com.springboot.lotterysystem.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    UserMapper mapper;

    /**
     * 用户注册
     * @param param 注册参数
     * @return 返回给Controller层
     */
    @Override
    public UserRegisterDTO userRegister(UserRegisterParam param) {
        //校验注册参数
        checkRegisterInfo(param);
        //加密私密数据（构造dao层请求）
        UserDo user = new UserDo();
        user.setUserName(param.getName());
        user.setIdentity(param.getIdentity());
        user.setEmail(param.getMail());
        user.setPhoneNumber(new Encrypt(param.getPhoneNumber()));
        if (StringUtils.hasText(param.getPassword())) {
            //密码存在 进行加密处理
            user.setPassword(DigestUtil.sha256Hex(param.getPassword()));
        }
        //保存数据
        mapper.insertUser(user);
        // 构造返回
        UserRegisterDTO result = new UserRegisterDTO();
        result.setUserId(user.getId());
        return result;
    }

    /**
     * 用户登录
     * @param param 登录参数
     * @return 返回给Controller层
     */
    @Override
    public UserLoginDTO login(UserLoginParam param) {
        if (param == null){
            throw new ServiceException(ServiceErrorCode.LOGIN_INFO_NOT_EXIST);
        }
        UserDo user;
        //判断loginName是手机号还是邮箱
        if (RegexUtil.checkMobile(param.getLoginName())) {
            //手机号登录
            user = mapper.selectByPhoneNumber(new Encrypt(param.getLoginName()));
        } else if (RegexUtil.checkMail(param.getLoginName())) {
            //邮箱登录
            user = mapper.selectByMail(param.getLoginName());
        }else {
            throw new ServiceException(ServiceErrorCode.LOGIN_NAME_ERROR);
        }
        //校验登录信息
        if (user == null){
            throw new ServiceException(ServiceErrorCode.USER_INFO_IS_EMPTY);
        } else if (StringUtils.hasText(param.getMandatoryIdentity())
                    && !param.getMandatoryIdentity().equalsIgnoreCase(user.getIdentity())) {
            //身份登陆 且 登陆身份验证不通过
            throw new ServiceException(ServiceErrorCode.IDENTITY_ERROR);
        } else if (!DigestUtil.sha256Hex(param.getPassword())
                    .equals(user.getPassword())) {
            //校验密码不通过
            throw new ServiceException(ServiceErrorCode.PASSWORD_INCORRECT);
        }
        //校验完成
        //构造返回
        Map<String,Object> claim = new HashMap<String,Object>();
        claim.put("id",user.getId());
        claim.put("identity",user.getIdentity());
        String token = JWTUtil.genJwt(claim);
        UserLoginDTO result = new UserLoginDTO();
        result.setToken(token);
        result.setIdentity(UserIdentityEnum.forName(user.getIdentity()));
        return result;
    }

    @Override
    public List<UserListDTO> getUserList(UserIdentityEnum identity) {
        List<UserListDTO> result = new ArrayList<UserListDTO>();
        if (identity == null){
            result = mapper.selectAll();
        }else {
            result = mapper.selectByIdentity(identity.name());
        }
        return result;
    }

    /**
     * 校验注册参数
     * @param param 注册参数
     */
    private void checkRegisterInfo(UserRegisterParam param) {
        if (param == null){
            throw new ServiceException(ServiceErrorCode.REGISTER_INFO_IS_EMPTY);
        }
        //校验邮箱格式 xxx@xxx.com
        if (!RegexUtil.checkMail(param.getMail())){
            //校验不通过
            throw new ServiceException(ServiceErrorCode.MAIL_ERROR);
        }
        //校验手机号格式
        if (!RegexUtil.checkMobile(param.getPhoneNumber())){
            throw new ServiceException(ServiceErrorCode.PHONE_NUMBER_ERROR);
        }
        //校验身份信息
        if (UserIdentityEnum.forName(param.getIdentity()) == null){
            throw new ServiceException(ServiceErrorCode.IDENTITY_ERROR);
        }
        //校验密码,管理员密码必填,密码至少6位,最多12位
        if (param.getIdentity().equalsIgnoreCase(UserIdentityEnum.ADMIN.name())
            && !StringUtils.hasText(param.getPassword())){
            //管理员密码为空
            throw new ServiceException(ServiceErrorCode.PASSWORD_IS_EMPTY);
        }
        if (StringUtils.hasText(param.getPassword())
            && !RegexUtil.checkPassword(param.getPassword())){
            //管理员密码校验不通过
            throw new ServiceException(ServiceErrorCode.PASSWORD_ERROR);
        }
        //校验邮箱是否被使用
        if (checkMailUsed(param.getMail())){
            throw new ServiceException(ServiceErrorCode.MAIL_USED);
        }
        //校验手机号是否被使用
        if (checkPhoneNumber(param.getPhoneNumber())){
            throw new ServiceException(ServiceErrorCode.PHONE_USED);
        }
    }

    /**
     * 判断手机号是否被使用 手机号在数据库中需要加密
     * @param phoneNumber 手机号
     * @return 被使用返回true
     */
    private boolean checkPhoneNumber(String phoneNumber) {
        return mapper.countByPhone(new Encrypt(phoneNumber)) > 0;
    }

    /**
     * 判断邮箱是否被使用 被使用查询返回 >=1
     * @param mail 邮箱
     * @return 被使用返回true
     */
    private boolean checkMailUsed(String mail) {
        return mapper.countByMail(mail) > 0;
    }
}
