package com.company.system.api.request;

import java.util.Set;

import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * 给用户分配部门请求
 *
 * @author JQ棣
 * @date 2026-12-21
 */
@Data
public class SysUserAssignDeptReq {

	/**
	 * 用户id
	 */
	@NotNull(message = "用户id不能为空")
	private Integer userId;

	/**
	 * 部门id列表（全量覆盖，传空集合表示清空该用户的部门）
	 */
	@NotNull(message = "部门列表不能为null")
	private Set<Integer> deptIds;

}
