/**
 * UShare Commercial License Agreement
 * Copyright (c) 2018-2099, https://usharex.cn. All rights reserved.
 * <p>
 * Use of this software is governed by the Commercial License Agreement
 * obtained after purchasing a license from UShare.
 * <p>
 * 1. This software is for development use only under a valid license
 * from UShare.
 * <p>
 * 2. Redistribution of this software's source code to any third party
 * without a commercial license is strictly prohibited.
 * <p>
 * 3. Licensees may copyright their own code but cannot use segments
 * from this software for such purposes. Copyright of this software
 * remains with UShare.
 * <p>
 * Using this software signifies agreement to this License, and the software
 * must not be used for illegal purposes.
 * <p>
 * THIS SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY. The author is
 * not liable for any claims arising from secondary or illegal development.
 * <p>
 * Author: Chill Zhuang (usharejava@qq.com)
 */
package com.chery.cherycloud.demand.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chery.cherycloud.core.mp.mapper.UShareMapper;

import com.chery.cherycloud.demand.model.entity.User;
import com.chery.cherycloud.demand.model.query.UserQuery;
import com.chery.cherycloud.demand.model.result.UserQueryResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Mapper 接口
 *
 * @author Chill
 */
public interface UserMapper extends UShareMapper<User> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param user
	 * @return
	 */
	List<User> selectUserPage(IPage<User> page, @Param("user") UserQuery user);

	/**
	 * 获取用户
	 *
	 * @param tenantId
	 * @param account
	 * @return
	 */
	User getUser(String tenantId, String account);

	/**
	 * 获取用户
	 *
	 * @param tenantId
	 * @param phone
	 * @return
	 */
	UserQueryResult getUserByPhone(String tenantId, String phone);

}
