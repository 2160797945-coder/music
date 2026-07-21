package com.example.online.music.model.request;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
/**
 * @Description: 支付清单子项类
 * @Author: Jason
 * @date: 2023.6.29
 */
@TableName(value = "pay_item")
@Data
public class PayItem {

    @TableId(type= IdType.AUTO)
    private Integer id;

    private Integer songId;

    private String tradeNo;

    private Double price;

    private Integer userId;


}