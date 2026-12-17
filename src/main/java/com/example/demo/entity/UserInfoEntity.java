package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "user_info")

public class UserInfoEntity {

	@Id // 主キーの指定はなるべくした方がい（これは主キー）
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "login_id") // DBの名前とjava側と名前が違う場合、Columnで紐付ける
	private String loginId;

	private String password;
}
