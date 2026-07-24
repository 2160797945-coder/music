package com.example.online.music.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.online.music.common.R;
import com.example.online.music.constant.Constants;
import com.example.online.music.mapper.ConsumerMapper;
import com.example.online.music.model.domain.Consumer;
import com.example.online.music.model.request.ConsumerRequest;
import com.example.online.music.service.ConsumerService;
import com.example.online.music.service.ObjectStoreService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

@Service
public class ConsumerServiceImpl extends ServiceImpl<ConsumerMapper, Consumer> implements ConsumerService {

    private static final Logger LOG = LoggerFactory.getLogger(ConsumerServiceImpl.class);

    @Autowired
    private ConsumerMapper consumerMapper;
    @Value("${consumer.avatar}")
    private String avatar;

    @Autowired
    private ObjectStoreService oss;


    /**
     * 新增用户
     */
    @Override
    public R addUser(ConsumerRequest registryRequest) {
        if (this.existUser(registryRequest.getUsername())) {
            return R.warning("用户名已注册");
        }
        Consumer consumer = new Consumer();
        BeanUtils.copyProperties(registryRequest, consumer);
        //MD5加密
        String password = DigestUtils.md5DigestAsHex((Constants.SALT + registryRequest.getPassword()).getBytes(StandardCharsets.UTF_8));
        consumer.setPassword(password);
        //都用用
        if (StringUtils.isBlank(consumer.getPhoneNum())) {
            consumer.setPhoneNum(null);
        }
        if ("".equals(consumer.getEmail())) {
            consumer.setEmail(null);
        }
        consumer.setAvator(avatar);
        try {
            if (consumerMapper.insert(consumer) > 0) {
                return R.success("注册成功");
            } else {
                return R.error("注册失败");
            }
        } catch (DuplicateKeyException e) {
            return R.fatal("邮箱或手机号已被注册!");
        }
    }

    @Override
    public R updateUserMsg(ConsumerRequest updateRequest) {
        Consumer consumer = new Consumer();
        BeanUtils.copyProperties(updateRequest, consumer);
        if (consumerMapper.updateById(consumer) > 0) {
            return R.success("修改成功");
        } else {
            return R.error("修改失败");
        }
    }

    @Override
    public R updatePassword(ConsumerRequest updatePasswordRequest) {
        // Check 1: 三字段非空
        if (updatePasswordRequest == null
                || StringUtils.isBlank(updatePasswordRequest.getUsername())
                || StringUtils.isBlank(updatePasswordRequest.getOldPassword())
                || StringUtils.isBlank(updatePasswordRequest.getPassword())) {
            return R.error("用户名、旧密码和新密码不能为空");
        }
        // Check 2: 新密码长度下限
        if (updatePasswordRequest.getPassword().length() < 6) {
            return R.warning("新密码至少 6 位");
        }
        // Check 3: 新旧密码不能相同（内存比较，不查 DB）
        if (Objects.equals(updatePasswordRequest.getPassword(), updatePasswordRequest.getOldPassword())) {
            return R.warning("新密码不能与旧密码相同");
        }
        // Check 4: 旧密码必须能登入（查 DB）
        if (!this.verityPasswd(updatePasswordRequest.getUsername(), updatePasswordRequest.getOldPassword())) {
            return R.error("旧密码错误");
        }
        // Check 5: id 必须存在
        if (updatePasswordRequest.getId() == null) {
            return R.error("用户不存在");
        }

        // 写库
        Consumer consumer = new Consumer();
        consumer.setId(updatePasswordRequest.getId());
        String secretPassword = DigestUtils.md5DigestAsHex((Constants.SALT + updatePasswordRequest.getPassword()).getBytes(StandardCharsets.UTF_8));
        consumer.setPassword(secretPassword);

        if (consumerMapper.updateById(consumer) > 0) {
            return R.success("密码修改成功");
        } else {
            return R.error("密码修改失败");
        }
    }

    @Override
    public R updateUserAvator(MultipartFile avatorFile, int id) {
        // Step 1: 服务端 MIME + 大小校验
        String extension = validateAvatar(avatorFile);
        if (extension == null) {
            return R.error("头像只支持 JPG、PNG、GIF 格式,且大小不超过 2MB");
        }

        // Step 2: OSS 上传
        String imgPath;
        try {
            imgPath = uploadAvatar(avatorFile, extension);
        } catch (IOException e) {
            LOG.warn("头像上传 OSS 失败 id={}", id, e);
            return R.fatal("文件上传失败!");
        }

        // Step 3: 写 DB
        Consumer consumer = new Consumer();
        consumer.setId(id);
        consumer.setAvator(imgPath);
        if (consumerMapper.updateById(consumer) > 0) {
            return R.success("上传成功", imgPath);
        }

        // Step 4: DB 写失败，清理 OSS 上的孤儿文件（尽力而为）
        try {
            oss.deleteFile(imgPath);
        } catch (Exception e) {
            LOG.warn("OSS 孤儿文件清理失败,需手动处理 path={}", imgPath, e);
        }
        return R.error("上传失败");
    }

    private String validateAvatar(MultipartFile file) {
        // 1. 非空 + 大小 ≤ 2MB
        if (file == null || file.isEmpty() || file.getSize() > 2 * 1024 * 1024) {
            return null;
        }
        // 2. MIME 头校验
        String contentType = file.getContentType();
        if (contentType == null) return null;
        if (contentType.equals("image/jpeg")) return "jpg";
        if (contentType.equals("image/png")) return "png";
        if (contentType.equals("image/gif")) return "gif";
        return null;
    }

    private String uploadAvatar(MultipartFile avatarFile, String extension) throws IOException {
        String fileName = UUID.randomUUID() + "." + extension;
        return oss.uploadFile("avatorImages", fileName, avatarFile);
    }

    @Override
    public boolean existUser(String username) {
        QueryWrapper<Consumer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return consumerMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public boolean verityPasswd(String username, String password) {
        QueryWrapper<Consumer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        String secretPassword = DigestUtils.md5DigestAsHex((Constants.SALT + password).getBytes(StandardCharsets.UTF_8));

        queryWrapper.eq("password", secretPassword);
        return consumerMapper.selectCount(queryWrapper) > 0;
    }

    // 删除用户
    @Override
    public R deleteUser(Integer id) {
        if (consumerMapper.deleteById(id) > 0) {
            return R.success("删除成功");
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R allUser(int pageNum, int pageSize, String keyword) {
        Page<Consumer> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Consumer> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(Consumer::getUsername, keyword);
        }
        consumerMapper.selectPage(page, wrapper);
        return R.success(null, page);
    }

    @Override
    public R userOfId(Integer id) {
        QueryWrapper<Consumer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", id);
        return R.success(null, consumerMapper.selectList(queryWrapper));
    }

    @Override
    public R loginStatus(ConsumerRequest loginRequest, HttpSession session) {

        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();

        if (this.verityPasswd(username, password)) {
            session.setAttribute("username", username);
            Consumer consumer = new Consumer();
            consumer.setUsername(username);
            return R.success("登录成功", consumerMapper.selectList(new QueryWrapper<>(consumer)));
        } else {
            return R.error("用户名或密码错误");
        }
    }
}
