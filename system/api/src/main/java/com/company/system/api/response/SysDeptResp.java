package com.company.system.api.response;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 部门
 * 
 * @author CodeGenerator
 * @date 2023-04-14
 */
@Data
public class SysDeptResp {

	/**
	 * id
	 */
	private Integer id;

	/**
	 * 父部门id
	 */
	private Integer parentId;

	/**
	 * 父部门id列表
	 */
	private String parentIds;

	/**
	 * 部门名称
	 */
	private String name;

	/**
	 * 显示顺序
	 */
	private Integer orderNum;

	/**
	 * 部门状态(0:停用,1:启用)
	 */
	private Integer status;

	/**
	 * 备注
	 */
	private String remark;

	/**
	 * 创建时间
	 */
	private LocalDateTime createTime;

	/**
	 * 创建人
	 */
	private Integer createBy;

	/**
	 * 更新时间
	 */
	private LocalDateTime updateTime;

	/**
	 * 更新人
	 */
	private Integer updateBy;

    private List<SysDeptResp> children;
}