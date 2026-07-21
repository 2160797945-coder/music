package com.example.online.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.online.music.model.domain.Song;
import org.springframework.stereotype.Repository;

@Repository
public interface SongMapper extends BaseMapper<Song> {

}
