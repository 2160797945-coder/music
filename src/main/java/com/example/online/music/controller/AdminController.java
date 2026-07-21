package com.example.online.music.controller;

import com.example.online.music.common.JwtUtils;
import com.example.online.music.common.R;
import com.example.online.music.common.Token;
import com.example.online.music.model.request.AdminRequest;
import com.example.online.music.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;

/**
 * 后台管理的相关事宜
 */
@RestController
public class AdminController {
    @Autowired
    private AdminService adminService;

    // 判断是否登录成功
    @PostMapping("/admin/login/status")
    public R loginStatus(@RequestBody AdminRequest adminRequest, HttpSession session) {
//        return adminService.verityPasswd(adminRequest, session);
        R result = adminService.verityPasswd(adminRequest, session);
        //登录成功的话，返回中包含token信息
        if (result.getSuccess()) {
            String tokenStr = JwtUtils.generateToken(adminRequest.getUsername());
            Token token = new Token();
            token.setAuthorization(tokenStr);
            result.setData(token);
        }
        return result;
    }

}
