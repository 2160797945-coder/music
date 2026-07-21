package com.example.online.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.online.music.model.domain.Banner;

import java.util.List;

public interface BannerService extends IService<Banner> {

    List<Banner> getAllBanner();

}
