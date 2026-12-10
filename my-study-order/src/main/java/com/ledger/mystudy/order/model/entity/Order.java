package com.ledger.mystudy.order.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体，对应表 ms_order。
 */
// @TableName：告诉 MyBatis-Plus 这个类对应哪张表。不写的话默认按类名转下划线（order），和实际表名 ms_order 对不上
@TableName("ms_order")
public class Order {

    /** 主键。IdType.AUTO = 跟随数据库的自增，插入时不用自己给 id 赋值，数据库自动分配 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 对外展示的订单号 */
    private String orderNo;

    /** 下单用户。只存 id —— 这是 ms_order 表和 ms_user 表之间唯一的联系 */
    private Long userId;

    /** 商品名 */
    private String productName;

    /** 订单金额。用 BigDecimal 而不是 double：金额要精确，double 算小数会有误差 */
    private BigDecimal amount;

    /** 0 待支付 1 已支付 2 已取消 */
    private Integer status;

    /** 逻辑删除标记：0 正常 1 已删 */
    @TableLogic
    private Integer deleted;

    /** 创建（下单）时间 */
    private LocalDateTime createdAt;

    /** 最后一次修改的时间 */
    private LocalDateTime updatedAt;

    // 下面是 getter / setter（这个类没用 Lombok，所以手写）。MyBatis、Jackson 都是靠它们读写字段的
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
