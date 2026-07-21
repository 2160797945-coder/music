package com.example.online.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.online.music.common.R;
import com.example.online.music.model.domain.Comment;
import com.example.online.music.model.request.CommentRequest;

public interface CommentService extends IService<Comment> {

    R addComment(CommentRequest addCommentRequest);

    R updateCommentMsg(CommentRequest upCommentRequest);

    R deleteComment(Integer id);

    R commentOfSongId(Integer songId);

    R commentOfSongListId(Integer songListId);

}
