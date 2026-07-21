package com.example.online.music.controller;

import com.example.online.music.common.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthorityController {

    @GetMapping("/token/expire")
    public R tokenExpireOrNoToken() {
        return R.needLogin("token过期或者未登录");
    }
}
