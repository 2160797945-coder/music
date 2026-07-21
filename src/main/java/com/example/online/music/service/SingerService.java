package com.example.online.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.online.music.common.R;
import com.example.online.music.model.domain.Singer;
import com.example.online.music.model.request.SingerRequest;
import org.springframework.web.multipart.MultipartFile;

public interface SingerService extends IService<Singer> {

    R addSinger (SingerRequest addSingerRequest);

    R updateSingerMsg(SingerRequest updateSingerRequest);

    R updateSingerPic(MultipartFile avatorFile, int id);

    R deleteSinger(Integer id);

    R allSinger();

    R singerOfName(String name);

    R singerOfSex(Integer sex);
}
