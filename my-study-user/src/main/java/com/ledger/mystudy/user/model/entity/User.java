package com.ledger.mystudy.user.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 用户实体，对应表 ms_user。
 * 列名 user_name 用下划线、Java 属性 userName 用驼峰，靠 map-underscore-to-camel-case 自动映射。
 */
@TableName("ms_user")
public class User {

    /** 主键，数据库自增（INSERT 后 MyBatis-Plus 会把生成的 id 回填到这个字段） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录名，全表唯一（数据库建了唯一索引 uk_username），注册时会先查重 */
    private String username;

    /** BCrypt 哈希，不是明文 */
    private String password;

    /** 昵称，页面上显示的名字。注册时没填就用用户名顶上 */
    private String nickname;

    /** 邮箱，注册时可以不填（不填存空串，因为这一列是 NOT NULL） */
    private String email;

    /** 是否启用：1 正常，0 被禁用（禁用的账号密码对了也不让登录，见 UserServiceImpl.login） */
    private Integer enabled;

    /** 逻辑删除标记：调用 deleteById 时 MyBatis-Plus 自动改成 UPDATE ... SET deleted=1 */
    @TableLogic
    private Integer deleted;

    /** 插入时自动填充 */
    private LocalDateTime createdAt;

    /** 更新时自动填充 */
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Integer getEnabled() { return enabled; }
    public void setEnabled(Integer enabled) { this.enabled = enabled; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
